package com.Application;

import javafx.scene.control.Alert;

public class AccountVerificationRegEx {

    public boolean verifyAccount(String username, String password) {
        String usernameregex = "(?=.*\\d)(?=.*[a-z]){5,50}(?=.*[A-Z])((?=.*\\W)|(?=.*_))^[^ ]+$";
        String passwordregex = "^[^ ]{5,50}";

        if (username.matches(usernameregex)) {
            if (password.matches(passwordregex)) {
                return true;
            } else {
                alertError("Your password does not match the format required.", "Input Error");
            }
        } else {
            alertError("Your username does not match the format required.", "Input Error");
        }
        return false;
    }

    boolean alertError(String message, String error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(error);
        alert.show();
        return false;
    }
}
