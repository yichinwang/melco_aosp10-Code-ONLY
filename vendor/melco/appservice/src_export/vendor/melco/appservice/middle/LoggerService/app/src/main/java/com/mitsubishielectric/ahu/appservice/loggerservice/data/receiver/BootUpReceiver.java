/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon.ComUtil;

public class BootUpReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        try {
            if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
                ComUtil.outputDebug("BootUpReceiver receives. However, this service ignores it.(NOP)");
            }
        } catch (NullPointerException e) {
            ComUtil.outputDebug("SERVICE EXCEPTION");
        }

    }

}
