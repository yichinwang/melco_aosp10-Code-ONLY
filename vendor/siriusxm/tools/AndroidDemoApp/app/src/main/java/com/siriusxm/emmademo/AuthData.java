package com.siriusxm.emmademo;

public class AuthData {

    private final String mUsername, mPassword;

    public AuthData(String username, String password) {
        mUsername = username;
        mPassword = password;
    }

    public String getUsername() {
        return mUsername;
    }

    public String getPassword() {
        return mPassword;
    }
}
