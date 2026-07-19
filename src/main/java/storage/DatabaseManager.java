package storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Database manager for storing user data and authentication logs
 * Uses SQLite for local data storage
 */
public class DatabaseManager {
    
    private static final Logger logger = LogManager.getLogger(DatabaseManager.class);
    // Update these to match your XAMPP MySQL credentials if different
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "facialrecognizationattendancesystem";
    private static final String DB_USER = "root"; // xampp default
    private static final String DB_PASSWORD = ""; // xampp default (empty)
    private static final String DATABASE_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";
    private static DatabaseManager instance;
    
    private Connection connection;
    
    private DatabaseManager() {
        connectToDatabase();
    }
    
    /**
     * Get singleton instance
     * @return DatabaseManager instance
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * Connect to SQLite database
     */
    private void connectToDatabase() {
        try {
            connection = DriverManager.getConnection(DATABASE_URL, DB_USER, DB_PASSWORD);
            logger.info("Connected to database: {}", DATABASE_URL);
        } catch (SQLException e) {
            logger.error("Failed to connect to database", e);
            throw new RuntimeException("Database connection failed", e);
        }
    }
    
    /**
     * Initialize database tables
     */
    public void initializeDatabase() {
        createUsersTable();
        createAuthLogsTable();
        createAttendanceTable();
        logger.info("Database initialized successfully");
    }
    
