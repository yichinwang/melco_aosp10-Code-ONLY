/**
 * @file       StatusBarViewReceiver.java
 * @brief      StatusBarViewReceiver class provides all functionality related to status bar.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif : Class to handle the broad cast receiver for the status bar clicked.
 */
public class StatusBarViewReceiver extends BroadcastReceiver {

    /**
     * @param context : Context of the using class.
     * @param intent  : Intent received from the broadcast.
     * @brief Overridden method invoked when new broadcast is received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getAction() != null
                && intent.getAction()
                .equals(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION)) {
            int actionId = intent.getIntExtra(ClimatePopUpConstant.StatusIntentDetails
                    .CLIMATE_STATUS_DATA, ClimatePopUpConstant.INVALID_DATA_VALUE);
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "View id : " + actionId);

            Bundle bundle = new Bundle();
            bundle.putInt(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);
            Message msg = new Message();
            msg.setData(bundle);
            StatusNotificationHandler.getStatusUpdater().sendMessage(msg);
        } else {
            TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Unhandled action received");
        }
    }
}
