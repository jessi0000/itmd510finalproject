package huang.bookmanagement.controllers;

import huang.bookmanagement.dao.UserDAO;
import huang.bookmanagement.models.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    public AnchorPane loginPane;

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button login_b;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Username and password cannot be empty.");
            return;
        }

        // Find user
        User foundUser = userDAO.findByUsername(username);

        if (foundUser == null) {
            logger.info("Login attempt failed: User does not exist. {}", username);
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect username or password.");
            return;
        }

        if (foundUser.getPassword().equals(password)) {
            logger.info("User '{}' logged in successfully.", username);

            try {
                // Load FXML file
                URL fxmlUrl = getClass().getResource("/views/userPane.fxml");
                if (fxmlUrl == null) {
                    logger.error("FXML file not found at /views/userPane.fxml");
                    showAlert(Alert.AlertType.ERROR, "File Error", "Cannot find user interface file.");
                    return;
                }

                FXMLLoader loader = new FXMLLoader(fxmlUrl);
                Parent root = loader.load();

                // Get controller and pass user data
                Object controller = loader.getController();

                if (controller instanceof UserController userController) {
                    userController.initializeUserData(foundUser);
                } else {
                    logger.error("Controller type mismatch! Expected: UserController, Actual: {}",
                            (controller != null ? controller.getClass().getName() : "null"));
                    showAlert(Alert.AlertType.ERROR, "Controller Error", "User interface controller is not properly configured.");
                    return;
                }

                // Switch scene
                Stage currentStage = (Stage) login_b.getScene().getWindow();
                Scene userScene = new Scene(root);
                currentStage.setScene(userScene);
                currentStage.setTitle("Book Management System - User Panel");
                currentStage.centerOnScreen();

            } catch (Exception e) {
                logger.error("Failed to load user panel: {}", e.getMessage(), e);

                String errorMsg = "Failed to load user interface!\n\n" +
                        "Error Type: " + e.getClass().getName() + "\n" +
                        "Error Message: " + e.getMessage() + "\n\n" +
                        "Possible Causes:\n" +
                        "1. FXML file format error\n" +
                        "2. Controller class issues\n" +
                        "3. Missing JavaFX components";

                TextArea textArea = new TextArea(errorMsg);
                textArea.setEditable(false);
                textArea.setWrapText(true);

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Loading Error");
                alert.setHeaderText("Unable to load user interface");
                alert.getDialogPane().setContent(textArea);
                alert.setResizable(true);
                alert.getDialogPane().setPrefSize(500, 300);
                alert.showAndWait();
            }

        } else {
            logger.info("Login attempt failed: User: {}, Incorrect password.", username);
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect username or password.");
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Register New User");
        dialog.setHeaderText("Please enter registration information");

        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField newUsernameField = new TextField();
        newUsernameField.setPromptText("Username");
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Password");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(newUsernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(newPasswordField, 1, 1);
        grid.add(new Label("Confirm Password:"), 0, 2);
        grid.add(confirmPasswordField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                String newUsername = newUsernameField.getText();
                String newPassword = newPasswordField.getText();
                String confirmNewPassword = confirmPasswordField.getText();

                if (newUsername.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Registration Error", "All fields must be filled.");
                    return null;
                }

                if (!newPassword.equals(confirmNewPassword)) {
                    showAlert(Alert.AlertType.ERROR, "Registration Error", "Passwords do not match.");
                    return null;
                }

                // Check if username already exists
                User existingUser = userDAO.findByUsername(newUsername);
                if (existingUser != null) {
                    showAlert(Alert.AlertType.ERROR, "Registration Error", "Username '" + newUsername + "' already exists.");
                    return null;
                }

                // Create new user
                User newUser = new User();
                newUser.setUsername(newUsername);
                newUser.setPassword(newPassword);
                newUser.setAdmin(false);

                // Insert into database
                int newUserId = userDAO.insert(newUser);
                if (newUserId > 0) {
                    logger.info("New user '{}' registered successfully, ID: {}.", newUsername, newUserId);
                    showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "User '" + newUsername + "' has been created.");
                    return newUsername;
                } else {
                    logger.error("Failed to register user '{}'.", newUsername);
                    showAlert(Alert.AlertType.ERROR, "Registration Failed", "Unable to create user. Please try again.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleExit(ActionEvent event) {
        logger.info("Application exit requested.");
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}