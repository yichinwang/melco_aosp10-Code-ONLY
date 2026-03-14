/*
 *******************************************************************************
 *
 * DetailedSessTrackingHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;

import java.nio.charset.StandardCharsets;

public class DetailedSessTrackingHandler extends EventHandler {
    private static final String LOG_TAG = "DetailedSessTrackingHandler";

    final static String B2D_MSG_STSTRK_RESULT = "B2D_MSG_STSTRK_RESULT";
    private final static String VAR_STSTRK_RESULT = "VAR_STSTRK_RESULT";

    DetailedSessTrackingHandler(Context ctx) { super(ctx); }

    @Override
    protected void genericHandler(Event ev) {
        if (ev.getName().equals(B2D_MSG_STSTRK_RESULT)) {
            Log.d(LOG_TAG, "Event " + B2D_MSG_STSTRK_RESULT + " contains "
                    + VAR_STSTRK_RESULT + "="+ getVarStstrkResult(ev));
        }
    }

    private String getVarStstrkResult(Event ev) {
        return String.valueOf(ev.getVarValue(VAR_STSTRK_RESULT));
    }
}
