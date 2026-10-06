module com.example.calculatorcss {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.calculatorcss to javafx.fxml;
    exports com.example.calculatorcss;
}
