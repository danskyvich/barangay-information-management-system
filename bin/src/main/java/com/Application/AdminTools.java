package com.Application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import com.Application.BCrypt.BCrypt;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminTools implements Initializable {
    @FXML
    private Button btnUserAccountUpdate, btnAddPurok, btnDeletePurok, btnUpdate;
    @FXML
    private TableView<UserInfo> tbleUsers;
    @FXML
    private TableColumn<UserInfo, String> colUsername, colRole, colRegDate;
    @FXML
    private TableColumn<PurokInfo, String> colPurok;
    @FXML
    private TableView<PurokInfo> tblePurok;
    @FXML
    private TextField tfSearch, tfSearchPurok, tfUsername, tfPassword;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    public AdminTools() throws SQLException {
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            ObservableList<UserInfo> list = FXCollections.observableArrayList();
            pst = conn.prepareStatement("SELECT * FROM user_account_credentials");
            rs = pst.executeQuery();

            while (rs.next()) {
                String username = rs.getString("Username");
                String role = rs.getString("Role");
                String regDate = rs.getString("RegistrationDate");

                list.add(new UserInfo(username, role, regDate));
            }

            colUsername.setCellValueFactory(new PropertyValueFactory<>("Username"));
            colRole.setCellValueFactory(new PropertyValueFactory<>("Role"));
            colRegDate.setCellValueFactory(new PropertyValueFactory<>("RegDate"));
            tbleUsers.setItems(list);

            FilteredList<UserInfo> listt = new FilteredList<>(list, b -> true);
            tfSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                listt.setPredicate(userInfo -> {
                    if (newValue == null || newValue.isEmpty() || newValue.isBlank()) {
                        return true;
                    }
                    String keywords = newValue.toLowerCase();

                    if (userInfo.getUsername().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (userInfo.getRole().toLowerCase().contains(keywords)) {
                        return true;
                    } else if (userInfo.getRegDate().toLowerCase().contains(keywords)) {
                        return true;
                    } else {
                        return false;
                    }
                });
            });

            SortedList<UserInfo> sortedList = new SortedList<>(listt);
            sortedList.comparatorProperty().bind(tbleUsers.comparatorProperty());
            tbleUsers.setItems(sortedList);
            tbleUsers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            ObservableList<PurokInfo> purokks = FXCollections.observableArrayList();
            pst = conn.prepareStatement("SELECT * FROM lookup_barangay_purok");
            rs = pst.executeQuery();

            while (rs.next()) {
                String purok = rs.getString("Purok");

                purokks.add(new PurokInfo(purok));
            }

            colPurok.setCellValueFactory(new PropertyValueFactory<>("Purok"));
            tblePurok.setItems(purokks);

            FilteredList<PurokInfo> filteredPurokks = new FilteredList<>(purokks, b -> true);
            tfSearchPurok.textProperty().addListener((observable, oldValue, newValue) -> {
                filteredPurokks.setPredicate(purokInfo -> {
                    if (newValue == null || newValue.isEmpty() || newValue.isBlank()) {
                        return true;
                    }
                    String keywords = newValue.toLowerCase();

                    if (purokInfo.getPurok().toLowerCase().contains(keywords)) {
                        return true;
                    } else {
                        return false;
                    }
                });
            });

            SortedList<PurokInfo> sortedPurok = new SortedList<>(filteredPurokks);
            sortedPurok.comparatorProperty().bind(tblePurok.comparatorProperty());
            tblePurok.setItems(sortedPurok);
            tblePurok.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void add() {
        btnAddPurok.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                try {
                    Parent root = (Parent)FXMLLoader.load(getClass().getResource("/application/AddPurok.fxml"));
                    Stage stage = new Stage();
                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.setTitle("Add location");
                    stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
                    stage.setResizable(false);
                    stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                        @Override
                        public void handle(WindowEvent event) {
                            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                            Toolkit.getDefaultToolkit().beep();
                            Optional<ButtonType> result = alert.showAndWait();

                            if (result.isPresent() && result.get() == ButtonType.OK) {
                                ((Stage)event.getSource()).getScene().getWindow().hide();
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

    public void delete() {
        btnDeletePurok.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Deleting a location would also delete records that includes the deleted location. Continue?");
                Toolkit.getDefaultToolkit().beep();
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent() && result.get() == ButtonType.OK) {
                    try {
                        Parent root = (Parent)FXMLLoader.load(getClass().getResource("/application/DeletePurok.fxml"));
                        Stage stage = new Stage();
                        Scene scene = new Scene(root);
                        stage.setScene(scene);
                        stage.setTitle("Delete location");
                        stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
                        stage.setResizable(false);
                        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {

                            @Override
                            public void handle(WindowEvent event) {
                                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                                Toolkit.getDefaultToolkit().beep();
                                Optional<ButtonType> result = alert.showAndWait();

                                if (result.isPresent() && result.get() == ButtonType.OK) {
                                    ((Node)event.getSource()).getScene().getWindow().hide();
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
                    event.consume();
                }
            }
        });
    }

    public void update() {
        btnUpdate.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (tfUsername.getText().isEmpty() && tfPassword.getText().isEmpty()) {
                    alertError("Your username and password fields are empty.", "Input Error");
                } else if (!(tfUsername.getText().isEmpty() && tfPassword.getText().isEmpty())){
                    if (tfUsername.getText().isEmpty()) {
                        alertError("Your username is empty.", "Input Error");
                    } else {
                        if (tfPassword.getText().isEmpty()) {
                            alertError("Your password is empty.", "Input Error");
                        } else {
                            try {
                                pst = conn.prepareStatement("SELECT * FROM user_account_credentials");
                                rs = pst.executeQuery();

                                if (rs.next()) {
                                    String username = rs.getString("Username");
                                    String hashedPassword = rs.getString("Password");

                                    if (username.equals(tfUsername.getText()) && BCrypt.checkpw(tfPassword.getText(), hashedPassword)) {
                                        try {
                                            try {
                                                Parent root = (Parent)FXMLLoader.load(getClass().getResource("/application/AdminUpdateAccount.fxml"));
                                                Stage stage = new Stage();
                                                Scene scene = new Scene(root);
                                                stage.setScene(scene);
                                                stage.setTitle("Update Account");
                                                stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/malainenbago.png")));
                                                stage.setResizable(false);
                                                stage.setOnCloseRequest(new EventHandler<WindowEvent>() {

                                                    @Override
                                                    public void handle(WindowEvent event) {
                                                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to go back?");
                                                        Toolkit.getDefaultToolkit().beep();
                                                        Optional<ButtonType> result = alert.showAndWait();

                                                        if (result.isPresent() && result.get() == ButtonType.OK) {
                                                            ((Stage)event.getSource()).getScene().getWindow().hide();
                                                        } else {
                                                            event.consume();
                                                        }
                                                    }
                                                });
                                                stage.show();
                                            } catch (IOException el) {
                                                throw new RuntimeException(el);
                                            }
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                    } else {
                                        alertError("Account does not exist", "Database Error");
                                    }
                                }
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                } else if (tfUsername.getText().isEmpty() || tfPassword.getText().isEmpty()) {
                    alertError("Either your username or password fields are empty", "Input Error");
                }
            }
        });
    }

    boolean alertError(String message, String error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(error);
        alert.show();
        return false;
    }
}


