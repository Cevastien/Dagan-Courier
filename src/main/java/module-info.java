module com.example.courierservice {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires com.dlsc.formsfx;
    requires java.sql;

    opens com.example.courierservice to javafx.fxml;

    exports com.example.courierservice;
}