package com.Application;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.*;

public class Roster implements Initializable {

    @FXML
    private Button btnBack, btnModifyPositionList, btnModifyOfficials;
    @FXML
    private TableColumn<Roster, String> colPositions, colOfficialName, colOfficialPosition;
    @FXML
    private TableView<Roster> tblePositionList, tbleBarangayOfficials;
    @FXML
    private Label lblNumberPositions, lblOfficialsCount;

    private final StringProperty positions;
    private final StringProperty politicianName;
    private final StringProperty politicianPosition;

    Connection conn;

    URLGetRoot t = new URLGetRoot();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //observable lists for each column in tableviews to store values.
        ObservableList<Roster> data = FXCollections.observableArrayList();
        ObservableList<Roster> generalData = FXCollections.observableArrayList();

        //count number of barangay positions
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement ps = conn.prepareStatement("select count(*) as positionCount from lookup_barangay_positions");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int count = rs.getInt("positionCount");
                lblNumberPositions.setText(String.valueOf(count));
            }
        } catch (SQLException er) {
            er.printStackTrace();
        }

        //count number of barangay officials
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement ps = conn.prepareStatement("select count(Name) as officialsCount from barangay_officials");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int count = rs.getInt("officialsCount");
                lblOfficialsCount.setText(String.valueOf(count));
            }
        } catch (SQLException er) {
            throw new RuntimeException(er);
        }

        //lookup position list on tableview
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement llp = conn.prepareStatement("select * from lookup_barangay_positions");
            try {
                ResultSet rs = llp.executeQuery();
                while (rs.next()) {
                    Roster position = new Roster();
                    position.setPositions(rs.getString("Positions"));
                    data.addAll(position);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            tblePositionList.setItems(data);
            tblePositionList.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            colPositions.setCellValueFactory(f -> f.getValue().positionsProperty());
        } catch (SQLException el) {
            el.printStackTrace();
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9")) {
            PreparedStatement op = conn.prepareStatement("select Name, Positions from barangay_officials");
            try {
                ResultSet h = op.executeQuery();
                while (h.next()) {
                    Roster general = new Roster();
                    general.setPoliticianName(h.getString("Name"));
                    general.setPoliticianPosition(h.getString("Positions"));
                    generalData.addAll(general);
                }
            } catch (SQLException u) {
                throw new RuntimeException(u);
            }
            tbleBarangayOfficials.setItems(generalData);
            colOfficialPosition.setCellValueFactory(f->f.getValue().politicianPositionProperty());
            colOfficialName.setCellValueFactory(f->f.getValue().politicianNameProperty());
            tbleBarangayOfficials.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Roster() {
        positions = new SimpleStringProperty(this, "positions");
        politicianName = new SimpleStringProperty(this, "politicanName");
        politicianPosition = new SimpleStringProperty(this, "politicianPosition");
    }

    //stringproperties
    public StringProperty positionsProperty() {
        return positions;
    }

    public StringProperty politicianNameProperty() {
        return politicianName;
    }

    public StringProperty politicianPositionProperty() {
        return politicianPosition;
    }

    //setter methods for tableviews
    public void setPositions(String newPosition) {
        positions.set(newPosition);
    }

    public void setPoliticianName(String newPoliticianName) {
        politicianName.set(newPoliticianName);
    }

    public void setPoliticianPosition(String newPoliticianPosition) {
        politicianPosition.set(newPoliticianPosition);
    }


    public void modifyOfficials() {
        btnModifyOfficials.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/RosterCandidates.fxml"));
                    ((Node)event.getSource()).getScene().getWindow().hide();
                    Stage stage = new Stage();
                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.setTitle("Insert Official");
                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                    stage.setResizable(false);
                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {

                        @Override
                        public void handle(WindowEvent event) {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit?");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                try {
                                    Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/RosterCandidates.fxml"));
                                    Stage stage = new Stage();
                                    Scene scene = new Scene(root);
                                    stage.setScene(scene);
                                    stage.setTitle("Barangay Roster");
                                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                                    stage.setResizable(false);
                                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                        @Override
                                        public void handle(WindowEvent event) {
                                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit?");
                                            Toolkit.getDefaultToolkit().beep();
                                            Optional<ButtonType> result = alert.showAndWait();

                                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                                ((Button)event.getSource()).getScene().getWindow().hide();
                                            } else {
                                                event.consume();
                                            }
                                        }
                                    });
                                    stage.show();
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            } else {
                                event.consume();
                            }
                        }
                    });
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void modifyList() {
        btnModifyPositionList.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/RosterModifyPositions.fxml"));
                    ((Node) event.getSource()).getScene().getWindow().hide();
                    Scene scene = new Scene(root);
                    Stage stage = new Stage();
                    stage.setScene(scene);
                    stage.setResizable(false);
                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                        @Override
                        public void handle(WindowEvent event) {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to leave? Any input will be lost.");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                try {
                                    Parent root = (Parent)FXMLLoader.load(t.transfer("src/main/resources/com/ui/Records.fxml"));
                                    Scene scene = new Scene(root);
                                    Stage stage = new Stage();
                                    stage.setResizable(false);
                                    stage.setScene(scene);
                                    stage.getIcons().add(new Image(t.transfer("src/main/resources/images/malainenbago.png").toExternalForm()));
                                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                                        @Override
                                        public void handle(WindowEvent event) {
                                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to exit? Anu unsaved data will be lost.");
                                            Toolkit.getDefaultToolkit().beep();
                                            Optional<ButtonType> result = alert.showAndWait();

                                            if (result.isPresent() &&result.get() == ButtonType.OK) {
                                                ((Button)event.getSource()).getScene().getWindow().hide();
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
                            } else {
                                event.consume();
                            }
                        }
                    });
                    stage.setTitle("Modify List");
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to exit? Any unsaved data will be lost.");
                Toolkit.getDefaultToolkit().beep();
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    ((Button) event.getSource()).getScene().getWindow().hide();
                } else {
                    event.consume();
                }
            }
        });
    }
}
