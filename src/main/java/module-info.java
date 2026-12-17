module cl.duoc.bikelab {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.bikelab to javafx.fxml;
    opens cl.duoc.bikelab.controller to javafx.fxml;
    opens cl.duoc.bikelab.model to javafx.base;

    exports cl.duoc.bikelab;
    exports cl.duoc.bikelab.controller;
    exports cl.duoc.bikelab.model;
    exports cl.duoc.bikelab.repository;
    exports cl.duoc.bikelab.dao;
}
