/*
 *******************************************************************************
 *
 * EcuGetNextCompRequestHandler.java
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

public class EcuGetNextCompRequestHandler extends EventHandler {

    private static final String LOG_TAG = "EcuGetNextCompRequestHandler";

    public EcuGetNextCompRequestHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        int installerType;
        String scomoDcId;
        int hasNext = 0;
        String errMsg = null;
        int status = 0;
        
        Log.v(LOG_TAG, "handling B2D_ECU_GET_NEXT_COMP_REQUEST");

        try {
            installerType = ev.getVar("DMA_VAR_INSTALLER_TYPE").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_INSTALLER_TYPE is missing");
            return;
        }

        // TODO:
        // Loop through the ecu_components and send event for each component that is matching
        // the given installer type with HAS_NEXT=1. Last one with HAS_NEXT=0
        switch (installerType){
            case 320:
                scomoDcId = "RB_AUTO;;CAN00x08;;ecu_100";
                break;
            case 321:
                scomoDcId = "RB_AUTO;;MOST04x12;;ecu_101";
                break;
            case 322:
                scomoDcId = "RB_AUTO;;MOST03x12;;ecu_103";
                break;
            case 323:
                scomoDcId = "RB_AUTO;;MOST03x13;;ecu_104";
                break;
            default:
                scomoDcId = "";
        }
        hasNext = 0;

        Event event = new Event("D2B_GET_NEXT_COMP_RESPONSE")
                .addVar(new EventVar("DMA_VAR_INSTALLER_TYPE", installerType))
                .addVar(new EventVar("DMA_VAR_SCOMO_DC_ID", scomoDcId))
                .addVar(new EventVar("DMA_VAR_SCOMO_SW_STATUS", status))
                .addVar(new EventVar("DMA_VAR_SCOMO_SW_ERROR_MSG", errMsg))
                .addVar(new EventVar("DMA_VAR_DIL_HAS_NEXT", hasNext));

        cs.sendEvent(event);
    }
}
