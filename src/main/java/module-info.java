module museo.entretenido {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports museo.entretenido;

    opens museo.entretenido.controller to javafx.fxml;
}
