package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;

import android.app.Application;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class DdcSampleHmiApplication extends Application {

    private static final String TAG = "DdcSampleHMI:DdcSampleHmiApplication";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private DdcSampleHmiServiceConnecter mServiceConnecter;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");

        super.onCreate();

        DdControlServiceManager ddControlServiceManager;
        IJudgmentListener iJudgmentListener;

        mServiceConnecter = new DdcSampleHmiServiceConnecter(this);

        // Should implement, if using Extended FW.
        // register BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.registerEsmBroadcastReceiver();

        mServiceConnecter.connectToEsm();
    }

}