package com.Application;
	
import java.io.IOException;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.*;

public class Main extends Application {
	
	@Override
	public void start(Stage logInStage) throws IOException {
		try {
			URLGetRoot t = new URLGetRoot();
			Parent logInRoot = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/LogIn.fxml"));
			Scene logInScene = new Scene(logInRoot,655,375);
			logInStage.setScene(logInScene);
			logInStage.setResizable(false);
			logInStage.setTitle("Barangay Information Management System");
			logInStage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
			logInStage.show();				
		} catch(NullPointerException e) {
			throw new RuntimeException(e);
		}
	}
	//launch application
	public static void main(String[] args) {
		launch(args);
	}	
}
