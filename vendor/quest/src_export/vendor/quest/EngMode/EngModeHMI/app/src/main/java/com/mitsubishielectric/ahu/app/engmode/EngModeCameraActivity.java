/**
 * @file        EngModeCameraActivity.java
 * @brief       This file contains the camera rvc view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.CameraRvcFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class EngModeCameraActivity extends AppCompatActivity {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Invokes when activity is created.
     *
     * @param savedInstanceState :Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);
        addBaseFragment();
        setContentView(R.layout.camera_activity);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method used to notify when focus gained in activity to update screen.
     * @param hasFocus : Whether activity has focus.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        String hasfocus = "Has focus =" + hasFocus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_ACTIVITY_HAS_FOCUS, hasfocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_ACTIVITY_NO_FOCUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add EngModeMain Fragment to the view.
     */
    private void addBaseFragment() {
        TraceLog.entryLog();
        CameraRvcFragment engModeBaseFragment = new CameraRvcFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_base_fragment, engModeBaseFragment).commit();
        TraceLog.exitLog();
    }

    /**
     * @brief Function invokes when activity destroy.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mLogerInstance.terminate();
    }

}


