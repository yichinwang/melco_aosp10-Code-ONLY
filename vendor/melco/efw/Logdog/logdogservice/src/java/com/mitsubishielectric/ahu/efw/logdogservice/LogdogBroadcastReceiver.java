/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 *
 */
public class LogdogBroadcastReceiver extends BroadcastReceiver
{
    public static final String ACTION_LOGDOG_TIME_CHANGED =
                        "com.mitsubishielectric.ahu.efw.logdogservice.action.LOGDOG_TIME_SET";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent.getAction().equals(Intent.ACTION_TIMEZONE_CHANGED) ||
                intent.getAction().equals(Intent.ACTION_TIME_CHANGED) ||
                intent.getAction().equals(ACTION_LOGDOG_TIME_CHANGED)) {
            notifyTimeUpdate();
        }

    }

    private void notifyTimeUpdate() {
        LogdogServiceController.getInstance().notifyTimeUpdate();
    }
}
