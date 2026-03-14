/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.CpuComSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class CpuComSampleHmiApplication extends Application {

    private static final String TAG = "CpuComSampleHMI:CpuComSampleHmiApplication";
    private static final String SAMPLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.cpucomsampleappservice";
    private static final String SAMPLE_SERVICE_NAME = ".CpuComSampleAppService";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    public void onCreate() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");
        super.onCreate();

        connectToSampleService();
    }

    private void connectToSampleService() {
        final ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                CpuComSampleAppManager.setBinder(iBinder);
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
