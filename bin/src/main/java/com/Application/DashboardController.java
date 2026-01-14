package com.Application;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.TimeZone;
import java.util.stream.Stream;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

public class DashboardController implements Initializable {

	@FXML
	private Label  usernameHere, topDate, timezoneLabel, lblClock, lblRole;
	@FXML
	private Button btnHome, btnAddRecord, btnDetails, btnRecords, btnExit, btnMedical, btnAdminTools;
	@FXML
	private BorderPane mainPane;

    public DashboardController() throws SQLException {
    }

    public void initialize(URL location, ResourceBundle resources) {

        try {
			com.Application.URLGetRoot t = new URLGetRoot();
            Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/MainPane.fxml"));
			mainPane.setCenter(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        lblRole.setText(RoleToken.getInstance().getRole());

		//set username
		usernameHere.setText(UsernameToken.getInstance().getUsername());

		//button css mouse hover style
		Stream.of(btnExit, btnRecords, btnHome, btnMedical, btnDetails, btnAddRecord).forEach(button -> {
			button.getStyleClass().add("sideMenuButton");
		});

		//live timer
		AnimationTimer timer = new AnimationTimer() {
			@Override
			public void handle(long now) {
				lblClock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
			}
		};
		timer.start();

		//current date
		LocalDate dateNow = LocalDate.now();
		DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("E, MMMM dd, yyyy");
		String date = dateNow.format(dateFormat);
		topDate.setText(date);

		//timezone
		TimeZone timezoneDefault = TimeZone.getDefault();
		String timezoneString = timezoneDefault.getDisplayName();
		timezoneLabel.setText(timezoneString);

	}

	public void addRecord() {
		btnAddRecord.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					com.Application.URLGetRoot t = new URLGetRoot();
					Parent addRecord = FXMLLoader.load(t.transfer("src/main/resources/com/ui/AddRecord.fxml"));
					mainPane.setCenter(addRecord);
				} catch (Exception el) {
					el.printStackTrace();
				}
            }
		});
	}

	@FXML
	public void details() {
		btnDetails.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					com.Application.URLGetRoot t = new URLGetRoot();
					Parent details = FXMLLoader.load(t.transfer("src/main/resources/com/ui/Details.fxml"));
					mainPane.setCenter(details);
				} catch (Exception el) {
					el.printStackTrace();
				}
            }
		});
	}

	public void home() {
		btnHome.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					com.Application.URLGetRoot t = new URLGetRoot();
					Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/MainPane.fxml"));
					mainPane.setCenter(root);
				} catch (IOException el) {
					throw new RuntimeException(el);
				}
            }
		});
	}

	public void medical() {
		btnMedical.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent event) {
				try {
					com.Application.URLGetRoot t = new URLGetRoot();
					Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/Medical.fxml"));
					mainPane.setCenter(root);
				} catch (Exception e) {
					e.printStackTrace();
				}
            }
		});
	}

	public void records() {
		btnRecords.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent event) {
				try {
					com.Application.URLGetRoot t = new URLGetRoot();
					Parent records = (Parent) FXMLLoader.load(t.transfer("src/main/resources/com/ui/Records.fxml"));
					mainPane.setCenter(records);
				} catch (Exception e) {
					e.printStackTrace();
				}
            }
		});
	}

	public void adminTools() {
			btnAdminTools.setOnMouseClicked(new EventHandler<MouseEvent>() {
				@Override
				public void handle(MouseEvent event) {
					try {
						com.Application.URLGetRoot t = new URLGetRoot();
						Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/AdminTools.fxml"));
						mainPane.setCenter(root);
					} catch (Exception e) {
						throw new RuntimeException(e);
					}
				}
			});
	}


	public void exit() {
		btnExit.setOnMouseClicked(new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit?");
				alert.setTitle("Confirmation");
				Optional<ButtonType> result = alert.showAndWait();

				if (result.isPresent() && result.get() == ButtonType.OK) {
					System.exit(0);
				} else {
					e.consume();
				}
			}
		});
	}
}
