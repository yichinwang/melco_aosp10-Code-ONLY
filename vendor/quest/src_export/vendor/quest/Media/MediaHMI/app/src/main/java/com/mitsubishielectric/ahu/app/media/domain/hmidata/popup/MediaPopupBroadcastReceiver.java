/**
 * @file        MediaPopupData.java
 * @brief       This class is responsible for receiving broadcasts
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 *@brief  Popup broadcast receiver class
 */
public class MediaPopupBroadcastReceiver extends BroadcastReceiver {

    /**
     * Constructor
     */
    public MediaPopupBroadcastReceiver() {
        //default constructor
    }

    /**
     * @brief Method which receives broadcasts
     * @param context : context
     * @param intent : intent
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        MediaPopupManager.getInstance().handleBroadcastEvent(intent);
        TraceLog.exitLog();
    }
}
