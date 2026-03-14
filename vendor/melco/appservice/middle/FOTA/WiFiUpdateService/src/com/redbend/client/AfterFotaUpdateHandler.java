/*
 *******************************************************************************
 *
 * AfterFotaUpdateHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class AfterFotaUpdateHandler extends EventHandler {
	public final static String TAG = "AfterFotaUpdateHandler";

	
	public AfterFotaUpdateHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {
		Log.d(TAG, "+ AfterFotaUpdateHandler receive events");
		if ("B2D_CONTINUE_UPDATE_AFTER_FOTA".equals(ev.getName())) {
			Log.d(TAG, "receive B2D_CONTINUE_UPDATE_AFTER_FOTA");
		}
		// accept is sent in any case to continue the regular flow
		((ClientService) ctx).sendEvent(new Event("D2B_SCOMO_ACCEPT"));
		Log.d(TAG, "-AfterFotaUpdateHandler receive events" + ev.getName());
	}
}
