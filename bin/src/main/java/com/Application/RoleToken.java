package com.Application;

//singleton class
//if any of the program wants to access the current user's account ID, they may get the instance of this singleton class
//using the getInstance() method
public class RoleToken {

    //reference to the object of this class which is AccountID
    private static RoleToken role;
    private String roles;

    //prevents instantiating more than one constructor
    private RoleToken() {
    }
    //allows access to this instance
    public static synchronized RoleToken getInstance() {

        //if instance is not instantiated, instantiate new instance
        if (role == null) {
            role = new RoleToken();
        }
        return role;
    }

    //get the value from here
    public String getRole() {
        return roles;
    }

    //set the value to here
    public void setRole(String roles) {
        this.roles = roles;
    }
}
