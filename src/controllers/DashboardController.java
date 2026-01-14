package controllers;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.TimeZone;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class DashboardController implements Initializable{
	
	@FXML
	private Label usernameHere;
	@FXML
	private Label clock;
	@FXML
	private Label timezoneLabel;
	@FXML
	private Label topDate;
	@FXML
	private Label welcomeDashboard;
	@FXML
	private Button btnExit;
	@FXML
	private Button btnAddResident;
	@FXML
	private Button btnDetails;
	@FXML
	private BorderPane mainPane;
	@FXML
	private Button btnHome;
	@FXML
	private Pane homePane;
	@FXML
	private Button btnMap;
	@FXML
	private Button btnMedical;
	@FXML
	private ImageView dynamicIcon;
	@FXML
	private Button btnBlotter;
	@FXML
	private Button btnRecords;
	@FXML
	private Button btnDemographics;	
		
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// TODO Auto-generated method stub
		//live timer
				AnimationTimer timer = new AnimationTimer() {
				    @Override
				    public void handle(long now) {
				        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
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
					
				//greetings thru time and dynamic icon changes
				int hour = LocalDateTime.now().getHour();		
				if (hour >= 0 && hour < 12 ) {
					welcomeDashboard.setText("Good Morning!");
					Image sun = new Image(getClass().getResourceAsStream("/images/sun.png"));
					dynamicIcon.setImage(sun);
				} else if (hour >= 12 && hour < 18) {
					welcomeDashboard.setText("Good Afternoon!");
					Image afternoon = new Image(getClass().getResourceAsStream("/images/afternoon.png"));
					dynamicIcon.setImage(afternoon);
				} else if (hour >= 18 && hour <= 23) {
					welcomeDashboard.setText("Good Evening!");
					Image evening = new Image(getClass().getResourceAsStream("/images/moon.png"));
					dynamicIcon.setImage(evening);
				}
	}
	
	public void addResident() {		
		btnAddResident.setOnMouseClicked(new EventHandler <MouseEvent>() {
		@Override
		public void handle(MouseEvent e) {
			try {
				Parent addResidentWindow = (Parent)FXMLLoader.load(getClass().getResource("/application/AddResident.fxml"));
				Scene addResidentScene = new Scene(addResidentWindow);
				Stage addResidentStage = new Stage();
				addResidentStage.setScene(addResidentScene);
				addResidentStage.setResizable(false);
				addResidentStage.setTitle("Resident Information Form");
				addResidentStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
				addResidentStage.show();
				
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
		});
	}
	@FXML
	public void details() {
		btnDetails.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {
				try {
					Parent details = FXMLLoader.load(getClass().getResource("/application/Details.fxml"));
					mainPane.setCenter(details);
				} catch (Exception el) {
					el.printStackTrace();
				}
			}
		}) ;
			
		
	}
	
	public void setHome() {
		FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/application/Details.fxml"));

        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void home() {
		btnHome.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {			
				try {					
					mainPane.setCenter(homePane);
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}				
			}
		});
	}
	
	public void exit() {
		btnExit.setOnMouseClicked(new EventHandler <MouseEvent>() {
			@Override
			public void handle(MouseEvent e) {				
				Alert alert = new Alert(AlertType.INFORMATION);
				alert.setTitle("Exit");
				alert.setHeaderText("Confirmation");
				alert.setContentText("Are you sure you want to exit?");
				alert.showAndWait().ifPresent(rs -> {
				    if (rs == ButtonType.OK) {
				        Platform.exit();
				    } else {
				    	
				    }
				});
			}
		});					
	}
	
	public void receiveUsername(String storedUsername) {
		usernameHere.setText(storedUsername + "!");
	}
}
