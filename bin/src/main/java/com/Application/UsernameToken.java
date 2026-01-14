package com.Application;

public class UsernameToken {

    private static UsernameToken usernameToken;

    private String username;

    private UsernameToken() {

    }

    public static synchronized UsernameToken getInstance() {

        //if instance is not instantiated, instantiate new instance
        if (usernameToken == null) {
            usernameToken = new UsernameToken();
        }
        return usernameToken;
    }

    public String getUsername() {
        return username;
    }

    //set the value to here
    public void setUsername(String inputUsername) {
        this.username = inputUsername;
    }
}
