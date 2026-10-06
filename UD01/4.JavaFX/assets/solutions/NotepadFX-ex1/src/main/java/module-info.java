module com.example.notepadfx {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.notepadfx to javafx.fxml;
    exports com.example.notepadfx;
}
