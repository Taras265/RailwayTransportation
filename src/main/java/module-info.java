module railwaytransportation.railwaytransportation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;
    requires javafx.graphics;
    requires javafx.base;


    opens railwaytransportation.railwaytransportation to javafx.fxml;
    opens railwaytransportation.railwaytransportation.entity to javafx.base;
    exports railwaytransportation.railwaytransportation;
    exports railwaytransportation.railwaytransportation.UIController;
    opens railwaytransportation.railwaytransportation.UIController to javafx.fxml;
}