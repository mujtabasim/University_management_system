module university.management.system {
    requires javafx.controls;
    requires javafx.fxml;

    opens controllers to javafx.fxml;
    opens models to javafx.base;

    exports app;
    exports controllers;
    exports models;
    exports security;
    exports services;
    exports filehandling;
    exports interfaces;
}
