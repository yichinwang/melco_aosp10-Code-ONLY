/*
 *******************************************************************************
 *
 * PushServerTypeChangeReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.SmmClient;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class PushServerTypeChangeReceiver extends BroadcastReceiver {

    private final static String LOG_TAG = "pushServerTypeChangeReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("com.redbend.swmc.chang_push_server_type".equals(intent.getAction())) {
            String value = intent.getStringExtra("ServerType");
            Log.d(LOG_TAG, "ServerType=" + value);
            if (value != null) {
                Event ev = new Event("D2B_PUSHSERVER_CHANGE");
                ev.addVar(new EventVar("DMA_VAR_NODE_VALUE", value));
                SmmClient.sendEventToSmmService(context, ClientService.class, ev);
            }
        }
    }

}
