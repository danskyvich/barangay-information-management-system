package com.Application;

import java.awt.Toolkit;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.Application.BCrypt.BCrypt;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class LogInController {

	@FXML
	private Button clearButton;
	@FXML
	private Button logInButton;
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
	Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
	PreparedStatement pst;
	ResultSet rs;

    public LogInController() throws SQLException {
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
			pwdPlaceholder.setText(passwordBox.getText());
			pwdPlaceholder.setVisible(true);
			passwordBox.setVisible(false);
			return;
		}
		usernameBox.setDisable(false);
		passwordBox.setDisable(false);
		logInButton.setDisable(false);
		clearButton.setDisable(false);
		passwordBox.setText(pwdPlaceholder.getText());
		passwordBox.setVisible(true);
		pwdPlaceholder.setVisible(false);
	}
	
	public void logIn() throws IOException{
		logInButton.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					if (usernameBox.getText().isEmpty() && passwordBox.getText().isEmpty()) {
						alertError("Your username and password inputs are empty.", "Input Error");
					} else {
						if (!(usernameBox.getText().isEmpty())) {
							if (!(passwordBox.getText().isEmpty())) {
								pst = conn.prepareStatement("SELECT * FROM user_account_credentials WHERE Username=?");
								pst.setString(1, usernameBox.getText());
								rs = pst.executeQuery();

								if (rs.next()) {
									String password = rs.getString("Password");
									if (BCrypt.checkpw(passwordBox.getText(), password)) {
										AccountIDToken.getInstance().setAcctID(rs.getInt("AccountID"));
										RoleToken.getInstance().setRole(rs.getString("Role"));
										UsernameToken.getInstance().setUsername(rs.getString("Username"));

										try {
											com.Application.URLGetRoot t = new URLGetRoot();
											Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/Dashboard.fxml"));
											((Node)e.getSource()).getScene().getWindow().hide();
											Stage stage = new Stage();
											Scene scene = new Scene(root);
											stage.setScene(scene);
											stage.setTitle("Dashboard");
											stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
											stage.setResizable(false);
											stage.setOnCloseRequest(new EventHandler<WindowEvent>() {

												@Override
												public void handle(WindowEvent event) {
													Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit?");
													Toolkit.getDefaultToolkit().beep();
													Optional<ButtonType> result = alert.showAndWait();

													if (result.isPresent() && result.get() == ButtonType.OK) {
														System.exit(0);
													} else {
														event.consume();
													}
												}
											});
											stage.show();
										} catch (IOException el) {
											throw new RuntimeException(el);
										}
									} else {
										alertError("Your password is incorrect.", "Input Error");
									}
								} else {
									alertError("Your username is incorrect.", "Input Error");
								}
							} else {
								alertError("Your password input is empty.", "Input Error");
							}
						} else {
							alertError("Your username input is empty.", "Input Error");
						}
					}
				} catch (SQLException ex) {
					throw new RuntimeException(ex);
				}

            }
		});
	}

	boolean alertError(String message, String error) {
		Alert alert	= new Alert(Alert.AlertType.ERROR, message);
		alert.setTitle(error);
		alert.show();
		return false;
	}
}
