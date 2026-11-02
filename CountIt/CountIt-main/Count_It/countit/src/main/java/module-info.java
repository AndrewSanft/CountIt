module com.example.countit {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.countit to javafx.fxml;
    exports com.example.countit;
}
