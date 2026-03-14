/*
 *******************************************************************************
 *
 * MultiUserBroadcastReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.SmmClient;
import com.redbend.app.SmmReceive;
import com.redbend.swm_common.FcmReceiver;
import com.redbend.swm_common.MultiUserUtils;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class MultiUserBroadcastReceiver extends SmmReceive {

    private ClientService csHandle = null;

    public void setCSHandle(ClientService cs) {
        csHandle = cs;
    }

    public static IntentFilter getMultiUserBroadcastFilter() {
        IntentFilter multiUserFilter = new IntentFilter();
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_BAIDU);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_FCM);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_WAP);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_LOCK);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_UNLOCK);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_BROADCAST_RING);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_CURRENT_USER_IS_NO_PRIMARY);
        multiUserFilter.addAction(MultiUserUtils.MULTI_USER_CURRENT_USER_IS_PRIMARY);
        return multiUserFilter;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();

        if (MultiUserUtils.MULTI_USER_BROADCAST_FCM.equals(action)
                || MultiUserUtils.MULTI_USER_BROADCAST_BAIDU.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_BROADCAST_FCM/MULTI_USER_BROADCAST_BAIDU");
            int cancelType = intent.getIntExtra("DMA_VAR_CANCEL_TYPE",
                    FcmReceiver.CANCEL_SESSION_NO_CANCEL);
            Event ev = new Event("D2B_NET_NOTIFICATION");
            ev.addVar(new EventVar("DMA_VAR_CANCEL_TYPE", cancelType));
            sendEvent(context, ClientService.class, ev);
            return;
        }

        if (MultiUserUtils.MULTI_USER_BROADCAST_WAP.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_BROADCAST_WAP");
            String nia = intent.getStringExtra("DMA_VAR_NIA_MSG");            
            Event ev = new Event("D2B_NET_NIA");
            ev.addVar(new EventVar("DMA_VAR_NIA_MSG", nia));            
            sendEvent(context, ClientService.class, ev);
            return;
        }

        if (MultiUserUtils.MULTI_USER_BROADCAST_LOCK.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_BROADCAST_LOCK");
            String password = intent.getStringExtra("password");
            if (password != null) {
                ((DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE))
                        .resetPassword(password, 0);
            }
            return;
        }

        if (MultiUserUtils.MULTI_USER_BROADCAST_UNLOCK.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_BROADCAST_UNLOCK");
            ((DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE))
                    .resetPassword("", 0);
            return;
        }

        if (MultiUserUtils.MULTI_USER_CURRENT_USER_IS_NO_PRIMARY.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_CURRENT_USER_IS_NO_PRIMARY");
            if (MultiUserUtils.isPrimaryUser(context) && csHandle != null) {
                Log.d(LOG_TAG, "Receive: This is not the primary user");
                csHandle.setPrimaryUserInBackground(1, true);
            }
            return;
    }

        if (MultiUserUtils.MULTI_USER_CURRENT_USER_IS_PRIMARY.equals(action)) {
            Log.d(LOG_TAG, "Receive: MULTI_USER_CURRENT_USER_IS_PRIMARY");
            if (MultiUserUtils.isPrimaryUser(context) && csHandle != null) {
                Log.d(LOG_TAG, "Receive: This is the primary user");
                csHandle.simulateHomeKeyEvent();
                csHandle.setPrimaryUserInBackground(1, false);
                Log.d(LOG_TAG, "Send Event D2B_CLIENT_CHANGE_TO_PRIMARY_USER");
                Event ev = new Event("D2B_CLIENT_CHANGE_TO_PRIMARY_USER");
                SmmClient.sendEventToSmmService(context, ClientService.class, ev);
            }
        }
    }
}
