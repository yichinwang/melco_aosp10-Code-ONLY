/**
 * @file        SystemTimeChangeEvent.java
 * @brief       This BroadcastReceiver will handle the system time change event
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Arya Krishna
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to handle system time change events.
 */
public class SystemTimeChangeEvent extends BroadcastReceiver {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Instance of ISystemTimeChangeEventListener
     */
    private static ISystemTimeChangeEventListener sSystemTimeChangeEventListener;

    /**
     * @brief Default constructor for manifest entry
     */
    public SystemTimeChangeEvent() {
        // Empty constructor
    }

    /**
     * @brief Constructor for initialising listener
     * @param systemTimeChangeEventListener : Instance of system time change event
     */
    public SystemTimeChangeEvent(ISystemTimeChangeEventListener systemTimeChangeEventListener) {
        sSystemTimeChangeEventListener = systemTimeChangeEventListener;
    }

    /**
     * @brief Overridden method invoked when broadcast is received.
     * @param context : Context in which the receiver is running.
     * @param intent  : Intent received from the broadcast.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        if (context != null && intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_SYSTEM_TIME_CHANGE_ONRECEIVE_ACTION, action);
            if (action.equalsIgnoreCase(DeviceServiceConstants.ACTION_TIME_SET)
                    && sSystemTimeChangeEventListener != null) {
                sSystemTimeChangeEventListener.notifySystemTimeChanged();
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SYSTEM_TIME_CHANGE_EVENT_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SYSTEM_TIME_CHANGE_CONTEXT_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

}