package com.mitsubishielectric.ahu.hmi.eiksamplehmi;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager.EIKSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class EikSampleHmiApplication extends Application {

    private static final String TAG = "EikSampleHMI:EikSampleHmiApplication";
    private static final String SAMPLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.eiksampleappservice";
    private static final String SAMPLE_SERVICE_NAME = ".EIKSampleAppService";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");

        super.onCreate();

        connectToSampleService();
    }

    /**
     * Connect to the EIKSampleAppService
     */
    private void connectToSampleService() {
        final ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                EIKSampleAppManager.setBinder(iBinder);
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {

            }
        };

        Intent intent = new Intent();
        intent.setClassName(SAMPLE_PACKAGE_NAME,
                SAMPLE_PACKAGE_NAME + SAMPLE_SERVICE_NAME);
        bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }
}

