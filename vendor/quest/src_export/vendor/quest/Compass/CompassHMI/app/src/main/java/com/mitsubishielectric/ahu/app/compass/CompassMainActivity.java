/**
 * @file       CompassMainActivity.java
 * @brief      Main activity class of Compass HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.compass.presentation.view.CompassFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief CompassMainActivity will load the view of compass.
 */
public class CompassMainActivity extends AppCompatActivity {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Invokes when activity is created.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        entryLog();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass_main);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
        addBaseFragment();

        exitLog();
    }

    /**
     * @brief Function used to add CompassFragment to the view.
     */
    private void addBaseFragment() {

        entryLog();

        CompassFragment compassFragment = new CompassFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_fragment, compassFragment).commit();

        exitLog();
    }

    /**
     * @brief Invokes when user press back.
     */
    @Override
    public void onBackPressed() {
        entryLog();
        super.onBackPressed();
        finish();
        exitLog();
    }

    /**
     * @brief Invokes when activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mLogUtility.terminate();
    }


}
