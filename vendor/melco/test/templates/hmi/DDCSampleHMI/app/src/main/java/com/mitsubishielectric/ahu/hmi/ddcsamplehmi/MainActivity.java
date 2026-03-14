/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ActivityLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi.FirstHmiFragment;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi.FirstHmiPresenter;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi.SecondHmiFragment;
import com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi.SecondHmiPresenter;


public class MainActivity extends Activity {

    private static final String TAG = "DdcSampleHMI:MainActivity";
    // FunctionID values is needed to apply permission from MELCO.
    private static final int SAMPLE_FUNCTION_ID = 1051;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    // Log object.
    private ActivityLog mActivityLog = null;

    /**
     * Lifecycle onCreate.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Required if using Logdog.
        String className = MainActivity.class.getCanonicalName();
        LogdogCyclic.getInstance(SAMPLE_FUNCTION_ID).initialize();
        mActivityLog = new ActivityLog(SAMPLE_FUNCTION_ID, className);
        mActivityLog.logOnCreate();

        int sActivityLayoutFile = R.layout.activity_main;
        int sFragmentFrameId = R.id.main_frame;

        setContentView(sActivityLayoutFile);

        //For FirstHMI
        FirstHmiFragment firstHmiFragment =
                (FirstHmiFragment) getFragmentManager().findFragmentById(sFragmentFrameId);
        if (firstHmiFragment == null) {
            // Create the fragment
            firstHmiFragment = new FirstHmiFragment();

            addFragmentToActivity(
                    getFragmentManager(), firstHmiFragment, sFragmentFrameId);
        }
        //Creating presenter instance and set fragment instance to presenter
        new FirstHmiPresenter(firstHmiFragment);

        //For SecondHMI
        SecondHmiFragment secondHmiFragment =
                (SecondHmiFragment) getFragmentManager().findFragmentById(sFragmentFrameId);
        if (secondHmiFragment == null) {
            // Create the fragment
            secondHmiFragment = new SecondHmiFragment();

            addFragmentToActivity(
                    getFragmentManager(), secondHmiFragment, sFragmentFrameId);
        }
        //Creating presenter instance and set fragment instance to presenter
        new SecondHmiPresenter(secondHmiFragment);
    }

    /**
     * This function add the Fragment to the Screen using FragmentManager
     *
     * @param fragmentManager FragmentManager instance
     * @param fragment        Fragment instance
     * @param frameId         Container View Id, to which Fragment needs to be added
     */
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