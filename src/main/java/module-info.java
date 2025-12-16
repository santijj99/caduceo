module com.mycompany.caduceo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.mycompany.caduceo to javafx.fxml;
    opens com.mycompany.caduceo.controller to javafx.fxml;
    exports com.mycompany.caduceo;
    exports com.mycompany.caduceo.controller;
}
