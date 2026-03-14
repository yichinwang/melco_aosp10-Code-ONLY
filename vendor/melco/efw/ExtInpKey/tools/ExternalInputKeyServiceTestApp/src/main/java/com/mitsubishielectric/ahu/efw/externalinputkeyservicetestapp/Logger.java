package com.mitsubishielectric.ahu.efw.externalinputkeyservicetestapp;

import android.util.Log;
import android.widget.TextView;

public class Logger {
    private String LOG_TAG = "EIKServiceTestApp";
    private TextView mLogTextView;

    public Logger(TextView view) {
        mLogTextView = view;
    }

    public void log(String logText) {
        Log.d(LOG_TAG, logText);
        mLogTextView.append(logText + System.lineSeparator());
    }
}
