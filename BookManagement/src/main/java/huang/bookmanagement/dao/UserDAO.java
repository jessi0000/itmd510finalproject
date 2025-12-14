package huang.bookmanagement.dao;

import huang.bookmanagement.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    public boolean createTableIfNotExists() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                logger.error("Cannot create table: database connection is null");
                return false;
            }

            if (tableExists(conn, "jhuan_510_users")) {
                logger.info("Table jhuan_510_users already exists");
                return true;
            }

            String sql = """
                CREATE TABLE jhuan_510_users (
                    uid INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    admin TINYINT(1) DEFAULT 0
                )
                """;

            stmt = conn.createStatement();
            stmt.execute(sql);

            logger.info("Table jhuan_510_users created successfully");
            return true;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1050 || e.getSQLState().equals("42101")) {
                logger.info("Table jhuan_510_users already exists (detected via exception)");
                return true;
            }
            logger.error("SQL Error Code: {}, SQL State: {}", e.getErrorCode(), e.getSQLState());
            logger.error("Failed to create table jhuan_510_users: {}", e.getMessage(), e);
            return false;
        } finally {
            closeResources(stmt, null);
        }
    }

    private void closeResources(Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            logger.warn("Error closing resources: {}", e.getMessage());
        }
    }

    private boolean tableExists(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet tables = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    public int insert(User user) {
        String sql = "INSERT INTO jhuan_510_users (username, password, admin) VALUES (?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPassword());
                stmt.setBoolean(3, user.getAdmin());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int uid = generatedKeys.getInt(1);
                        user.setUid(uid);
                        return uid;
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting user: {}", e.getMessage(), e);
            return -1;
        }
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM jhuan_510_users WHERE username = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                logger.error("Database connection is null in findByUsername");
                return null;
            }

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUid(rs.getInt("uid"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setAdmin(rs.getBoolean("admin"));
                    return user;
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding user by username {}: {}", username, e.getMessage(), e);
        }
        return null;
    }

    public boolean update(User user) {
        String sql = "UPDATE jhuan_510_users SET username = ?, password = ?, admin = ? WHERE uid = ?";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPassword());
                stmt.setBoolean(3, user.getAdmin());
                stmt.setInt(4, user.getUid());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    logger.warn("Update user failed, no rows affected for uid: {}", user.getUid());
                    return false;
                }
                logger.debug("Successfully updated user with uid: {}", user.getUid());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating user with uid {}: {}", user.getUid(), e.getMessage(), e);
            return false;
        }
    }

    public List<User> getAllUsers() {
        String sql = "SELECT * FROM jhuan_510_users ORDER BY username";
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    User user = new User();
                    user.setUid(rs.getInt("uid"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setAdmin(rs.getBoolean("admin"));
                    users.add(user);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting all users: {}", e.getMessage(), e);
        }
        return users;
    }

    public boolean delete(int uid) {
        String sql = "DELETE FROM jhuan_510_users WHERE uid = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, uid);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}