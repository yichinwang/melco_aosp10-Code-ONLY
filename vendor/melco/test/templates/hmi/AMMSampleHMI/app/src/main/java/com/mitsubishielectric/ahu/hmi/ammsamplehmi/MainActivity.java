/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi.AspHmiFragment;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi.AspHmiPresenter;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi.AudioModeHmiFragment;
import com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi.AudioModeHmiPresenter;


public class MainActivity extends Activity {


    private static final String TAG = "AmmHMI:MainActivity";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onCreate()");

        super.onCreate(savedInstanceState);

        int sActivityLayoutFile = R.layout.activity_main;
        int sFragmentFrameId    = R.id.main_frame;

        setContentView(sActivityLayoutFile);

        //For Audio Mode HMI
        AudioModeHmiFragment audioModeHmiFragment =
            (AudioModeHmiFragment)getFragmentManager().findFragmentById(sFragmentFrameId);
        if (audioModeHmiFragment == null) {
            // Create the fragment
            audioModeHmiFragment = new AudioModeHmiFragment();

            addFragmentToActivity(
                getFragmentManager(), audioModeHmiFragment, sFragmentFrameId);
        }
        //Creating presenter instance and set fragment instance to presenter
        new AudioModeHmiPresenter(audioModeHmiFragment);

        //For Audio Signal Processing HMI
        AspHmiFragment aspHmiFragment =
            (AspHmiFragment)getFragmentManager().findFragmentById(sFragmentFrameId);
        if (aspHmiFragment == null) {
            // Create the fragment
            aspHmiFragment = new AspHmiFragment();

            addFragmentToActivity(
                getFragmentManager(), aspHmiFragment, sFragmentFrameId);
        }
        //Creating presenter instance and set fragment instance to presenter
        new AspHmiPresenter(aspHmiFragment);
    }

    /**
     * Add fragmenr to view.
     * @param fragmentManager fragment manager
     * @param fragment fragment to be added
     * @param frameId container layout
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
        super.onResume();
    }

    /**
     * Lifecycle onPause.
     */
    @Override
    public void onPause() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onPause()");
        super.onPause();
    }
}
