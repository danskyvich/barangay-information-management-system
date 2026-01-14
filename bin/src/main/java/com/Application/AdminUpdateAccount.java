package com.Application;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import com.Application.BCrypt.BCrypt;

import java.awt.*;
import java.net.URL;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminUpdateAccount implements Initializable {
    @FXML
    private TextField tfUsername, tfPassword;
    @FXML
    private Button btnBack, btnUpdate;
    @FXML
    private Label lblName;

    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/dbGeneral", "root", "mysqlroot_9*9");
    PreparedStatement pst = null;
    ResultSet rs = null;

    final int logRounds = 10;

    public AdminUpdateAccount() throws SQLException {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblName.setText("Update " + UsernameToken.getInstance().getUsername() + " 's Account");
    }

    public void goBack() {
        btnBack.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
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
    }

    public void updateAccount() {
        btnUpdate.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                AccountVerificationRegEx verify = new AccountVerificationRegEx();

                if (verify.verifyAccount(tfUsername.getText(), tfPassword.getText())) {
                    try {
                        pst = conn.prepareStatement("SELECT AccountID FROM user_account_credentials WHERE Username=?");
                        pst.setString(1, tfUsername.getText());
                        rs = pst.executeQuery();

                        if (rs.next()) {
                            int accountID = rs.getInt("AccountID");
                            pst = conn.prepareStatement("UPDATE user_account_credentials SET Username=?, Password=? WHERE AccountID=?");
                            pst.setString(1, tfUsername.getText());

                            SecureRandom random = new SecureRandom();
                            String salt = BCrypt.gensalt(logRounds, random);
                            String finalPassword = BCrypt.hashpw(tfPassword.getText(), salt);

                            pst.setString(2, finalPassword);
                            pst.setInt(3, accountID);
                            pst.executeUpdate();
                        }

                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Account credentials successfully updated.");
                        Toolkit.getDefaultToolkit().beep();
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            ((Button)event.getSource()).getScene().getWindow().hide();
                        } else {
                            ((Button)event.getSource()).getScene().getWindow().hide();
                        }
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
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
