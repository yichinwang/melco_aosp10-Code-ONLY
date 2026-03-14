package com.siriusxm.emmademo;

public interface TaskCallback {
    // For _now_, displaySuccess and displayGeneralInfo do the same thing -- see MainActivity
    // for info about what they might mean in the future.
    void displayError(String tag, String text);
    void displaySuccess(String text);
    void displayGeneralInfo(String text);
    void appendInfo(String text);
    void appendError(String tag, String text);
}
