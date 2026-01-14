package com.Application;

//singleton class
//if any of the program wants to access the current user's account ID, they may get the instance of this singleton class
//using the getInstance() method
public class ResidentIDToken {

    //reference to the object of this class which is AccountID
    private static ResidentIDToken residentIDInput;
    private int resID;

    //prevents instantiating more than one constructor
    private ResidentIDToken() {
    }
    //allows access to this instance
    public static synchronized ResidentIDToken getInstance() {

        //if instance is not instantiated, instantiate new instance
        if (residentIDInput == null) {
            residentIDInput= new ResidentIDToken();
        }
        return residentIDInput;
    }

    //get the value from here
    public int getResidentID() {
        return resID;
    }

    //set the value to here
    public void setResidentID(int resID) {
        this.resID = resID;
    }
}
