module md.ceiti.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    opens md.ceiti.biblioteca to javafx.fxml;
    exports md.ceiti.biblioteca;
}