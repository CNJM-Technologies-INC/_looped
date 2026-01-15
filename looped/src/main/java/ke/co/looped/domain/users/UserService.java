package ke.co.looped.domain.users;

import ke.co.looped.config.AppConfig;
import ke.co.looped.core.EngineRegistry;
import ke.co.looped.engines.auth.AuthEngine;
import ke.co.looped.engines.email.EmailEngine;
import ke.co.looped.engines.sms.SmsEngine;
import ke.co.looped.util.Logger;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * User Service - Business logic for user operations
 */
public class UserService {
    private static final Logger logger = Logger.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final AuthEngine authEngine;
    
    public UserService(UserRepository userRepository, AuthEngine authEngine) {
        this.userRepository = userRepository;
        this.authEngine = authEngine;
    }
    
    /**
     * Register new user
     */
    public Map<String, Object> register(RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        // Validate input
        if (request.email == null || request.email.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required");
            return response;
        }
        
        if (request.password == null || request.password.length() < 8) {
            response.put("success", false);
            response.put("message", "Password must be at least 8 characters");
            return response;
        }
        
        if (request.firstName == null || request.firstName.isEmpty()) {
            response.put("success", false);
            response.put("message", "First name is required");
            return response;
        }
        
        if (request.lastName == null || request.lastName.isEmpty()) {
            response.put("success", false);
            response.put("message", "Last name is required");
            return response;
        }
        
        // Check if email already exists
        User existing = userRepository.findByEmail(request.email);
        if (existing != null) {
            response.put("success", false);
            response.put("message", "Email already registered");
            return response;
        }
        
        // Check if username already exists
        if (request.username != null && !request.username.isEmpty()) {
            existing = userRepository.findByUsername(request.username);
            if (existing != null) {
                response.put("success", false);
                response.put("message", "Username already taken");
                return response;
            }
        }
        
        // Create user
        User user = new User();
        user.setFirstName(request.firstName);
        user.setMiddleName(request.middleName);
        user.setLastName(request.lastName);
        user.setUsername(request.username);
        user.setEmail(request.email);
        user.setPhoneNumber(request.phoneNumber);
        user.setGender(request.gender);
        user.setDateOfBirth(request.dateOfBirth);
        user.setPasswordHash(authEngine.hashPassword(request.password));
        user.setRoleId(2); // Default to "user" role (ID 2)
        
        // Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        user.setEmailVerificationToken(verificationToken);
        user.setEmailVerificationExpires(new Timestamp(System.currentTimeMillis() + (24 * 60 * 60 * 1000))); // 24 hours
        
        // Save user
        User created = userRepository.create(user);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to create user");
            return response;
        }
        
        logger.info("User registered: {} (ID: {})", created.getEmail(), created.getUserId());
        
        // Send verification email
        sendVerificationEmail(created, verificationToken);
        
        response.put("success", true);
        response.put("message", "Registration successful. Please check your email to verify your account.");
        response.put("userId", created.getUserId());
        response.put("verificationToken", verificationToken); // For testing only - remove in production
        
