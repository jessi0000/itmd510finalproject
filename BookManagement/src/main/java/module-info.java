module huang.bookmanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires org.slf4j;


    exports huang.bookmanagement;
    exports huang.bookmanagement.dao;
    exports huang.bookmanagement.controllers;
    exports huang.bookmanagement.models;

    opens huang.bookmanagement to javafx.fxml;
    opens huang.bookmanagement.controllers to javafx.fxml;
    opens huang.bookmanagement.models to javafx.fxml;
    opens huang.bookmanagement.dao to javafx.fxml;
}
