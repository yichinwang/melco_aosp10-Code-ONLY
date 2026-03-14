/**
 * @file      AntiTheftMainActivity.java
 * @brief     Main activity class of AntiTheft HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.BroadcastReceiver;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.presentation.view.AntiTheftFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Main activity class of AntiTheft HMI.
 */
public class AntiTheftMainActivity extends AppCompatActivity {

    /**
     * Member variable for overlay action
     */

    private static final String ACTION_OVERLAY_CHANGED = "com.mea.meaa.intent.action.OVERLAY_CHANGED";



    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of BroadcastReceiver
     */
    private BroadcastReceiver mThemeChangeReceiver;

    /**
     * @brief Invokes when activity is created.
     *
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        entryLog();

        super.onCreate(savedInstanceState);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
        setContentView(R.layout.activity_anti_theft_main);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFTMAINACTIVITY_ONCREATE,
                "AntiTheftMainActivity onCreate() is called");
        addFragment();

        exitLog();
    }

    /**
     * @brief Method used to add AntiTheftFragment to the view.
     */
    private void addFragment() {
        entryLog();

        AntiTheftFragment antiTheftFragment = new AntiTheftFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_main_activity, antiTheftFragment).commit();

        exitLog();
    }

    /**
     * @brief Invokes when Activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        entryLog();
        super.onDestroy();
        mLogerInstance.terminate();
        exitLog();
    }
}
