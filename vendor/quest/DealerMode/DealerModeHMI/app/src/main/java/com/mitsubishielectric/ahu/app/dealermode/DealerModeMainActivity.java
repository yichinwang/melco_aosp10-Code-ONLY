/**
 * @file       DealerModeMainActivity.java
 * @brief      Main activity class of DealerModeHMI..
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.DealerModeMainFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Main activity class of DealerModeHMI.
 */
public class DealerModeMainActivity extends AppCompatActivity {

    /**
     * Instance of Cyclic Log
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
        super.onCreate(savedInstanceState);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        if (savedInstanceState == null) {
            addBaseFragment();
        }
        setContentView(R.layout.activity_dealermode);
    }

    /**
     * @brief Method used to notify when focus gained in activity to update screen.
     * @param hasFocus : Whether activity has focus.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ACTIVITY_HAS_FOCUS, hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ACTIVITY_NO_FOCUS, hasFocus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DealerModeMain Fragment to the view.
     */
    private void addBaseFragment() {
        TraceLog.entryLog();
        DealerModeMainFragment dealerModeBaseFragment = new DealerModeMainFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.dealermode_frame_layout_base_fragment, dealerModeBaseFragment).commit();
        TraceLog.exitLog();
    }

    /**
     * @brief Function invokes when back button is pressed.
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        super.onBackPressed();
        mLogerInstance.terminate();
        TraceLog.exitLog();
    }
}
