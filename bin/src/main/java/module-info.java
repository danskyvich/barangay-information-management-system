module com.infosys.barangayinformationsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.datatransfer;
    requires java.desktop;
    requires javafx.base;
    requires java.sql;
    requires mysql.connector.j;

    opens com.Application to javafx.fxml;
    exports com.Application to java.datatransfer, javafx.graphics;
}