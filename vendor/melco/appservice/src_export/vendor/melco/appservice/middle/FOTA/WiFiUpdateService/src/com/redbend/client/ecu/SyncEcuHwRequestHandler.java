/*
 *******************************************************************************
 *
 * SyncEcuHwRequestHandler.java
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

public class SyncEcuHwRequestHandler extends EventHandler {

    private static final String LOG_TAG = "SyncEcuHwRequestHandler";

    public SyncEcuHwRequestHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        String hwId = "MOST03x12";
        String hwSerial = "12341234";
        String hwPart = "ERH-123GEN";
        String hwAddr = "MOST03x12";
        String hasNextHw = "0";

        Log.v(LOG_TAG, "handling B2D_SYNC_ECU_HW_REQUEST");

        Event event = new Event("D2B_SYNC_ECU_HW_RESPONSE")
                .addVar(new EventVar("DMA_VAR_ECU_HW_ID", hwId))
                .addVar(new EventVar("DMA_VAR_ECU_HW_SERIAL", hwSerial))
                .addVar(new EventVar("DMA_VAR_ECU_HW_PART", hwPart))
                .addVar(new EventVar("DMA_VAR_ECU_HW_ADDR", hwAddr))
                .addVar(new EventVar("DMA_VAR_ECU_HAS_NEXT_HW", hasNextHw));

        cs.sendEvent(event);
    }
}

