/**
 * @file       BaseActivity.java
 * @brief      Base activity class of Climate HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.app.climate;

import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Base activity class of Climate HMI.
 */

public abstract class BaseActivity extends FragmentActivity {

    /**
     * @brief Method to set RootUpdater for updating views.
     * @param rootUpdater : instance of IRootUpdater.
     */
    public abstract void setRootUpdater(IRootUpdater rootUpdater);

    /**
     * @brief This function is called when the window focus is changed
     * @param hasFocus : Whether the window now has focus.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        TraceLog.log(Log.INFO, Constants.TAG, "Has focus =" + hasFocus);
        if (hasFocus) {
            setFullScreen();
        } else {
            TraceLog.log(Constants.TAG, " hasFocus " + hasFocus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when the window set to full screen
     */
    public void setFullScreen() {
        getWindow().clearFlags(View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

    }

}