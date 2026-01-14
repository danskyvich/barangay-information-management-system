package application;
	
import java.io.IOException;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.*;

public class Main extends Application {
	
	// just initialize and present the main window or stage
	@Override
	public void start(Stage logInStage) throws IOException {
		try {
			AnchorPane logInRoot = (AnchorPane)FXMLLoader.load(getClass().getResource("/application/LogIn.fxml"));
			Scene logInScene = new Scene(logInRoot,655,375);
			logInScene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			logInStage.setScene(logInScene);
			logInStage.setResizable(false);
			logInStage.setTitle("Barangay Information Management System");
			logInStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
			logInStage.show();
		} catch(NullPointerException e) {
			e.printStackTrace();
		}
	}
	//launch application
	public static void main(String[] args) {
		launch(args);
	}	
}
