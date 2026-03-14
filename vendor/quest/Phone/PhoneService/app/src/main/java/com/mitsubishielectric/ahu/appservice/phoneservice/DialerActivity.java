/**
 * @file        DialerActivity.java
 * @brief       Activity class to use as the default dialer activity
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.appservice.phoneservice;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.DialEventHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This DialerActivity class is used to act as the default dialer so that the necessary
 *     permissions can be added in Manifest file
 */
public class DialerActivity extends Activity {
    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Called when the activity is starting.
     * @param savedInstanceState : The previous state bundle
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialer);

        checkIntent();
        // Finish activity after processing events
        finish();
    }

    /**
     * @brief Check intent for dial event and notify dial event handler
     */
    private void checkIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "DialerActivity checkIntent action:" + action);
            sLogerInstance.info(PhoneServiceLogIds.DIALER_CHECK_INTENT, action);
            // Check for the DIAL / VIEW event
            if (Intent.ACTION_DIAL.equals(action) || Intent.ACTION_VIEW.equals(action)) {
                new DialEventHandler(this).handleEvent(intent.getData());
            }
        }
    }
}
