package huang.bookmanagement.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {
    private static final Logger logger = LoggerFactory.getLogger(DBConnect.class);

    private static final String URL = "jdbc:mysql://www.papademas.net:3307/510fp?autoReconnect=true&useSSL=false";
    private static final String USER = "fp510";
    private static final String PASSWORD = "510";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER);
            logger.info("Database driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.error("DB Driver Error: {}", e.getMessage(), e);
        }
    }

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            if (conn != null && conn.isValid(5)) {
                logger.info("Database connection established and validated");
                return conn;
            }
        } catch (SQLException e) {
            logger.error("DB Connection Error", e);
        }
        logger.error("Failed to establish valid database connection");
        return null;
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.error("Connection test failed: {}", e.getMessage(), e);
            return false;
        }
    }
}
