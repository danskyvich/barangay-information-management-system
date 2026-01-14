package com.Application;

import java.awt.*;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.WindowEvent;

public class DetailsController extends BorderPane implements Initializable {

	@FXML
	private Button btnUpdateRoster;
    @FXML
    private TableView<DetailsController> tbleBarangay;
    @FXML
    private TableColumn<DetailsController, String> colNames, colPositions;

    private final StringProperty officials;
    private final StringProperty positions;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        ObservableList<DetailsController> genData = FXCollections.observableArrayList();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement ps = conn.prepareStatement("SELECT Name, Positions FROM barangay_officials");
            try {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    DetailsController detail = new DetailsController();
                    detail.setOfficials(rs.getString("Name"));
                    detail.setPositions(rs.getString("Positions"));
                    genData.addAll(detail);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            tbleBarangay.setItems(genData);
            tbleBarangay.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            colNames.setCellValueFactory(f->f.getValue().getOfficialsProperty());
            colPositions.setCellValueFactory(f->f.getValue().getPositionsProperty());

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public DetailsController() {
        officials = new SimpleStringProperty(this, "officials");
        positions = new SimpleStringProperty(this, "positions");
    }

    public StringProperty getOfficialsProperty() {
        return officials;
    }

    public StringProperty getPositionsProperty() {
        return positions;
    }

    public void setOfficials(String officials) {
        this.officials.set(officials);
    }

    public void setPositions(String positions) {
        this.positions.set(positions);
    }

    com.Application.URLGetRoot t = new URLGetRoot();

    public void updateRoster() {
        btnUpdateRoster.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/Roster.fxml"));
                    Scene scene = new Scene(root);
                    Stage stage = new Stage();
                    stage.setResizable(false);
                    stage.setScene(scene);
                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                        @Override
                        public void handle(WindowEvent event) {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to exit? Any unsaved data will be lost.");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                ((Node)event.getSource()).getScene().getWindow().hide();
                            } else {
                                event.consume();
                            }
                        }
                    });
                    stage.setTitle("Barangay Roster");
                    stage.show();
                } catch (Exception r) {
                    r.printStackTrace();
                }
            }
        });
    }
}
