/*
 *******************************************************************************
 *
 * UserSwitchReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.redbend.swm_common.MultiUserUtils;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class UserSwitchReceiver extends BroadcastReceiver {
    private static final String TAG = "UserSwitchReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive");
        if (Intent.ACTION_USER_FOREGROUND.equals(intent.getAction())) {

            int user = intent.getExtras().getInt("android.intent.extra.user_handle");
            Log.d(TAG, "user = " + user);
            if (MultiUserUtils.isPrimaryUser(context)) {
                Intent newIntent = new Intent();
                newIntent.setAction(MultiUserUtils.MULTI_USER_CURRENT_USER_IS_PRIMARY);
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    newIntent.setComponent(MultiUserUtils.getComponentName());
                }
                context.sendBroadcastAsUser(newIntent, MultiUserUtils.getMainUserHandle(),
                        MultiUserUtils.MULTI_USER_PERMISSION);
            } else {
                Intent newIntent = new Intent();
                newIntent.setAction(MultiUserUtils.MULTI_USER_CURRENT_USER_IS_NO_PRIMARY);
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    newIntent.setComponent(MultiUserUtils.getComponentName());
                }
                context.sendBroadcastAsUser(newIntent, MultiUserUtils.getMainUserHandle(),
                        MultiUserUtils.MULTI_USER_PERMISSION);
            }
        }
    }

}
