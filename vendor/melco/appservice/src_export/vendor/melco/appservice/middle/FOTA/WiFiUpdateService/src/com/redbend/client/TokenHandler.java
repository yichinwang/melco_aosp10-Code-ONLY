/*
 *******************************************************************************
 *
 * TokenHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.tokenProvider.TokenProvider;
import com.redbend.tokenProvider.TokenProviderResponse;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class TokenHandler extends EventHandler {
    private final static String TAG = "TokenHandler";

    public final static String B2D_ETP_TOKEN_REQUEST = "B2D_ETP_TOKEN_REQUEST";
    public final static String B2D_ETP_TOKEN_NOTIFICATION = "B2D_ETP_TOKEN_NOTIFICATION";
    public final static int TOKEN_EXPIRED = 0;


    public TokenHandler(Context ctx) {
        super(ctx);
    }

    @Override
    protected void genericHandler(Event ev) {
        TokenProvider tokenProvider = new TokenProvider(ctx);
        int sessionType = ev.getVarValue("DMA_VAR_ETP_SESSION_TYPE");

        if (ev.getName() == null){
            return;
        }

        switch (ev.getName()){
        case B2D_ETP_TOKEN_REQUEST:
            TokenProviderResponse tokenProviderResponse = tokenProvider.tokenRequest(Ipl.getDeviceId(ctx), sessionType);
            if (tokenProviderResponse == null)
            {
                Log.e(TAG, "DevID: " + Ipl.getDeviceId(ctx) + " sessionType: " + sessionType + " Event D2B_ETP_TOKEN_RESPONSE not sent!");
            }
            else
            {
                Event event = new Event("D2B_ETP_TOKEN_RESPONSE")
                        .addVar(new EventVar("DMA_VAR_ETP_RESULT", tokenProviderResponse.getResult()))
                        .addVar(new EventVar("DMA_VAR_ETP_TOKEN", tokenProviderResponse.getToken()))
                        .addVar(new EventVar("DMA_VAR_ETP_SESSION_TYPE", sessionType));
                ((ClientService) ctx).sendEvent(event);
            }
            break;
        case B2D_ETP_TOKEN_NOTIFICATION:
            if (ev.getVarValue("DMA_VAR_ETP_NOTIFICATION_TYPE") == TOKEN_EXPIRED) {
                tokenProvider.notify(TOKEN_EXPIRED, sessionType);
                Log.d(TAG, "Token notification: token expired");
            } else {
                Log.d(TAG, "Token notification: Unknown notification type");
            }
            break;
        default:
            break;
        }
    }
}
