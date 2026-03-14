/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest;

import android.app.Application;
import android.util.Log;

public class PopupTestApplication extends Application {

    private static final String TAG = "PopupTest:PopupTestApplication";

    @Override
    public void onCreate() {
        Log.d(TAG, "onCreate()");

        super.onCreate();
    }
}
