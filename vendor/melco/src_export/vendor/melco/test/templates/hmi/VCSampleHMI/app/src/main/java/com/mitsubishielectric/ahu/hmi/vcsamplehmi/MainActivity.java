/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi.HmiFragment;
import com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi.HmiPresenter;


public class MainActivity extends Activity {

    private static final String TAG = "VCSampleHMI:MainActivity";

    // FunctionID values is needed to apply permission from MELCO.
    private static final int SAMPLE_FUNCTION_ID = 1051;
    // Log object.
    private ActivityLog mActivityLog = null;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");

        super.onCreate(savedInstanceState);

        // Required if using Logdog.
        String className = MainActivity.class.getCanonicalName();
        LogdogCyclic.getInstance(SAMPLE_FUNCTION_ID).initialize();
        mActivityLog = new ActivityLog(SAMPLE_FUNCTION_ID, className);
        mActivityLog.logOnCreate();

        int sActivityLayoutFile = R.layout.activity_main;
        int sFragmentFrameId = R.id.main_frame;

        setContentView(sActivityLayoutFile);

        //For vehicle read HMI fragment
        HmiFragment hmiFragment =
                (HmiFragment) getFragmentManager().findFragmentById(sFragmentFrameId);
        if (hmiFragment == null) {
            // Create the fragment
            hmiFragment = new HmiFragment();

            addFragmentToActivity(
                    getFragmentManager(), hmiFragment, sFragmentFrameId);
        }
        //Creating presenter instance and set fragment instance to presenter
        new HmiPresenter(hmiFragment);
    }

    private void addFragmentToActivity(FragmentManager fragmentManager,
                                       Fragment fragment, int frameId) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.add(frameId, fragment);
        transaction.commit();
    }

    /**
     * Lifecycle onResume.
     */
    @Override
    protected void onResume() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onResume()");
        mActivityLog.logOnResume();
        super.onResume();
    }

    /**
     * Lifecycle onPause.
     */
    @Override
    public void onPause() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onPause()");
        mActivityLog.logOnPause();
        super.onPause();
    }
}