        return response;
    }
    
    /**
     * Login user
     */
    public Map<String, Object> login(String email, String password) {
        Map<String, Object> response = new HashMap<>();
        
        // Find user
        User user = userRepository.findByEmail(email);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }
        
        // Verify password
        if (!authEngine.verifyPassword(password, user.getPasswordHash())) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }
        
        // Check if user can login
        if (!user.canLogin()) {
            if (!user.getEmailVerified()) {
                response.put("success", false);
                response.put("message", "Please verify your email before logging in");
                return response;
            }
            if (!user.getIsActive()) {
                response.put("success", false);
                response.put("message", "Account is inactive");
                return response;
            }
            response.put("success", false);
            response.put("message", "Account is not accessible");
            return response;
        }
        
        // Generate tokens
        String accessToken = authEngine.generateAccessToken(user.getUserId(), user.getEmail(), user.getRoleName());
        String refreshToken = authEngine.generateRefreshToken(user.getUserId());
        
        // Update last login
        userRepository.updateLastLogin(user.getUserId());
        
        logger.info("User logged in: {} (ID: {})", user.getEmail(), user.getUserId());
        
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("user", buildUserResponse(user));
        
        return response;
    }
    
    /**
     * Refresh access token
     */
    public Map<String, Object> refreshToken(String refreshToken) {
        Map<String, Object> response = new HashMap<>();
        
        // Verify refresh token
        AuthEngine.TokenData tokenData = authEngine.verifyToken(refreshToken);
        if (tokenData == null || !"refresh".equals(tokenData.type)) {
            response.put("success", false);
            response.put("message", "Invalid refresh token");
            return response;
        }
        
        // Get user
        User user = userRepository.findById(tokenData.userId);
        if (user == null || !user.canLogin()) {
            response.put("success", false);
            response.put("message", "User not found or inactive");
            return response;
        }
        
        // Generate new access token
        String newAccessToken = authEngine.generateAccessToken(user.getUserId(), user.getEmail(), user.getRoleName());
        
        response.put("success", true);
        response.put("accessToken", newAccessToken);
        
        return response;
    }
    
    /**
     * Logout user
     */
    public Map<String, Object> logout(String refreshToken) {
        Map<String, Object> response = new HashMap<>();
        
        // Verify and invalidate refresh token
        AuthEngine.TokenData tokenData = authEngine.verifyToken(refreshToken);
        if (tokenData != null && tokenData.sessionId != null) {
            authEngine.invalidateSession(tokenData.sessionId);
            logger.info("User logged out: {}", tokenData.userId);
        }
        
        response.put("success", true);
        response.put("message", "Logout successful");
        
        return response;
    }
    
    /**
     * Verify email
     */
    public Map<String, Object> verifyEmail(String token) {
        Map<String, Object> response = new HashMap<>();
        
        boolean verified = userRepository.verifyEmail(token);
        if (verified) {
            response.put("success", true);
            response.put("message", "Email verified successfully");
        } else {
            response.put("success", false);
            response.put("message", "Invalid or expired verification token");
        }
        
        return response;
    }
    
    /**
     * Request phone verification
     */
    public Map<String, Object> requestPhoneVerification(int userId) {
        Map<String, Object> response = new HashMap<>();
        
        User user = userRepository.findById(userId);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }
        
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isEmpty()) {
            response.put("success", false);
            response.put("message", "No phone number registered");
            return response;
        }
        
        // Generate 6-digit code
        String code = String.format("%06d", (int)(Math.random() * 1000000));
        Timestamp expires = new Timestamp(System.currentTimeMillis() + (15 * 60 * 1000)); // 15 minutes
        
        boolean updated = userRepository.setPhoneVerificationToken(userId, code, expires);
        if (!updated) {
            response.put("success", false);
            response.put("message", "Failed to generate verification code");
            return response;
        }
        
        // Send SMS with code
        SmsEngine smsEngine = (SmsEngine) EngineRegistry.get("SmsEngine");
        if (smsEngine != null && smsEngine.isAvailable()) {
            smsEngine.sendVerificationCodeAsync(user.getPhoneNumber(), code);
        } else {
            logger.warn("SmsEngine not available, verification code not sent");
        }
        
        logger.info("Phone verification requested for user: {}", userId);
        
        response.put("success", true);
        response.put("message", "Verification code sent to your phone");
        response.put("code", code); // For testing only - remove in production
        
        return response;
    }
    
    /**
     * Verify phone
     */
    public Map<String, Object> verifyPhone(int userId, String code) {
        Map<String, Object> response = new HashMap<>();
        
        boolean verified = userRepository.verifyPhone(userId, code);
        if (verified) {
            response.put("success", true);
            response.put("message", "Phone verified successfully");
        } else {
            response.put("success", false);
            response.put("message", "Invalid or expired verification code");
        }
        
        return response;
    }
    
    /**
     * Send verification email
     */
    private void sendVerificationEmail(User user, String token) {
        EmailEngine emailEngine = (EmailEngine) EngineRegistry.get("EmailEngine");
        if (emailEngine == null || !emailEngine.isAvailable()) {
            logger.warn("EmailEngine not available, skipping verification email");
            return;
        }
        
        String baseUrl = AppConfig.get("app.base.url", "http://localhost:8080");
        String verificationUrl = baseUrl + "/verify-email?token=" + token;
        
        Map<String, String> variables = new HashMap<>();
        variables.put("firstName", user.getFirstName());
        variables.put("verificationUrl", verificationUrl);
        variables.put("verificationToken", token);
        
        emailEngine.sendEmailFromTemplateAsync(
            user.getEmail(),
            "Verify Your Email - Looped Marketplace",
            "verify-email",
            variables
        );
    }
    
    /**
     * Send welcome email
     */
    private void sendWelcomeEmail(User user) {
        EmailEngine emailEngine = (EmailEngine) EngineRegistry.get("EmailEngine");
        if (emailEngine == null || !emailEngine.isAvailable()) {
            logger.warn("EmailEngine not available, skipping welcome email");
            return;
        }
        
        String baseUrl = AppConfig.get("app.base.url", "http://localhost:8080");
        String dashboardUrl = baseUrl + "/dashboard";
        String helpUrl = baseUrl + "/help";
        
        Map<String, String> variables = new HashMap<>();
        variables.put("firstName", user.getFirstName());
        variables.put("dashboardUrl", dashboardUrl);
        variables.put("helpUrl", helpUrl);
        
        emailEngine.sendEmailFromTemplateAsync(
            user.getEmail(),
            "Welcome to Looped Marketplace!",
            "welcome",
            variables
        );
    }
    
    /**
     * Build user response (without sensitive data)
     */
    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("userId", user.getUserId());
        userMap.put("firstName", user.getFirstName());
        userMap.put("middleName", user.getMiddleName());
        userMap.put("lastName", user.getLastName());
        userMap.put("username", user.getUsername());
        userMap.put("email", user.getEmail());
        userMap.put("phoneNumber", user.getPhoneNumber());
        userMap.put("profileImageUrl", user.getProfileImageUrl());
        userMap.put("emailVerified", user.getEmailVerified());
        userMap.put("phoneVerified", user.getPhoneVerified());
        userMap.put("role", user.getRoleName());
        userMap.put("rating", user.getRating());
        userMap.put("totalSales", user.getTotalSales());
        userMap.put("totalPurchases", user.getTotalPurchases());
        return userMap;
    }
    
    /**
     * Registration request
     */
    public static class RegisterRequest {
        public String firstName;
        public String middleName;
        public String lastName;
        public String username;
        public String email;
        public String password;
        public String phoneNumber;
        public String gender;
        public java.sql.Date dateOfBirth;
    }
}
