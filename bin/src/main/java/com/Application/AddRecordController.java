package com.Application;

import java.awt.Toolkit;
import java.io.IOException;
import java.util.Optional;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class AddRecordController {

	@FXML
	private Button btnRegisterResident, btnMedical;

	public void medical() {
		btnMedical.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					com.Application.URLGetRoot t = new com.Application.URLGetRoot();
					t.transfer("src/main/resources/com/ui/InputResidentIDMedical.fxml");
					Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/InputResidentIDMedical.fxml"));
					Scene scene = new Scene(root);
					Stage stage = new Stage();
					stage.setScene(scene);
					stage.setTitle("Input Resident ID");
					stage.setResizable(false);
					stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
					stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
						@Override
						public void handle(WindowEvent event) {
							Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
							Toolkit.getDefaultToolkit().beep();
							Optional<ButtonType> result = alert.showAndWait();

							if (result.isPresent() && result.get() == ButtonType.OK) {
								alert.close();
							} else {
								event.consume();
							}
						}
					});
					stage.show();
				} catch (IOException el) {
					throw new RuntimeException(el);
				}
			}
		});
	}
	
	public void registerResident() {
		btnRegisterResident.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					URLGetRoot t = new URLGetRoot();
					AnchorPane root = (AnchorPane) FXMLLoader.load(t.transfer("src/main/resources/com/ui/Register.fxml"));
					Scene scene = new Scene(root);
					Stage stage = new Stage();
					stage.setScene(scene);
					stage.setTitle("Register Resident");
					stage.setResizable(false);
					stage.getIcons().add(new Image(t.transfer("src/main/resources/images/addresident.png").toExternalForm()));
					stage.show();
					stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
						@Override
						public void handle(WindowEvent event) {
							Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit? Any unsaved data will be lost.");
							Toolkit.getDefaultToolkit().beep();
							Optional<ButtonType> result = alert.showAndWait();

							if (result.isPresent() && result.get() == ButtonType.OK) {
								alert.close();
							} else {
								event.consume();
							}
						}
					});
				} catch (Exception el) {
					el.printStackTrace();
				}
			}
		});
	}
}
