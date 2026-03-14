/*
 *******************************************************************************
 *
 * DilEcuScoutRequestHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client.ecu;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.client.ClientService;

public class DilEcuScoutRequestHandler extends EventHandler {

    private static final String LOG_TAG = "DilEcuScoutRequestHandler";

    public DilEcuScoutRequestHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        long correlator;
        
        Log.v(LOG_TAG, "handling B2D_ECU_SCOUT_REQUEST");
        
        try {
        	correlator = ev.getVar("DMA_VAR_CORRELATOR").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_CORRELATOR is missing");
            return;
        }

        Event event = new Event("D2B_SCOMO_SCOUT_RESULT")
                .addVar(new EventVar("DMA_VAR_SCOMO_SCOUT_COMP_RESULT", 0))
                .addVar(new EventVar("DMA_VAR_CORRELATOR", correlator));

        cs.sendEvent(event);
    }
}
