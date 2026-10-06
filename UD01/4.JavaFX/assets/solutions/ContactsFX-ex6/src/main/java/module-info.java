module com.example.contactsfx {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.contactsfx to javafx.fxml;
    exports com.example.contactsfx;
}
