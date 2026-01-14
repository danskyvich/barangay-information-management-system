module BrgyInfoManagementSys {
	requires javafx.controls;
	requires javafx.fxml;
	requires transitive javafx.graphics;
	requires java.sql;
	requires java.desktop;
	
	opens application to javafx.graphics, javafx.fxml;
	exports controllers to javafx.fxml;
	opens controllers to javafx.fxml;
}
