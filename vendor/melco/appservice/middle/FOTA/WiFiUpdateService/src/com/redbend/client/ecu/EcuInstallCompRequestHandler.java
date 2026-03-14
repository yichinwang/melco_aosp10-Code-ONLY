/*
 *******************************************************************************
 *
 * EcuInstallCompRequestHandler.java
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

import java.io.IOException;

import static com.redbend.client.PlanFileReader.*;

public class EcuInstallCompRequestHandler extends EventHandler {

    private static final String LOG_TAG = "EcuInstallCompRequestHandler";
    public EcuInstallCompRequestHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        int updateResult = 0;
        int correlator;
        byte[] bytesData;
        int insPhase = 0;
        String compId = null;
        Log.v(LOG_TAG, "handling B2D_ECU_INSTALL_COMP_REQUEST");

        try {
            correlator = ev.getVar("DMA_VAR_CORRELATOR").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_CORRELATOR is missing");
            return;
        }

        try {
            bytesData = ev.getVar("DMA_VAR_SCOMO_DC_ID").getStrValue();
            compId = new String(bytesData, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(LOG_TAG, "DMA_VAR_SCOMO_DC_ID is missing");
            return;
        }
        try {
            insPhase = ev.getVarValue("DMA_VAR_INS_PHASE");
        } catch (Exception e){
            e.printStackTrace();
            Log.e(LOG_TAG, "DMA_VAR_INS_PHASE is missing");
            return;
        }
        try {
            if (isPlanFileExist(compId, insPhase)){
                Log.d(LOG_TAG, "Execute plan file");
                updateResult = performCommands(getCommandsFromPlanFile(compId, insPhase));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        Event event = new Event("D2B_SCOMO_INSTALL_RESULT")
                .addVar(new EventVar("DMA_VAR_CORRELATOR", correlator))
                .addVar(new EventVar("DMA_VAR_SCOMO_INSTALL_COMP_RESULT", updateResult));

        cs.sendEvent(event);
    }
}
