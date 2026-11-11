module com.mycompany.spendsmart {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.spendsmart to javafx.fxml;
    exports com.mycompany.spendsmart;
}
