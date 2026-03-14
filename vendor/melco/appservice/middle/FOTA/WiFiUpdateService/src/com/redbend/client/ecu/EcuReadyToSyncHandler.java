/*
 *******************************************************************************
 *
 * EcuReadyToSyncHandler.java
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

public class EcuReadyToSyncHandler extends EventHandler {

    private static final String LOG_TAG = "EcuReadyToSyncHandler";

    public EcuReadyToSyncHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        String hwId;
        String hwSerial;
        String hwPart;
        String hwAddr;

        Log.v(LOG_TAG, "handling B2D_ECU_READY_TO_SYNC");

        // TODO:
        // Loop through hw_components and send events accordingly
        hwId = "MOST03x12";
        hwSerial = "12341234";
        hwPart = "ERH-123GEN";
        hwAddr = "MOST03x12";
        sendEvent(cs, hwId, hwSerial, hwPart, hwAddr);

        hwId = "CAN00x08";
        hwSerial = "12341234";
        hwPart = "ERH-826PWR";
        hwAddr = "CAN00x08";
        sendEvent(cs, hwId, hwSerial, hwPart, hwAddr);

        hwId = "MOST04x12";
        hwSerial = "serial1";
        hwPart = "ENG-555RRZ";
        hwAddr = "MOST04x12";
        sendEvent(cs, hwId, hwSerial, hwPart, hwAddr);
    }

    private void sendEvent(ClientService cs, String hwId, String hwSerial, String hwPart, String hwAddr){
        Event event = new Event("D2B_ECU_STARTED")
                .addVar(new EventVar("DMA_VAR_ECU_HW_ID", hwId))
                .addVar(new EventVar("DMA_VAR_ECU_HW_SERIAL", hwSerial))
                .addVar(new EventVar("DMA_VAR_ECU_HW_PART", hwPart))
                .addVar(new EventVar("DMA_VAR_ECU_HW_ADDR", hwAddr));

        cs.sendEvent(event);
    }
}
