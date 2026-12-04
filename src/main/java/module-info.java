module com.armazem {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.armazem to javafx.fxml;
    exports com.armazem;
}
