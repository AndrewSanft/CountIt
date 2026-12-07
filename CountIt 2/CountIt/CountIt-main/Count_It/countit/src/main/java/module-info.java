module com.example.countit {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.example.countit to javafx.fxml;
    exports com.example.countit;
}