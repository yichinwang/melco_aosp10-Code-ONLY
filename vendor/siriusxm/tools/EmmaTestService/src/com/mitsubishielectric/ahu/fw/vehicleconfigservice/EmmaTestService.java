/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.emmatestservice;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.os.IBinder;
import android.util.Log;

import com.siriusxm.ccl360l.EmmaInitialization;

public final class EmmaTestService extends Service {
    private static final String TAG = "EmmaTestService";

    public void onCreate() {
        Log.d(TAG, "EmmaTestService UP!!!");

        EmmaInitialization emmaInitialization = new EmmaInitialization();
        if(emmaInitialization.isInitialized()) {
            Log.e(TAG, "EmmaTestService is initialized before");
            return;
        }

        EmmaInitialization.AppSettings appSettings = new EmmaInitialization.AppSettings();

        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        boolean shouldLoginUsingDeviceId = true;
        String deviceId = "";
        String clientDeviceId = "";
        String effectiveClientDeviceId = clientDeviceId.isEmpty() ? deviceId : clientDeviceId;
        String apiServer = "";
        boolean onDemandContinuousPlay = false;
        int transmissionMode = 2;
        String sxeDlServer = "127.0.0.1:8089";
        Log.d(TAG, "Settings.gUseDeviceIdSetting: " + shouldLoginUsingDeviceId);
        Log.d(TAG, "Settings.gDeviceIdSetting: " + deviceId);
        Log.d(TAG, "Settings.gClientDeviceIdSetting: " + clientDeviceId + " (effectively): " + effectiveClientDeviceId);
        Log.d(TAG, "Settings.gApiServerSetting: " + apiServer);
        Log.d(TAG, "Settings.gOnDemandContinuousPlaySetting: " + onDemandContinuousPlay);
        Log.d(TAG, "Settings.gTransmissionModeSetting: " + transmissionMode);

        appSettings.shouldLoginUsingDeviceId = shouldLoginUsingDeviceId;
        appSettings.deviceId = deviceId;
        appSettings.clientDeviceId = effectiveClientDeviceId;
        appSettings.apiServer = apiServer;
        appSettings.onDemandContinuousPlay = onDemandContinuousPlay;
        appSettings.transmissionMode = transmissionMode;
        appSettings.sxeDlServer = sxeDlServer;

        emmaInitialization.initEmma(appSettings, getApplicationContext(), new Runnable() {
            @Override
            public void run() {
                Log.d(TAG, "EmmaTestService RUN!!!");
            }
        });


        Log.d(TAG, "EmmaTestService DOWN!!!");
        super.onCreate();
    }

    public void onDestroy() {
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        return null;
    }
}