/*
 *******************************************************************************
 *
 * ScoutHandler.java
 *
 * Copyright (c) 1999-2020 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class ScoutHandler extends EventHandler {
	private final static String TAG = "ScoutHandler";
	
	public final static String SCOUT_ANDROID_REQUEST = "B2D_SCOMO_ANDROID_SCOUT_REQUEST";
	public final static String SCOUT_GENERIC_AND_ECU_REQUEST = "B2D_SCOMO_GENERIC_SCOUT_REQUEST";
	private final int SCOUT_SUCCESS = 0;
	
	public ScoutHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {
		Log.d(TAG, " receive events");
		if (SCOUT_ANDROID_REQUEST.equals(ev.getName()) ||
			SCOUT_GENERIC_AND_ECU_REQUEST.equals(ev.getName()))
		{
			Event event = new Event("D2B_SCOMO_SCOUT_RESULT")
					.addVar(new EventVar("DMA_VAR_SCOMO_SCOUT_COMP_RESULT", SCOUT_SUCCESS));
			((ClientService) ctx).sendEvent(event);
		}
	}
}
