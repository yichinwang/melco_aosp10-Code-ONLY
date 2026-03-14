/*
 *******************************************************************************
 *
 * GetLocationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Sends the location to the business logic.
 *
 * Receives DIL events:
 * B2D_GET_LOCATION
 *
 * Sends BL events:
 * D2B_LOCATE_REJECT
 * D2B_LOCATE_RESULT
 * D2B_LOCATE_FAILED
 */

package com.redbend.client;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.EventHandler;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

/**
 * Get location and send event of checking location.
 */
public class GetLocationHandler extends EventHandler {
    private static String LOG_TAG = "GetLocationHandler";
    private int duration = 0;

    public GetLocationHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        int timeout = ev.getVarValue("DMA_VAR_TIMEOUT_SEC");
        Log.i(LOG_TAG, "!!! Get location: timeout = " + timeout);

        duration = Ipl.getLocateDuration(); 

        if (duration == -1) {
            sendEvent("D2B_LOCATE_REJECT");
        } else if (Math.abs(duration) < timeout) {
            new Thread() {
                @Override
                public void run() {
                    for (int i = 0; i < Math.abs(duration); i++) {
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            Log.d(LOG_TAG, "Thread sleep failed " + e.toString());
                            // Restore interrupted state.
                            Thread.currentThread().interrupt();
                        }
                    }

                    if (duration < 0) {
                        sendEvent("D2B_LOCATE_TIMEOUT");
                    } else {
                        if (Ipl.getLocateSuccess()) {
                            String location = Ipl.getLocation();
                            sendEvent("D2B_LOCATE_RESULT", location);
                        } else {
                        	sendEvent("D2B_LOCATE_FAILED");
                        }
                    }
                }
            }.start();
        } else {
            Log.d(LOG_TAG, "Ipl duration " + duration + " is greater than timeout " + timeout);
        }
    }

    private void sendEvent(String name, String location) {
        Event event = new Event(name);

        if ("D2B_LOCATE_RESULT".equals(name)) {
            event.addVar(new EventVar("DMA_VAR_LOCATE_RESULT", location));
        }

        ((ClientService) ctx).sendEvent(event);
    }

    private void sendEvent(String name) {
        sendEvent(name, null);
    }
}
