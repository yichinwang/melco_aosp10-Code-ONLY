/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager.VCSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class VCSampleHmiApplication extends Application {

    private static final String TAG = "VCSampleHMI:VCSampleHmiApplication";
    private static final String VC_SAMPLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.vcsampleappservice";
    private static final String VC_SAMPLE_SERVICE_NAME = ".VCSampleAppService";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;


    @Override
    public void onCreate() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");
        super.onCreate();
        connectToVcSampleService();
    }

    /**
     * Connect to VCSample app Service.
     * On connection setBinder
     */
    private void connectToVcSampleService() {
        final ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                VCSampleAppManager.setBinder(iBinder);
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {

            }
        };

        Intent intent = new Intent();
        intent.setClassName(VC_SAMPLE_PACKAGE_NAME,
            VC_SAMPLE_PACKAGE_NAME + VC_SAMPLE_SERVICE_NAME);
        bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }
}
