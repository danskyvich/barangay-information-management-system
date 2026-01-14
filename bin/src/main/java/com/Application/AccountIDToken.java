package com.Application;

//singleton class
//if any of the program wants to access the current user's account ID, they may get the instance of this singleton class
//using the getInstance() method
public class AccountIDToken {

    //reference to the object of this class which is AccountID
    private static AccountIDToken userInstanceAccountID;
    private int AcctID;

    //prevents instantiating more than one constructor
    private AccountIDToken() {
    }
    //allows access to this instance
    public static synchronized AccountIDToken getInstance() {

        //if instance is not instantiated, instantiate new instance
        if (userInstanceAccountID == null) {
            userInstanceAccountID = new AccountIDToken();
        }
        return userInstanceAccountID;
    }

    //get the value from here
    public int getAcctID() {
        return AcctID;
    }

    //set the value to here
    public void setAcctID(int acctID) {
        this.AcctID = acctID;
    }
}
