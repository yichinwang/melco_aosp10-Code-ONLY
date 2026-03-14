/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.popupsamplehmi;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.lib.popupsampleappmanager.PopupSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class PopupSampleHmiApplication extends Application {

    private static final String TAG = "PopupSampleHMI:PopupSampleHmiApplication";
    private static final String SAMPLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.popupsampleappservice";
    private static final String SAMPLE_SERVICE_NAME = ".PopupSampleAppService";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    public void onCreate() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");

        super.onCreate();

        connectToPopupSampleService();
    }

    private void connectToPopupSampleService() {
        final ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                PopupSampleAppManager.setBinder(iBinder);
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