    /**
     * Create users table
     */
    private void createUsersTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "name VARCHAR(255) NOT NULL, " +
            "user_id VARCHAR(100) NOT NULL UNIQUE, " +
            "template_path VARCHAR(255), " +
            "face_data LONGBLOB, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "last_access TIMESTAMP NULL DEFAULT NULL, " +
            "is_active TINYINT(1) DEFAULT 1" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        
        executeUpdate(sql, "users table");
    }
    
    /**
     * Create authentication logs table
     */
    private void createAuthLogsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS auth_logs (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id VARCHAR(100), " +
            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "result VARCHAR(100) NOT NULL, " +
            "confidence DOUBLE, " +
            "ip_address VARCHAR(100), " +
            "details TEXT" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        
        executeUpdate(sql, "auth_logs table");
    }

    /**
     * Create attendance table for marking attendance
     */
    private void createAttendanceTable() {
        String sql = "CREATE TABLE IF NOT EXISTS attendance (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "user_id VARCHAR(100), " +
            "name VARCHAR(255), " +
            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "status VARCHAR(50), " +
            "confidence DOUBLE, " +
            "face_image LONGBLOB" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        executeUpdate(sql, "attendance table");

        // If the table existed before without new columns, try to add them (best-effort)
        try {
            String alter1 = "ALTER TABLE attendance ADD COLUMN IF NOT EXISTS confidence DOUBLE";
            try (Statement s = connection.createStatement()) { s.execute(alter1); }
        } catch (SQLException ignored) {}
        try {
            String alter2 = "ALTER TABLE attendance ADD COLUMN IF NOT EXISTS face_image LONGBLOB";
            try (Statement s = connection.createStatement()) { s.execute(alter2); }
        } catch (SQLException ignored) {}
    }
    
    /**
     * Execute update query
     * @param sql SQL query
     * @param tableName Table name for logging
     */
    private void executeUpdate(String sql, String tableName) {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            logger.debug("Created/updated {}", tableName);
        } catch (SQLException e) {
            logger.error("Failed to create/update {}", tableName, e);
        }
    }
    
    /**
     * Add a new user
     * @param user User object to add
     * @return true if successful, false otherwise
     */
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (name, user_id, template_path, face_data) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getUserId());
            pstmt.setString(3, user.getTemplatePath());
            pstmt.setBytes(4, user.getFaceData());

            int result = pstmt.executeUpdate();

            if (result > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                } catch (SQLException e) {
                    logger.warn("Failed to retrieve generated id for user: {}", user.getUserId(), e);
                    user.setId(-1);
                }

                logger.info("User added: {} with ID: {}", user.getName(), user.getId());
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("Failed to add user: {}", user.getName(), e);
            return false;
        }
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return User object or null if not found
     */
    public User getUserById(String userId) {
        String sql = "SELECT * FROM users WHERE user_id = ? AND is_active = 1";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createUserFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get user by ID: {}", userId, e);
        }
        
        return null;
    }
    
    /**
     * Get user by database ID
     * @param id Database ID
     * @return User object or null if not found
     */
    public User getUserByDbId(int id) {
        String sql = "SELECT * FROM users WHERE id = ? AND is_active = 1";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createUserFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get user by DB ID: {}", id, e);
        }
        
        return null;
    }
    
    /**
     * Get all active users
     * @return List of users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = 1 ORDER BY name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(createUserFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get all users", e);
        }
        
        return users;
    }
    
    /**
     * Get total user count
     */
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE is_active = 1";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get user count", e);
        }
        
        return 0;
    }
    
    /**
     * Update user's last access time
     * @param userId User ID
     */
    public void updateLastAccess(String userId) {
        String sql = "UPDATE users SET last_access = CURRENT_TIMESTAMP WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Failed to update last access for user: {}", userId, e);
        }
    }
    
    /**
     * Save user with smart handling for existing users
     * @param user User object to save
     * @return true if successful, false otherwise
     */
    public boolean saveUser(User user) {
        // First, check if a user with this user_id already exists
        User existingUser = getUserById(user.getUserId());
        
        if (existingUser != null) {
            logger.info("User with ID {} already exists, updating face data...", user.getUserId());
            // Update the existing user with new face data
            existingUser.setFaceData(user.getFaceData());
            existingUser.setTemplatePath(user.getTemplatePath());
            existingUser.setLastAccess(java.time.LocalDateTime.now());
            return updateUser(existingUser);
        } else {
            // Add as new user
            return addUser(user);
        }
    }
    
    /**
     * Update existing user
     * @param user User object to update
     * @return true if successful, false otherwise
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, user_id = ?, template_path = ?, face_data = ?, last_access = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getUserId());
            pstmt.setString(3, user.getTemplatePath());
            pstmt.setBytes(4, user.getFaceData());
            pstmt.setTimestamp(5, user.getLastAccess() != null ? 
                Timestamp.valueOf(user.getLastAccess()) : null);
            pstmt.setInt(6, user.getId());
            
            int result = pstmt.executeUpdate();
            logger.info("User updated: {}", user.getName());
            return result > 0;
            
        } catch (SQLException e) {
            logger.error("Failed to update user: {}", user.getName(), e);
            return false;
        }
    }
    
    /**
     * Log authentication attempt
     * @param log AuthLog object
     */
    public void logAuthAttempt(AuthLog log) {
        String sql = "INSERT INTO auth_logs (user_id, result, confidence, ip_address, details) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, log.getUserId());
            pstmt.setString(2, log.getResult());
            pstmt.setDouble(3, log.getConfidence());
            pstmt.setString(4, log.getIpAddress());
            pstmt.setString(5, log.getDetails());
            
            pstmt.executeUpdate();
            logger.debug("Auth attempt logged: {} - {}", log.getUserId(), log.getResult());
            
        } catch (SQLException e) {
            logger.error("Failed to log auth attempt", e);
        }
    }

    /**
     * Mark attendance for a user
     * @param userId User identifier (roll number or unique id)
     * @param name User's name
     * @return true if attendance recorded successfully
     */
    public boolean markAttendance(String userId, String name) {
        String sql = "INSERT INTO attendance (user_id, name, status, timestamp) VALUES (?, ?, ?, CURRENT_TIMESTAMP)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, name);
            pstmt.setString(3, "present");
            int result = pstmt.executeUpdate();
            logger.info("Marked attendance for {} ({}).", name, userId);
            return result > 0;
        } catch (SQLException e) {
            logger.error("Failed to mark attendance for {} ({}).", name, userId, e);
            return false;
        }
    }

    /**
     * Insert a pending attendance entry (requires admin approval)
     */
    public boolean addPendingAttendance(String userId, String name, double confidence, byte[] faceImage) {
        String sql = "INSERT INTO attendance (user_id, name, status, confidence, face_image, timestamp) VALUES (?, ?, 'pending', ?, ?, CURRENT_TIMESTAMP)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, name);
            pstmt.setDouble(3, confidence);
            pstmt.setBytes(4, faceImage);
            int result = pstmt.executeUpdate();
            logger.info("Added pending attendance for {} ({}), confidence={}", name, userId, confidence);
            return result > 0;
        } catch (SQLException e) {
            logger.error("Failed to add pending attendance for {} ({}).", name, userId, e);
            return false;
        }
    }

    /**
     * Get pending attendance entries
     */
    public java.util.List<PendingAttendance> getPendingAttendances() {
        java.util.List<PendingAttendance> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE status = 'pending' ORDER BY timestamp ASC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                PendingAttendance p = new PendingAttendance();
                p.setId(rs.getInt("id"));
                p.setUserId(rs.getString("user_id"));
                p.setName(rs.getString("name"));
                Timestamp ts = rs.getTimestamp("timestamp");
                if (ts != null) p.setTimestamp(ts.toLocalDateTime());
                p.setStatus(rs.getString("status"));
                try { p.setConfidence(rs.getDouble("confidence")); } catch (Exception ignored) {}
                try { p.setFaceImage(rs.getBytes("face_image")); } catch (Exception ignored) {}
                list.add(p);
            }
        } catch (SQLException e) {
            logger.error("Failed to get pending attendances", e);
        }
        return list;
    }

    /**
     * Approve a pending attendance entry (set status to present)
     */
    public boolean approveAttendance(int attendanceId) {
        String sql = "UPDATE attendance SET status = 'present', timestamp = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, attendanceId);
            int r = pstmt.executeUpdate();
            logger.info("Approved attendance id={}", attendanceId);
            return r > 0;
        } catch (SQLException e) {
            logger.error("Failed to approve attendance id={}", attendanceId, e);
            return false;
        }
    }

    /**
     * Reject a pending attendance entry (set status to rejected)
     */
    public boolean rejectAttendance(int attendanceId) {
        String sql = "UPDATE attendance SET status = 'rejected' WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, attendanceId);
            int r = pstmt.executeUpdate();
            logger.info("Rejected attendance id={}", attendanceId);
            return r > 0;
        } catch (SQLException e) {
            logger.error("Failed to reject attendance id={}", attendanceId, e);
            return false;
        }
    }
    
    /**
     * Get recent authentication logs
     * @param limit Number of logs to retrieve
     * @return List of authentication logs
     */
    public List<AuthLog> getRecentAuthLogs(int limit) {
        List<AuthLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM auth_logs ORDER BY timestamp DESC LIMIT ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                logs.add(createAuthLogFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to get recent auth logs", e);
        }
        
        return logs;
    }
    
    /**
     * Create User object from ResultSet
     * @param rs ResultSet
     * @return User object
     * @throws SQLException if error reading from ResultSet
     */
    private User createUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setUserId(rs.getString("user_id"));
        user.setTemplatePath(rs.getString("template_path"));
        user.setFaceData(rs.getBytes("face_data"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        
        Timestamp lastAccess = rs.getTimestamp("last_access");
        if (lastAccess != null) {
            user.setLastAccess(lastAccess.toLocalDateTime());
        }
        
        user.setActive(rs.getBoolean("is_active"));
        return user;
    }
    
    /**
     * Create AuthLog object from ResultSet
     * @param rs ResultSet
     * @return AuthLog object
     * @throws SQLException if error reading from ResultSet
     */
    private AuthLog createAuthLogFromResultSet(ResultSet rs) throws SQLException {
        AuthLog log = new AuthLog();
        log.setId(rs.getInt("id"));
        log.setUserId(rs.getString("user_id"));
        log.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        log.setResult(rs.getString("result"));
        log.setConfidence(rs.getDouble("confidence"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setDetails(rs.getString("details"));
        return log;
    }
    
    /**
     * Close database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }
    
    /**
     * Get database connection
     * @return Connection object
     */
    public Connection getConnection() {
        return connection;
    }
}
