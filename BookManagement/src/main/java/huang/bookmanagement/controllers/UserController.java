package huang.bookmanagement.controllers;

import huang.bookmanagement.dao.BookDAO;
import huang.bookmanagement.dao.RecordDAO;
import huang.bookmanagement.dao.UserDAO;
import huang.bookmanagement.models.Book;
import huang.bookmanagement.models.Record;
import huang.bookmanagement.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class UserController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private BookDAO bookDAO = new BookDAO();
    private RecordDAO recordDAO = new RecordDAO();
    private UserDAO userDAO = new UserDAO();

    private User currentUser;

    @FXML private Label welcomeLabel;
    @FXML private Button logoutButton;
    @FXML private VBox navPane;
    @FXML private ScrollPane contentScrollPane;
    @FXML private VBox contentArea;
    @FXML private VBox actionPane;
    @FXML private Button dynamicActionButton;
    @FXML private Button viewMyBooksBtn;
    @FXML private Button viewAvailableBooksBtn;

    private Button manageBooksBtn;
    private Button manageUsersBtn;
    private Button manageRecordsBtn;
    private Button viewUserTableBtn;

    private TableView<?> currentTableView;
    private ObservableList<?> currentItemList;

    private enum ViewType {
        MY_BOOKS,
        AVAILABLE_BOOKS,
        MANAGE_BOOKS,
        MANAGE_USERS,
        MANAGE_RECORDS,
        VIEW_USER_TABLE
    }
    private ViewType currentView = ViewType.MY_BOOKS;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("UserController initialized");
        dynamicActionButton.setDisable(true);
    }

    public void initializeUserData(User user) {
        this.currentUser = user;
        logger.info("User '{}' data initialized, admin status: {}", user.getUsername(), user.getAdmin());

        welcomeLabel.setText("Hello, " + user.getUsername() + "!");
        setupNavigationBar();
        switchToMyBooksView();
    }

    private void setupNavigationBar() {
        if (currentUser.getAdmin()) {
            Separator adminSeparator = new Separator();
            adminSeparator.setPadding(new Insets(10, 0, 10, 0));
            navPane.getChildren().add(adminSeparator);

            // Admin navigation buttons
            manageBooksBtn = new Button("Manage Books");
            manageBooksBtn.setStyle("-fx-alignment: CENTER_LEFT;");
            manageBooksBtn.setMaxWidth(Double.MAX_VALUE);
            manageBooksBtn.setOnAction(e -> switchToManageBooksView());

            manageUsersBtn = new Button("Manage Users");
            manageUsersBtn.setStyle("-fx-alignment: CENTER_LEFT;");
            manageUsersBtn.setMaxWidth(Double.MAX_VALUE);
            manageUsersBtn.setOnAction(e -> switchToManageUsersView());

            manageRecordsBtn = new Button("Manage Records");
            manageRecordsBtn.setStyle("-fx-alignment: CENTER_LEFT;");
            manageRecordsBtn.setMaxWidth(Double.MAX_VALUE);
            manageRecordsBtn.setOnAction(e -> switchToManageRecordsView());

            viewUserTableBtn = new Button("View User Table");
            viewUserTableBtn.setStyle("-fx-alignment: CENTER_LEFT;");
            viewUserTableBtn.setMaxWidth(Double.MAX_VALUE);
            viewUserTableBtn.setOnAction(e -> switchToUserTableView());

            navPane.getChildren().addAll(manageBooksBtn, manageUsersBtn, manageRecordsBtn, viewUserTableBtn);
        }
    }

    @FXML
    private void switchToMyBooksView() {
        currentView = ViewType.MY_BOOKS;
        dynamicActionButton.setText("Return Selected Books");
        dynamicActionButton.setDisable(true);

        contentArea.getChildren().clear();

        TableView<Book> tableView = new TableView<>();
        ObservableList<Book> bookList = FXCollections.observableArrayList();

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<Book, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            dynamicActionButton.setDisable(tableView.getSelectionModel().getSelectedItems().isEmpty());
        });

        tableView.getColumns().addAll(titleCol, authorCol, isbnCol, categoryCol);

        try {
            List<Book> borrowedBooks = recordDAO.getBorrowedBooksByUser(currentUser.getUid());
            if (borrowedBooks != null && !borrowedBooks.isEmpty()) {
                bookList.addAll(borrowedBooks);
            } else {
                contentArea.getChildren().add(new Label("You haven't borrowed any books yet."));
            }
        } catch (Exception e) {
            logger.error("Failed to load user books: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading your books: " + e.getMessage()));
        }

        tableView.setItems(bookList);
        currentTableView = tableView;
        currentItemList = bookList;

        contentArea.getChildren().add(tableView);
    }

    @FXML
    private void switchToAvailableBooksView() {
        currentView = ViewType.AVAILABLE_BOOKS;
        dynamicActionButton.setText("Borrow Selected Books");
        dynamicActionButton.setDisable(true);

        contentArea.getChildren().clear();

        TableView<Book> tableView = new TableView<>();
        ObservableList<Book> bookList = FXCollections.observableArrayList();

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<Book, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Book, Boolean> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        tableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            dynamicActionButton.setDisable(tableView.getSelectionModel().getSelectedItems().isEmpty());
        });

        tableView.getColumns().addAll(titleCol, authorCol, isbnCol, categoryCol, availableCol);

        try {
            List<Book> availableBooks = bookDAO.getAvailableBooks();
            if (availableBooks != null && !availableBooks.isEmpty()) {
                bookList.addAll(availableBooks);
            } else {
                contentArea.getChildren().add(new Label("No available books at the moment."));
            }
        } catch (Exception e) {
            logger.error("Failed to load available books: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading available books: " + e.getMessage()));
        }

        tableView.setItems(bookList);
        currentTableView = tableView;
        currentItemList = bookList;

        contentArea.getChildren().add(tableView);
    }

    private void switchToManageBooksView() {
        currentView = ViewType.MANAGE_BOOKS;
        dynamicActionButton.setText("Delete Selected Books");
        dynamicActionButton.setDisable(true);

        contentArea.getChildren().clear();

        TableView<Book> tableView = new TableView<>();
        ObservableList<Book> bookList = FXCollections.observableArrayList();

        // Set table columns
        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<Book, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Book, Boolean> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        // Set the style so that unavailable books are displayed in red.
        availableCol.setCellFactory(column -> {
            return new TableCell<Book, Boolean>() {
                @Override
                protected void updateItem(Boolean item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item.toString());
                        if (!item) {
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                        }
                    }
                }
            };
        });

        // Add multi-selection functionality.
        tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE); // Keep multiple selections
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            ObservableList<Book> selected = tableView.getSelectionModel().getSelectedItems();
            if (selected.isEmpty()) {
                dynamicActionButton.setDisable(true);
            } else if (selected.size() == 1) {
                // Single choice: Enable Modify
                dynamicActionButton.setText("Modify Selected Book");
                dynamicActionButton.setDisable(false);
            } else {
                // Multiple choice: Only allow "Mark as Available" (if there are unavailable books)
                boolean hasUnavailable = selected.stream().anyMatch(b -> !b.getAvailable());
                if (hasUnavailable) {
                    dynamicActionButton.setText("Mark as Available");
                    dynamicActionButton.setDisable(false);
                } else {
                    // Multiple selections are allowed and all options are available: The main button is disabled (or it can be set to Delete, but as per your request, the main function is Modify).
                    dynamicActionButton.setDisable(true);
                }
            }
        });

        tableView.getColumns().addAll(titleCol, authorCol, isbnCol, categoryCol, availableCol);

        try {
            List<Book> allBooks = bookDAO.getAllBooks();
            if (allBooks != null && !allBooks.isEmpty()) {
                bookList.addAll(allBooks);
            } else {
                contentArea.getChildren().add(new Label("No books in the database."));
            }
        } catch (Exception e) {
            logger.error("Failed to load all books.: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading books: " + e.getMessage()));
        }

        tableView.setItems(bookList);
        currentTableView = tableView;
        currentItemList = bookList;


        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(0, 0, 10, 0));


        Button addBookBtn = new Button("Add New Book");
        addBookBtn.setOnAction(e -> showAddBookDialog());
        addBookBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");


        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> switchToManageBooksView());
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        buttonBox.getChildren().addAll(addBookBtn, refreshBtn);


        VBox container = new VBox(10);
        container.getChildren().addAll(buttonBox, tableView);
        contentArea.getChildren().add(container);
    }

    private void switchToManageUsersView() {
        currentView = ViewType.MANAGE_USERS;
        dynamicActionButton.setText("Modify Selected User");
        dynamicActionButton.setDisable(true);
        contentArea.getChildren().clear();

        TableView<User> tableView = new TableView<>();
        ObservableList<User> userList = FXCollections.observableArrayList();

        TableColumn<User, Integer> uidCol = new TableColumn<>("User ID");
        uidCol.setCellValueFactory(new PropertyValueFactory<>("uid"));
        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<User, Boolean> adminCol = new TableColumn<>("Is Admin");
        adminCol.setCellValueFactory(new PropertyValueFactory<>("admin"));


        tableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            User selected = tableView.getSelectionModel().getSelectedItem();

            boolean enabled = selected != null && selected.getUid() != currentUser.getUid();
            dynamicActionButton.setDisable(!enabled);
        });

        tableView.getColumns().addAll(uidCol, usernameCol, adminCol);

        try {
            List<User> allUsers = userDAO.getAllUsers();
            if (allUsers != null) {
                for (User user : allUsers) {
                    if (user.getUid() != currentUser.getUid()) {
                        userList.add(user);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to load users: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading users: " + e.getMessage()));
        }

        if (userList.isEmpty()) {
            contentArea.getChildren().add(new Label("No other users to manage."));
        } else {
            tableView.setItems(userList);
            currentTableView = tableView;
            currentItemList = userList;
            contentArea.getChildren().add(tableView);
        }


        Button addUserBtn = new Button("Add New User");
        addUserBtn.setOnAction(e -> showAddUserDialog());
        VBox container = new VBox(10);
        container.getChildren().addAll(addUserBtn, tableView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(container);
    }

    private void switchToManageRecordsView() {
        currentView = ViewType.MANAGE_RECORDS;
        dynamicActionButton.setText("Modify Selected Record");
        dynamicActionButton.setDisable(true);

        contentArea.getChildren().clear();

        TableView<Record> tableView = new TableView<>();
        ObservableList<Record> recordList = FXCollections.observableArrayList();

        TableColumn<Record, Integer> ridCol = new TableColumn<>("Record ID");
        ridCol.setCellValueFactory(new PropertyValueFactory<>("rid"));

        TableColumn<Record, Integer> uidCol = new TableColumn<>("User ID");
        uidCol.setCellValueFactory(new PropertyValueFactory<>("uid"));

        TableColumn<Record, Integer> bidCol = new TableColumn<>("Book ID");
        bidCol.setCellValueFactory(new PropertyValueFactory<>("bid"));

        TableColumn<Record, String> borrowDateCol = new TableColumn<>("Borrow Date");
        borrowDateCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getBorrowDate().toString()
                )
        );

        TableColumn<Record, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getDueDate().toString()
                )
        );

        TableColumn<Record, Boolean> returnedCol = new TableColumn<>("Returned");
        returnedCol.setCellValueFactory(new PropertyValueFactory<>("returned"));

        tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (tableView.getSelectionModel().getSelectedItems().isEmpty()) {
                dynamicActionButton.setDisable(true);
            } else {
                Record selectedRecord = tableView.getSelectionModel().getSelectedItem();
                if (selectedRecord.getReturned()) {
                    dynamicActionButton.setText("Modify");
                } else {
                    dynamicActionButton.setText("Modify");
                }
                dynamicActionButton.setDisable(false);
            }
        });

        tableView.getColumns().addAll(ridCol, uidCol, bidCol, borrowDateCol, dueDateCol, returnedCol);

        try {
            List<Record> allRecords = recordDAO.getAllRecords();
            if (allRecords != null && !allRecords.isEmpty()) {
                recordList.addAll(allRecords);
            } else {
                contentArea.getChildren().add(new Label("No records in the database."));
            }
        } catch (Exception e) {
            logger.error("Failed to load records: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading records: " + e.getMessage()));
        }

        tableView.setItems(recordList);
        currentTableView = tableView;
        currentItemList = recordList;
        contentArea.getChildren().add(tableView);
    }

    private void switchToUserTableView(){
        currentView = ViewType.VIEW_USER_TABLE;
        dynamicActionButton.setDisable(true);

        contentArea.getChildren().clear();

        TableView<User> tableView = new TableView<>();
        ObservableList<User> userList = FXCollections.observableArrayList();

        TableColumn<User, Integer> uidCol = new TableColumn<>("User ID");
        uidCol.setCellValueFactory(new PropertyValueFactory<>("uid"));

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> passwordCol = new TableColumn<>("Password");
        passwordCol.setCellValueFactory(new PropertyValueFactory<>("password"));

        TableColumn<User, Boolean> adminCol = new TableColumn<>("Is Admin");
        adminCol.setCellValueFactory(new PropertyValueFactory<>("admin"));

        tableView.getColumns().addAll(uidCol, usernameCol, passwordCol, adminCol);

        try {
            List<User> allUsers = userDAO.getAllUsers();
            if (allUsers != null && !allUsers.isEmpty()) {
                userList.addAll(allUsers);
            } else {
                contentArea.getChildren().add(new Label("No users in the database."));
            }
        } catch (Exception e) {
            logger.error("Failed to load user table: {}", e.getMessage(), e);
            contentArea.getChildren().add(new Label("Error loading user table: " + e.getMessage()));
        }

        tableView.setItems(userList);
        currentTableView = tableView;
        currentItemList = userList;

        contentArea.getChildren().add(tableView);
    }

    private void deleteSelectedBooks(ObservableList<Book> selectedBooks) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete selected books?");
        confirmAlert.setContentText("You are about to permanently delete " + selectedBooks.size() + " book(s).");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int successCount = 0;

            for (Book book : selectedBooks) {
                try {
                    boolean success = bookDAO.delete(book.getBid());
                    if (success) {
                        successCount++;
                        logger.info("Book deleted: {}", book.getTitle());
                    }
                } catch (Exception e) {
                    logger.error("Error deleting book {}: {}", book.getTitle(), e.getMessage());
                }
            }

            showAlert(Alert.AlertType.INFORMATION, "Delete Result",
                    "Successfully deleted " + successCount + " out of " + selectedBooks.size() + " book(s).");

            switchToManageBooksView();
        }
    }

    private void showAddBookDialog() {
        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle("Add New Book");
        dialog.setHeaderText("Enter book details:");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Title");
        TextField authorField = new TextField();
        authorField.setPromptText("Author");
        TextField isbnField = new TextField();
        isbnField.setPromptText("ISBN");
        TextField categoryField = new TextField();
        categoryField.setPromptText("Category");
        CheckBox availableCheckBox = new CheckBox("Available");
        availableCheckBox.setSelected(true);

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Author:"), 0, 1);
        grid.add(authorField, 1, 1);
        grid.add(new Label("ISBN:"), 0, 2);
        grid.add(isbnField, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryField, 1, 3);
        grid.add(new Label("Available:"), 0, 4);
        grid.add(availableCheckBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Book book = new Book();
                book.setTitle(titleField.getText());
                book.setAuthor(authorField.getText());
                book.setIsbn(isbnField.getText());
                book.setCategory(categoryField.getText());
                book.setAvailable(availableCheckBox.isSelected());
                return book;
            }
            return null;
        });

        Optional<Book> result = dialog.showAndWait();
        result.ifPresent(book -> {
            try {
                int bookId = bookDAO.insert(book);
                if (bookId > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Book added successfully!");
                    switchToManageBooksView();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to add book.");
                }
            } catch (Exception e) {
                logger.error("Failed to add book: {}", e.getMessage(), e);
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add book: " + e.getMessage());
            }
        });
    }

    private void markAsAvailable(ObservableList<Book> selectedBooks) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Action");
        confirmAlert.setHeaderText("Mark books as available?");
        confirmAlert.setContentText("You are about to mark " + selectedBooks.size() + " book(s) as available for borrowing.\n\nNote: This will not affect current borrow records.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int successCount = 0;

            for (Book book : selectedBooks) {
                try {
                    // 检查图书当前是否不可用
                    if (!book.getAvailable()) {
                        book.setAvailable(true);
                        boolean success = bookDAO.update(book);
                        if (success) {
                            successCount++;
                            logger.info("Book marked as available: {}", book.getTitle());
                        }
                    }
                } catch (Exception e) {
                    logger.error("Error marking book as available {}: {}", book.getTitle(), e.getMessage());
                }
            }

            showAlert(Alert.AlertType.INFORMATION, "Update Result",
                    "Successfully marked " + successCount + " out of " + selectedBooks.size() + " book(s) as available.");

            // 刷新视图
            switchToManageBooksView();
        }
    }

    private void showAddUserDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Enter user details:");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        CheckBox adminCheckBox = new CheckBox("Is Admin");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("Admin:"), 0, 2);
        grid.add(adminCheckBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                User newUser = new User();
                newUser.setUsername(usernameField.getText());
                newUser.setPassword(passwordField.getText());
                newUser.setAdmin(adminCheckBox.isSelected());
                return newUser;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(user -> {
            try {
                int userId = userDAO.insert(user);
                if (userId > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "User added successfully!");
                    switchToManageUsersView();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to add user.");
                }
            } catch (Exception e) {
                logger.error("Failed to add user: {}", e.getMessage(), e);
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add user: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleDynamicAction(ActionEvent event) {
        if (currentTableView == null || currentItemList == null) {
            return;
        }

        // --- Manage Records ---
        if (currentView == ViewType.MANAGE_RECORDS && currentTableView.getSelectionModel().getSelectedItems().size() == 1) {
            Record selectedRecord = (Record) currentTableView.getSelectionModel().getSelectedItem();
            handleRecordAction(selectedRecord);
            return;
        }

        // --- Manage Users ---
        if (currentView == ViewType.MANAGE_USERS) {
            @SuppressWarnings("unchecked")
            ObservableList<User> selectedUsers = ((TableView<User>) currentTableView).getSelectionModel().getSelectedItems();
            if (selectedUsers.size() == 1) {
                handleUserAction(selectedUsers.get(0));
                return;
            } else {
                showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select exactly one user.");
                return;
            }
        }


        if (currentView == ViewType.MANAGE_BOOKS) {
            @SuppressWarnings("unchecked")
            ObservableList<Book> selectedBooks = ((TableView<Book>) currentTableView).getSelectionModel().getSelectedItems();
            if (selectedBooks.size() == 1 && "Modify Selected Book".equals(dynamicActionButton.getText())) {
                handleBookAction(selectedBooks.get(0));
                return;
            } else if ("Mark as Available".equals(dynamicActionButton.getText())) {
                markAsAvailable(selectedBooks);
                return;
            } else {

                deleteSelectedBooks(selectedBooks);
                return;
            }
        }

        if (currentView == ViewType.MY_BOOKS || currentView == ViewType.AVAILABLE_BOOKS) {
            @SuppressWarnings("unchecked")
            ObservableList<Book> selectedBooks = ((TableView<Book>) currentTableView).getSelectionModel().getSelectedItems();
            if (selectedBooks.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select at least one book.");
                return;
            }
            switch (currentView) {
                case MY_BOOKS:
                    returnSelectedBooks(selectedBooks);
                    break;
                case AVAILABLE_BOOKS:
                    borrowSelectedBooks(selectedBooks);
                    break;
                default:
                    break;
            }
        }
    }

    private void handleRecordAction(Record originalRecord) {
        Record editableRecord = new Record();
        editableRecord.setRid(originalRecord.getRid());
        editableRecord.setUid(originalRecord.getUid());
        editableRecord.setBid(originalRecord.getBid());
        editableRecord.setBorrowDate(originalRecord.getBorrowDate());
        editableRecord.setDueDate(originalRecord.getDueDate());
        editableRecord.setReturned(originalRecord.getReturned());

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit or Delete Record");
        dialog.setHeaderText("Record ID: " + editableRecord.getRid());


        ButtonType okButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteButton = new ButtonType("Delete");
        dialog.getDialogPane().getButtonTypes().addAll(okButton, deleteButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 30, 20, 30));

        TextField uidField = new TextField(String.valueOf(editableRecord.getUid()));
        TextField bidField = new TextField(String.valueOf(editableRecord.getBid()));
        DatePicker borrowDatePicker = new DatePicker();
        borrowDatePicker.setValue(editableRecord.getBorrowDate().toLocalDate());
        DatePicker dueDatePicker = new DatePicker();
        dueDatePicker.setValue(editableRecord.getDueDate().toLocalDate());
        CheckBox returnedCheckBox = new CheckBox();
        returnedCheckBox.setSelected(editableRecord.getReturned());

        grid.add(new Label("User ID:"), 0, 0);
        grid.add(uidField, 1, 0);
        grid.add(new Label("Book ID:"), 0, 1);
        grid.add(bidField, 1, 1);
        grid.add(new Label("Borrow Date:"), 0, 2);
        grid.add(borrowDatePicker, 1, 2);
        grid.add(new Label("Due Date:"), 0, 3);
        grid.add(dueDatePicker, 1, 3);
        grid.add(new Label("Returned:"), 0, 4);
        grid.add(returnedCheckBox, 1, 4);

        dialog.getDialogPane().setContent(grid);


        dialog.setResultConverter(dialogButton -> dialogButton);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            ButtonType button = result.get();
            if (button == okButton) {

                try {
                    editableRecord.setUid(Integer.parseInt(uidField.getText()));
                    editableRecord.setBid(Integer.parseInt(bidField.getText()));
                    editableRecord.setBorrowDate(Date.valueOf(borrowDatePicker.getValue()));
                    editableRecord.setDueDate(Date.valueOf(dueDatePicker.getValue()));
                    editableRecord.setReturned(returnedCheckBox.isSelected());

                    boolean success = recordDAO.update(editableRecord);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Record updated successfully.");
                        switchToManageRecordsView();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to update record.");
                    }
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter valid User ID and Book ID.");
                }
            } else if (button == deleteButton) {
                // Delete
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirm Deletion");
                confirm.setHeaderText("Delete record ID " + originalRecord.getRid() + "?");
                confirm.setContentText("This action cannot be undone. The book will be marked as available again.");
                Optional<ButtonType> delResult = confirm.showAndWait();

                if (delResult.isPresent() && delResult.get() == ButtonType.OK) {
                    try {
                        // Step 1:
                        boolean recordDeleted = recordDAO.delete(originalRecord.getRid());
                        if (!recordDeleted) {
                            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete the record.");
                            return;
                        }

                        // Step 2:
                        Book book = bookDAO.findById(originalRecord.getBid());
                        if (book != null) {
                            book.setAvailable(true);
                            bookDAO.update(book);
                        }

                        showAlert(Alert.AlertType.INFORMATION, "Success", "Record deleted successfully.");
                        switchToManageRecordsView();
                    } catch (Exception e) {
                        logger.error("Error deleting record: {}", e.getMessage(), e);
                        showAlert(Alert.AlertType.ERROR, "Database Error", "Delete failed: " + e.getMessage());
                    }
                }
            }
        }
    }

    private void confirmAndDeleteUser(User user) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete user: " + user.getUsername() + "?");
        confirm.setContentText("This will permanently delete the user account and all associated records.\nAre you sure?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {

                recordDAO.deleteRecordsByUserId(user.getUid());


                boolean deleted = userDAO.delete(user.getUid());
                if (deleted) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "User '" + user.getUsername() + "' deleted successfully.");
                    switchToManageUsersView();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete user.");
                }
            } catch (Exception e) {
                logger.error("Error deleting user {}: {}", user.getUsername(), e.getMessage(), e);
                showAlert(Alert.AlertType.ERROR, "Database Error", "Delete failed: " + e.getMessage());
            }
        }
    }

    private void handleBookAction(Book originalBook) {
        Book editableBook = new Book();
        editableBook.setBid(originalBook.getBid());
        editableBook.setTitle(originalBook.getTitle());
        editableBook.setAuthor(originalBook.getAuthor());
        editableBook.setIsbn(originalBook.getIsbn());
        editableBook.setCategory(originalBook.getCategory());
        editableBook.setAvailable(originalBook.getAvailable());

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modify or Delete Book");
        dialog.setHeaderText("Book ID: " + editableBook.getBid());

        ButtonType saveButton = new ButtonType("Save");
        ButtonType deleteButton = new ButtonType("Delete");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(saveButton, deleteButton, cancelButton);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 30, 10, 30));

        TextField titleField = new TextField(editableBook.getTitle());
        TextField authorField = new TextField(editableBook.getAuthor());
        TextField isbnField = new TextField(editableBook.getIsbn());
        TextField categoryField = new TextField(editableBook.getCategory());
        CheckBox availableCheckBox = new CheckBox();
        availableCheckBox.setSelected(editableBook.getAvailable());

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Author:"), 0, 1);
        grid.add(authorField, 1, 1);
        grid.add(new Label("ISBN:"), 0, 2);
        grid.add(isbnField, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryField, 1, 3);
        grid.add(new Label("Available:"), 0, 4);
        grid.add(availableCheckBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            ButtonType button = result.get();
            if (button == saveButton) {

                editableBook.setTitle(titleField.getText());
                editableBook.setAuthor(authorField.getText());
                editableBook.setIsbn(isbnField.getText());
                editableBook.setCategory(categoryField.getText());
                editableBook.setAvailable(availableCheckBox.isSelected());

                try {
                    boolean success = bookDAO.update(editableBook);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Book updated successfully.");
                        switchToManageBooksView();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to update book.");
                    }
                } catch (Exception e) {
                    logger.error("Error updating book: {}", e.getMessage(), e);
                    showAlert(Alert.AlertType.ERROR, "Error", "Update failed: " + e.getMessage());
                }
            } else if (button == deleteButton) {
                // Delete
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirm Deletion");
                confirm.setHeaderText("Delete book: " + originalBook.getTitle() + "?");
                confirm.setContentText("This will permanently delete the book and all associated records.\nAre you sure?");

                Optional<ButtonType> delResult = confirm.showAndWait();
                if (delResult.isPresent() && delResult.get() == ButtonType.OK) {
                    try {

                        boolean deleted = bookDAO.delete(originalBook.getBid());
                        if (deleted) {
                            showAlert(Alert.AlertType.INFORMATION, "Success", "Book deleted successfully.");
                            switchToManageBooksView();
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete book.");
                        }
                    } catch (Exception e) {
                        logger.error("Error deleting book: {}", e.getMessage(), e);
                        showAlert(Alert.AlertType.ERROR, "Error", "Delete failed: " + e.getMessage());
                    }
                }
            }
        }
    }

    private void handleUserAction(User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modify User");
        dialog.setHeaderText("User: " + user.getUsername() + " (ID: " + user.getUid() + ")");

        ButtonType promoteButton = new ButtonType(user.getAdmin() ? "Demote to User" : "Promote to Admin");
        ButtonType deleteButton = new ButtonType("Delete User");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(promoteButton, deleteButton, cancelButton);


        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 30, 10, 30));

        grid.add(new Label("Username:"), 0, 0);
        grid.add(new Label(user.getUsername()), 1, 0);
        grid.add(new Label("Is Admin:"), 0, 1);
        grid.add(new Label(user.getAdmin() ? "Yes" : "No"), 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()) {
            ButtonType btn = result.get();
            if (btn == promoteButton) {
                if (user.getAdmin()) {
                    demoteAdminToUser(user);
                } else {
                    promoteUserToAdmin(user);
                }
            } else if (btn == deleteButton) {
                confirmAndDeleteUser(user);
            }
            // Cancel: do nothing
        }
    }

    private void promoteUserToAdmin(User user) {
        if (user.getUid() == currentUser.getUid()) {
            showAlert(Alert.AlertType.WARNING, "Action Not Allowed", "You cannot promote yourself.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Promote User");
        confirm.setHeaderText("Promote to Admin?");
        confirm.setContentText("Are you sure you want to promote '" + user.getUsername() + "' to administrator?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                user.setAdmin(true);
                boolean success = userDAO.update(user);
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "User '" + user.getUsername() + "' is now an admin.");
                    switchToManageUsersView(); // 刷新
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to promote user.");
                }
            } catch (Exception e) {
                logger.error("Error promoting user: {}", e.getMessage(), e);
                showAlert(Alert.AlertType.ERROR, "Error", "Promotion failed: " + e.getMessage());
            }
        }
    }

    private void demoteAdminToUser(User user) {
        if (user.getUid() == currentUser.getUid()) {
            showAlert(Alert.AlertType.WARNING, "Action Not Allowed", "You cannot demote yourself.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Demote Admin");
        confirm.setHeaderText("Demote to User?");
        confirm.setContentText("Are you sure you want to demote '" + user.getUsername() + "' to regular user?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                user.setAdmin(false);
                boolean success = userDAO.update(user);
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "User '" + user.getUsername() + "' is now a regular user.");
                    switchToManageUsersView(); // 刷新
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to demote user.");
                }
            } catch (Exception e) {
                logger.error("Error demoting user: {}", e.getMessage(), e);
                showAlert(Alert.AlertType.ERROR, "Error", "Demotion failed: " + e.getMessage());
            }
        }
    }

    private void borrowSelectedBooks(ObservableList<Book> selectedBooks) {
        try {
            int currentBorrowedCount = recordDAO.getBorrowedCountByUser(currentUser.getUid());
            if (currentBorrowedCount + selectedBooks.size() > 5) {
                showAlert(Alert.AlertType.WARNING, "Borrow Limit",
                        "You can borrow at most 5 books.\nCurrently borrowed: " + currentBorrowedCount);
                return;
            }
        } catch (Exception e) {
            logger.error("Error checking borrow count: {}", e.getMessage());
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Borrow");
        confirmAlert.setHeaderText("Borrow selected books?");
        confirmAlert.setContentText("You are about to borrow " + selectedBooks.size() + " book(s).");
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int successCount = 0;
            for (Book book : selectedBooks) {
                try {

                    Book freshBook = bookDAO.findById(book.getBid());
                    if (freshBook == null || !freshBook.getAvailable()) {
                        logger.warn("Book '{}' is no longer available for borrowing.", book.getTitle());
                        continue; // 跳过不可用的书
                    }


                    Record record = new Record();
                    record.setUid(currentUser.getUid());
                    record.setBid(book.getBid());
                    record.setBorrowDate(Date.valueOf(LocalDate.now()));
                    record.setDueDate(Date.valueOf(LocalDate.now().plusDays(30)));
                    record.setReturned(false);

                    boolean recordInserted = recordDAO.insert(record);
                    if (recordInserted) {
                        book.setAvailable(false); // 更新内存中的对象
                        boolean bookUpdated = bookDAO.update(book); // 更新数据库

                        if (bookUpdated) {
                            successCount++;
                            logger.info("Book borrowed and marked as unavailable: {}", book.getTitle());
                        } else {
                            logger.error("Failed to mark book as unavailable: {}", book.getTitle());

                        }
                    }
                } catch (Exception e) {
                    logger.error("Error borrowing book {}: {}", book.getTitle(), e.getMessage());
                }
            }
            showAlert(Alert.AlertType.INFORMATION, "Borrow Result",
                    "Successfully borrowed " + successCount + " out of " + selectedBooks.size() + " book(s).");
            switchToAvailableBooksView(); // 刷新视图
        }
    }

    private void returnSelectedBooks(ObservableList<Book> selectedBooks) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Return");
        confirmAlert.setHeaderText("Return selected books?");
        confirmAlert.setContentText("You are about to return " + selectedBooks.size() + " book(s).");
        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            int successCount = 0;
            for (Book book : selectedBooks) {
                try {

                    boolean success = recordDAO.returnBook(currentUser.getUid(), book.getBid());
                    if (success) {
                        successCount++;
                        logger.info("Successfully returned book: {}", book.getTitle());
                    } else {
                        logger.warn("Failed to return book: {}", book.getTitle());
                    }
                } catch (Exception e) {
                    logger.error("Error returning book '{}': {}", book.getTitle(), e.getMessage(), e);
                }
            }


            showAlert(Alert.AlertType.INFORMATION, "Return Result",
                    "Successfully returned " + successCount + " out of " + selectedBooks.size() + " book(s).");


            switchToMyBooksView();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        logger.info("User '{}' logged out", currentUser.getUsername());

        try {
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Book Management System - Login");
            stage.show();
        } catch (IOException e) {
            logger.error("Failed to load login screen: {}", e.getMessage(), e);
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to logout: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}