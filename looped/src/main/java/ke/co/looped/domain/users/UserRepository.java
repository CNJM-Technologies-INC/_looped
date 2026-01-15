package ke.co.looped.domain.users;

import ke.co.looped.config.DatabaseConfig;
import ke.co.looped.util.Logger;

import java.sql.*;
import java.util.UUID;

/**
 * User Repository - Database access layer for users
 */
public class UserRepository {
    private static final Logger logger = Logger.getLogger(UserRepository.class);
    
    /**
     * Find user by email
     */
    public User findByEmail(String email) {
        String sql = "SELECT u.*, r.role_name FROM users u " +
                    "LEFT JOIN roles r ON u.role_id = r.role_id " +
                    "WHERE u.email = ? AND u.is_deleted = FALSE";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find user by email", e);
            return null;
        }
    }
    
    /**
     * Find user by username
     */
    public User findByUsername(String username) {
        String sql = "SELECT u.*, r.role_name FROM users u " +
                    "LEFT JOIN roles r ON u.role_id = r.role_id " +
                    "WHERE u.username = ? AND u.is_deleted = FALSE";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find user by username", e);
            return null;
        }
    }
    
    /**
     * Find user by ID
     */
    public User findById(int userId) {
        String sql = "SELECT u.*, r.role_name FROM users u " +
                    "LEFT JOIN roles r ON u.role_id = r.role_id " +
                    "WHERE u.user_id = ? AND u.is_deleted = FALSE";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to find user by ID", e);
            return null;
        }
    }
    
    /**
     * Create new user
     */
    public User create(User user) {
        String sql = "INSERT INTO users (role_id, gender, location_id, first_name, middle_name, last_name, " +
                    "username, email, phone_number, national_id, date_of_birth, password_hash, " +
                    "email_verification_token, email_verification_expires) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING user_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setObject(1, user.getRoleId(), Types.INTEGER);
            stmt.setString(2, user.getGender());
            stmt.setObject(3, user.getLocationId(), Types.INTEGER);
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getMiddleName());
            stmt.setString(6, user.getLastName());
            stmt.setString(7, user.getUsername());
            stmt.setString(8, user.getEmail());
            stmt.setString(9, user.getPhoneNumber());
            stmt.setString(10, user.getNationalId());
            stmt.setDate(11, user.getDateOfBirth());
            stmt.setString(12, user.getPasswordHash());
            stmt.setString(13, user.getEmailVerificationToken());
            stmt.setTimestamp(14, user.getEmailVerificationExpires());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                user.setUserId(rs.getInt("user_id"));
                logger.info("User created: {} (ID: {})", user.getEmail(), user.getUserId());
                return user;
            }
            return null;
            
        } catch (SQLException e) {
            logger.error("Failed to create user", e);
            return null;
        }
    }
    
    /**
     * Update user
     */
    public boolean update(User user) {
        String sql = "UPDATE users SET first_name = ?, middle_name = ?, last_name = ?, " +
                    "username = ?, phone_number = ?, national_id = ?, date_of_birth = ?, " +
                    "profile_image_url = ?, location_id = ?, gender = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE user_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getMiddleName());
            stmt.setString(3, user.getLastName());
            stmt.setString(4, user.getUsername());
            stmt.setString(5, user.getPhoneNumber());
            stmt.setString(6, user.getNationalId());
            stmt.setDate(7, user.getDateOfBirth());
            stmt.setString(8, user.getProfileImageUrl());
            stmt.setObject(9, user.getLocationId(), Types.INTEGER);
            stmt.setString(10, user.getGender());
            stmt.setInt(11, user.getUserId());
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to update user", e);
            return false;
        }
    }
    
    /**
     * Verify email
     */
    public boolean verifyEmail(String token) {
        String sql = "UPDATE users SET email_verified = TRUE, email_verification_token = NULL, " +
                    "email_verification_expires = NULL, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE email_verification_token = ? AND email_verification_expires > CURRENT_TIMESTAMP";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                logger.info("Email verified with token: {}", token);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to verify email", e);
            return false;
        }
    }
    
    /**
     * Verify phone
     */
    public boolean verifyPhone(int userId, String token) {
        String sql = "UPDATE users SET phone_verified = TRUE, phone_verification_token = NULL, " +
                    "phone_verification_expires = NULL, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE user_id = ? AND phone_verification_token = ? AND phone_verification_expires > CURRENT_TIMESTAMP";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setString(2, token);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                logger.info("Phone verified for user: {}", userId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            logger.error("Failed to verify phone", e);
            return false;
        }
    }
    
    /**
     * Update last login
     */
    public void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Failed to update last login", e);
        }
    }
    
    /**
     * Set phone verification token
     */
    public boolean setPhoneVerificationToken(int userId, String token, Timestamp expires) {
        String sql = "UPDATE users SET phone_verification_token = ?, phone_verification_expires = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            stmt.setTimestamp(2, expires);
            stmt.setInt(3, userId);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to set phone verification token", e);
            return false;
        }
    }
    
    /**
     * Map ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setRoleId(rs.getInt("role_id"));
        user.setRoleName(rs.getString("role_name"));
        user.setGender(rs.getString("gender"));
        user.setLocationId((Integer) rs.getObject("location_id"));
        user.setFirstName(rs.getString("first_name"));
        user.setMiddleName(rs.getString("middle_name"));
        user.setLastName(rs.getString("last_name"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setNationalId(rs.getString("national_id"));
        user.setDateOfBirth(rs.getDate("date_of_birth"));
        user.setProfileImageUrl(rs.getString("profile_image_url"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmailVerified(rs.getBoolean("email_verified"));
        user.setPhoneVerified(rs.getBoolean("phone_verified"));
        user.setEmailVerificationToken(rs.getString("email_verification_token"));
        user.setPhoneVerificationToken(rs.getString("phone_verification_token"));
        user.setEmailVerificationExpires(rs.getTimestamp("email_verification_expires"));
        user.setPhoneVerificationExpires(rs.getTimestamp("phone_verification_expires"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        user.setRating(rs.getDouble("rating"));
        user.setTotalSales(rs.getInt("total_sales"));
        user.setTotalPurchases(rs.getInt("total_purchases"));
        user.setIsActive(rs.getBoolean("is_active"));
        user.setIsDeleted(rs.getBoolean("is_deleted"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
