package controllers;

import javax.swing.JOptionPane;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javafx.animation.PauseTransition;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import BCrypt.*;

@SuppressWarnings("unused")
public class SignUpController {
	
	@FXML
	private Button backButton;
	@FXML
	private Scene logInScene;
	@FXML
	private TextField proposedUsername;
	@FXML
	private PasswordField passwordField;
	@FXML
	private Label verifyLabel;
	@FXML
	private Button verifyButton;
	
	Connection conn;
	PreparedStatement pst;
	public void initialize() {
		
	}

	public void verifyAccount() {
		verifyButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {				
				
				//using regular expressions to validate user input
				String passwordRegex = "(?=.*\\d)(?=.*[a-z]){5,50}(?=.*[A-Z])((?=.*\\W)|(?=.*_))^[^ ]+$";
				String usernameRegex = "^[a-zA-Z0-9!@#$&()\\-`.+,/\"]{5,50}";
				
				//satisfying conditions...
				if (!(proposedUsername.getText().isBlank() && (passwordField.getText().isBlank()))) {
					if (proposedUsername.getText().matches(usernameRegex)) {
							if (passwordField.getText().matches(passwordRegex)) {
								try {									
									//get hashed password
									final String plainPassword = passwordField.getText();
									final String finalPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
									
									//insert data 
									String signUpQuery = "INSERT INTO `logincredentials`(`Username`, `Password`) VALUES (?,?)";
									conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dbGeneral", "root", "mysqlroot_9*9");
									pst = conn.prepareStatement(signUpQuery);
									pst.setString(1, proposedUsername.getText());
									pst.setString(2, finalPassword);									
									pst.executeUpdate();
									
									//show account registered dialog
									JOptionPane.showMessageDialog(null, "Your account has been registered!");
									
									//go to login page
									AnchorPane root = (AnchorPane)FXMLLoader.load(getClass().getResource("/application/LogIn.fxml"));
									((Node)e.getSource()).getScene().getWindow().hide();
									Scene logInScene = new Scene(root);
									Stage logInStage = new Stage();
									logInStage.setScene(logInScene);
									logInStage.setTitle("Barangay Information Management System");
									logInStage.setResizable(false);
									logInStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
									logInStage.show();
								} catch (Exception el) {
									el.printStackTrace();
								}
							} else {
								PauseTransition visiblePause = new PauseTransition(
								        Duration.seconds(3)
								);
								visiblePause.setOnFinished(
								        event -> verifyLabel.setVisible(false)
								);
								visiblePause.play();
								verifyLabel.setText("Invalid password format.");
							}										
					} else {
						PauseTransition visiblePause = new PauseTransition(
						        Duration.seconds(3)
						);
						visiblePause.setOnFinished(
						        event -> verifyLabel.setVisible(false)
						);
						visiblePause.play();
						verifyLabel.setText("Invalid username format.");
					}
				} else {
					PauseTransition visiblePause = new PauseTransition(
					        Duration.seconds(3)
					);
					visiblePause.setOnFinished(
					        event -> verifyLabel.setVisible(false)
					);
					visiblePause.play();
					verifyLabel.setText("Invalid credentials. Both fields are empty.");
				}
			}			
		});		
		
	}
	
	@FXML
	public void goBack() {
		backButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					Parent root = (Parent)FXMLLoader.load(getClass().getResource("/application/LogIn.fxml"));
					((Node)e.getSource()).getScene().getWindow().hide();
					Scene logInScene = new Scene(root);
					Stage logInStage = new Stage();
					logInStage.setScene(logInScene);
					logInStage.setTitle("Barangay Information Management System");
					logInStage.setResizable(false);
					logInStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
					logInStage.show();
				} catch (Exception el) {
					el.printStackTrace();
				}				
			}
		});
	}
}
