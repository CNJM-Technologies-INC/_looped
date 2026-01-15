package ke.co.looped.engines.email;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.Engine;
import ke.co.looped.core.EngineResult;
import ke.co.looped.util.Logger;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Email Engine
 * Handles email sending with SMTP
 */
public class EmailEngine implements Engine {
    private static final Logger logger = Logger.getLogger(EmailEngine.class);
    private boolean initialized = false;
    private boolean enabled = false;
    private Session session;
    private String fromAddress;
    private ExecutorService executor;
    
    @Override
    public String getName() {
        return "EmailEngine";
    }
    
    @Override
    public boolean isAvailable() {
        return initialized && enabled;
    }
    
    @Override
    public EngineResult initialize() {
        try {
            logger.info("Initializing EmailEngine");
            
            enabled = AppConfig.getBoolean("email.enabled", false);
            
            if (!enabled) {
                logger.info("Email engine is disabled");
                initialized = true;
                return EngineResult.success(null, "EmailEngine disabled");
            }
            
            // Load SMTP config
            String host = AppConfig.get("email.smtp.host", "smtp.gmail.com");
            String port = AppConfig.get("email.smtp.port", "587");
            String username = AppConfig.get("email.smtp.username");
            String password = AppConfig.get("email.smtp.password");
            fromAddress = AppConfig.get("email.smtp.from", "noreply@looped.co.ke");
            
            if (username == null || password == null) {
                logger.warn("Email SMTP credentials not configured");
                initialized = true;
                return EngineResult.success(null, "EmailEngine initialized (no credentials)");
            }
            
            // Setup SMTP properties
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", host);
            props.put("mail.smtp.port", port);
            props.put("mail.smtp.ssl.trust", host);
            
            // Create session
            session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
            
            // Create thread pool for async sending
            executor = Executors.newFixedThreadPool(3);
            
            logger.info("Email SMTP host: {}", host);
            logger.info("Email SMTP port: {}", port);
            logger.info("Email from address: {}", fromAddress);
            
            initialized = true;
            return EngineResult.success(null, "EmailEngine initialized");
            
        } catch (Exception e) {
            logger.error("Failed to initialize EmailEngine", e);
            return EngineResult.failure("EmailEngine initialization failed", e);
        }
    }
    
    @Override
    public void shutdown() {
        logger.info("Shutting down EmailEngine");
        if (executor != null) {
            executor.shutdown();
        }
        initialized = false;
    }
    
    /**
     * Send email synchronously
     */
    public boolean sendEmail(String to, String subject, String body) {
        if (!isAvailable()) {
            logger.warn("EmailEngine not available, skipping email to: {}", to);
            return false;
        }
        
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromAddress));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(body, "text/html; charset=utf-8");
            
            Transport.send(message);
            
            logger.info("Email sent to: {}", to);
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send email to: {}", to, e);
            return false;
        }
    }
    
    /**
     * Send email asynchronously
     */
    public void sendEmailAsync(String to, String subject, String body) {
        if (!isAvailable()) {
            logger.warn("EmailEngine not available, skipping email to: {}", to);
            return;
        }
        
        executor.submit(() -> sendEmail(to, subject, body));
    }
    
    /**
     * Send email from template
     */
    public boolean sendEmailFromTemplate(String to, String subject, String templateName, Map<String, String> variables) {
        String body = loadTemplate(templateName);
        if (body == null) {
            logger.error("Template not found: {}", templateName);
            return false;
        }
        
        // Replace variables
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            body = body.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        
        return sendEmail(to, subject, body);
    }
    
    /**
     * Send email from template asynchronously
     */
    public void sendEmailFromTemplateAsync(String to, String subject, String templateName, Map<String, String> variables) {
        if (!isAvailable()) {
            logger.warn("EmailEngine not available, skipping email to: {}", to);
            return;
        }
        
        executor.submit(() -> sendEmailFromTemplate(to, subject, templateName, variables));
    }
    
    /**
     * Load email template from resources
     */
    private String loadTemplate(String templateName) {
        try {
            String path = "/templates/email/" + templateName + ".html";
            InputStream is = getClass().getResourceAsStream(path);
            
            if (is == null) {
                logger.error("Template not found: {}", path);
                return null;
            }
            
            return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining("\n"));
                    
        } catch (Exception e) {
            logger.error("Failed to load template: {}", templateName, e);
            return null;
        }
    }
}
