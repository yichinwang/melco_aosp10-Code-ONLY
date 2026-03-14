/*
 *******************************************************************************
 *
 * SelfRepairHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */
package com.redbend.client.self_repair;

import android.content.Context;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import android.content.SharedPreferences;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.client.ClientService;

public class SelfRepairCampaignInitiatorHandler extends EventHandler {
    private final static String LOG_TAG = "SelfRepairCampaignInitiatorHandler";
    private static Context mContext;

    public SelfRepairCampaignInitiatorHandler(Context ctx) {
        super(ctx); 
        mContext = ctx;
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        Log.d(LOG_TAG, "health check received by smm.");
        SharedPreferences sharedPref = mContext.getSharedPreferences("RedBend", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        //editor.putBoolean(SelfRepairOperationHandler.HEALTH_CHECK_HANDLED_BY_SMM, true);
        editor.commit();
    }
}
