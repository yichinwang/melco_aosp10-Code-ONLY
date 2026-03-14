/*
 *******************************************************************************
 *
 * WipeAgentHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Wipes device (LAWMO).
 *
 * Receives DIL events:
 * B2D_LAWMO_WIPE_AGENT_LAUNCH
 *
 * Sends BL events:
 * D2B_LAWMO_WIPE_AGENT_ENDED_FAILURE
 * D2B_LAWMO_WIPE_AGENT_ENDED_SUCCESS
 */

package com.redbend.client;

import com.redbend.app.Event;

import android.app.admin.DevicePolicyManager;
import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

/**
 * Wipe device (LAWMO)
 */
public class WipeAgentHandler extends LawmoHandlerBase {
	private static final String CLASS_NAME = "WipeAgentHandler";
	public WipeAgentHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected void handleEvent(Event ev) {
		
	}
	
	@Override
	protected int tryOperation(Context context) throws SecurityException {
		Log.d(CLASS_NAME,  CLASS_NAME + ".tryOperation");

		_dpm.wipeData(DevicePolicyManager.WIPE_EXTERNAL_STORAGE);
		Log.e(CLASS_NAME,  CLASS_NAME + ".tryOperation wipe failed");
		return 0; // return fail as after wipe command the device should reset so this code is not really reachable.
	}

	@Override
	protected String getResultStringForDebug(int result) {
		if (result == 1) {
			return "unsupported result for wipe:" + result;
		}
		return "Wipe failed";
	}

	@Override
	protected String getEvent(int result) {
		if (result == 1) {
			Log.e(CLASS_NAME, " getEvent - unsupported result: " + result); // We currently implement wipe as factory reset, so
															//once wipe operation occurred the device will reset and successful wipe
															//event will never be sent to the engine.
		}
		return "D2B_LAWMO_WIPE_AGENT_ENDED_FAILURE";
	}
}
