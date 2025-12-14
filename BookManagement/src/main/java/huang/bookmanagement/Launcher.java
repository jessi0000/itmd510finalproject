package huang.bookmanagement;

import huang.bookmanagement.dao.*;
import huang.bookmanagement.models.User;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Launcher extends Application {
    private static final Logger logger = LoggerFactory.getLogger(Launcher.class);

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
        logger.info("Application initialization started");

        if (!DBConnect.testConnection()) {
            logger.error("Critical: Database connection failed during initialization");
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR,
                        "Failed to connect to database. Please check if database service is running and connection configuration is correct.",
                        ButtonType.OK);
                alert.setTitle("Database Connection Error");
                alert.setHeaderText("Database Connection Failed");
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    Platform.exit();
                }
            });
            throw new RuntimeException("Database connection failed");
        }

        UserDAO userDAO = new UserDAO();
        userDAO.createTableIfNotExists();

        BookDAO bookDAO = new BookDAO();
        bookDAO.createTableIfNotExists();

        RecordDAO recordDAO = new RecordDAO();
        recordDAO.createTableIfNotExists();

        if (!verifyTablesExist()) {
            logger.error("Critical: Table creation verification failed");
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR,
                        "Failed to create database tables. Please check database permissions and configuration.",
                        ButtonType.OK);
                alert.setTitle("Table Creation Failed");
                alert.setHeaderText("Unable to create required database tables");
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    Platform.exit();
                }
            });
            throw new RuntimeException("Table verification failed");
        }

        createDefaultAdmin(userDAO);

        logger.info("Database initialization completed successfully");
    }

    private boolean verifyTablesExist() {
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return false;

            DatabaseMetaData meta = conn.getMetaData();
            boolean usersExists = tableExists(meta, "jhuan_510_users");
            boolean booksExists = tableExists(meta, "jhuan_510_books");
            boolean recordsExists = tableExists(meta, "jhuan_510_records");

            logger.info("Table verification results - Users: {}, Books: {}, Records: {}",
                    usersExists, booksExists, recordsExists);

            return usersExists && booksExists && recordsExists;
        } catch (SQLException e) {
            logger.error("Error verifying tables: {}", e.getMessage(), e);
            return false;
        }
    }

    private boolean tableExists(DatabaseMetaData meta, String tableName) throws SQLException {
        try (ResultSet tables = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    private void createDefaultAdmin(UserDAO userDAO) {
        User existingAdmin = userDAO.findByUsername("admin");
        if (existingAdmin == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setAdmin(true);

            int adminId = userDAO.insert(admin);
            if (adminId > 0) {
                logger.info("Default admin account created with ID: {}", adminId);
            } else {
                logger.warn("Failed to create default admin account");
            }
        } else {
            logger.info("Admin account already exists");
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setTitle("Book Management System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();

        logger.info("Login screen displayed successfully");
    }
}