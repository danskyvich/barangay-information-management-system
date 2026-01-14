package controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import BCrypt.BCrypt;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LogInController {

	@FXML
	private Button clearButton;
	@FXML
	private Button logInButton;
	@FXML
	private Label correctOrWrong;
	@FXML
	private Button signUpButton;
	@SuppressWarnings("exports")
	@FXML
	private TextField usernameBox;
	@SuppressWarnings("exports")
	@FXML
	private PasswordField passwordBox;
	@FXML
	private CheckBox showCbPassword;
	@FXML
	private TextField pwdPlaceholder;
		
	//database values
	Connection connectDb;
	PreparedStatement pst;
	
	public void Initialize() {	
		
	}
	public void clearFields() {
		clearButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				usernameBox.clear();
				passwordBox.clear();
				pwdPlaceholder.clear();
			}
		});
	}		
	
	public void showPassword(ActionEvent event) {		
		if (showCbPassword.isSelected()) {
			usernameBox.setDisable(true);
			passwordBox.setDisable(true);
			logInButton.setDisable(true);
			clearButton.setDisable(true);
			signUpButton.setDisable(true);
			pwdPlaceholder.setText(passwordBox.getText());
			pwdPlaceholder.setVisible(true);
			passwordBox.setVisible(false);
			return;
		}
		usernameBox.setDisable(false);
		passwordBox.setDisable(false);
		logInButton.setDisable(false);
		clearButton.setDisable(false);
		signUpButton.setDisable(false);
		passwordBox.setText(pwdPlaceholder.getText());
		passwordBox.setVisible(true);
		pwdPlaceholder.setVisible(false);
	}
	
	public void logIn() throws IOException{
		logInButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				
				//if username and password fields are empty
				if (!(usernameBox.getText().isEmpty() || passwordBox.getText().isEmpty())) {
					
					//assign password and username
					final String usernameInput = usernameBox.getText();
					final String passwordInput = passwordBox.getText();
					
					try {												
						//connect to database and loop through content
						Class.forName("com.mysql.cj.jdbc.Driver");
						connectDb = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
						pst = connectDb.prepareStatement("SELECT Username, Password FROM `logincredentials` WHERE Username=?");
						pst.setString(1, usernameInput);
						ResultSet rs = pst.executeQuery();	
															
						//password verification
						if (rs.next()) {
							//get values
							String storedUsername = rs.getString(1);
							String storedPassword = rs.getString(2);
							
							//if username is false							
							if (usernameInput.equals(storedUsername) && (BCrypt.checkpw(passwordInput, storedPassword))) {								
								try {
									
									//send username to dashboard	
									FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Dashboard.fxml"));
									DashboardController control = new DashboardController();
									Parent root = loader.load();
									control = loader.getController();
									control.receiveUsername(usernameInput);
									
									//open dashboard window
									((Node)e.getSource()).getScene().getWindow().hide();
									Scene dashboardScene = new Scene(root);
									Stage dashboardStage = new Stage();
									dashboardStage.setScene(dashboardScene);
									dashboardStage.setTitle("Create Account");
									dashboardStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
									dashboardStage.setResizable(false);
									dashboardStage.show();										
								} catch (IOException e1) {
									// TODO Auto-generated catch block
									e1.printStackTrace();
								}	
							} else {							
								PauseTransition visiblePause = new PauseTransition(
								        Duration.seconds(3)
								);
								visiblePause.setOnFinished(
								        event -> correctOrWrong.setVisible(false)
								);
								visiblePause.play();
								correctOrWrong.setText("Invalid credentials.");
							}																															
						}							
					}catch (SQLException el) {
						el.printStackTrace();
					} catch (ClassNotFoundException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					} finally {
						try {
							connectDb.close();
							pst.close();
						} catch (SQLException e1) {
							e1.printStackTrace();
						}
					}
				} else {
					PauseTransition visiblePause = new PauseTransition(
					        Duration.seconds(3)
					);
					visiblePause.setOnFinished(
					        event -> correctOrWrong.setVisible(false)
					);
					visiblePause.play();
					correctOrWrong.setText("Please input your username and password.");
				}
			}
		});
	}
	
	public void signUp() {
		signUpButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				AnchorPane signUpRoot;
				try {
					signUpRoot = (AnchorPane)FXMLLoader.load(getClass().getResource("/application/SignUp.fxml"));
					((Node)e.getSource()).getScene().getWindow().hide();
					Scene signUpScene = new Scene(signUpRoot);
					Stage SignUpStage = new Stage();
					SignUpStage.setScene(signUpScene);
					SignUpStage.setTitle("Create Account");
					SignUpStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
					SignUpStage.setResizable(false);
					SignUpStage.show();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
		});
	}
}
