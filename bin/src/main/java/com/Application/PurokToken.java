package com.Application;

//singleton class
//if any of the program wants to access the current user's account ID, they may get the instance of this singleton class
//using the getInstance() method
public class PurokToken {

    //reference to the object of this class which is AccountID
    private static PurokToken purok;
    private String id;

    //prevents instantiating more than one constructor
    private PurokToken() {
    }
    //allows access to this instance
    public static synchronized PurokToken getInstance() {

        //if instance is not instantiated, instantiate new instance
        if (purok == null) {
            purok = new PurokToken();
        }
        return purok;
    }

    //get the value from here
    public String getPurok() {
        return id;
    }

    //set the value to here
    public void setPurok(String id) {
        this.id = id;
    }
}
