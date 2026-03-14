/*
 *******************************************************************************
 *
 * EcuGetAttrRequestHandler.java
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

public class EcuGetAttrRequestHandler extends EventHandler {

    private static final String LOG_TAG = "EcuGetAttrRequestHandler";

    public EcuGetAttrRequestHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        int attrType;
        String scomoId;
        byte[] bytesData;
        int installerType;
        String attrData = "";
        int isCompMissing = 0;
        String errMsg = null;
        int status = 0;

        Log.v(LOG_TAG, "handling B2D_ECU_GET_ATTR_REQUEST");

        try {
            attrType = ev.getVar("DMA_VAR_ATTR_TYPE").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_ATTR_TYPE is missing");
            return;
        }
        
        try {
            bytesData = ev.getVar("DMA_VAR_SCOMO_DC_ID").getStrValue();
            scomoId = new String(bytesData, "UTF-8");
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_SCOMO_DC_ID is missing");
            return;
        }

        try {
            installerType = ev.getVar("DMA_VAR_INSTALLER_TYPE").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_INSTALLER_TYPE is missing");
            return;
        }

        // TODO: actually get the attributes from ecu_components
        switch(attrType)
        {
            case 0: // SWM_COMP_ATTR_NAME
                attrData = "Firmware";
                break;
            case 2: // SWM_COMP_ATTR_VER
                attrData = "1";
                break;
            case 7: // SWM_COMP_ATTR_TOOL_VER
                attrData = "";
                break;
            default:
                attrData = "";
        }
        isCompMissing = 0;
        //

        Event event = new Event("D2B_GET_ATTR_RESPONSE")
                .addVar(new EventVar("DMA_VAR_ATTR_TYPE", attrType))
                .addVar(new EventVar("DMA_VAR_SCOMO_DC_ID", scomoId))
                .addVar(new EventVar("DMA_VAR_INSTALLER_TYPE", installerType))
                .addVar(new EventVar("DMA_VAR_ATTR_DATA", attrData))
                .addVar(new EventVar("DMA_VAR_IS_COMP_MISSING", isCompMissing))
                .addVar(new EventVar("DMA_VAR_SCOMO_SW_STATUS", status))
                .addVar(new EventVar("DMA_VAR_SCOMO_SW_ERROR_MSG", errMsg));

        cs.sendEvent(event);
    }
}
