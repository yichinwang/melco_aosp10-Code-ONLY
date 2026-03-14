/*
 *******************************************************************************
 *
 * FcmHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Parses FCM notification and, if required, sends a request for registration to
 * FcmReceiver. Implemented in RBFcmHandler.java.
 * 
 * Receives DIL events;
 * B2D_FCM_REGISTRATION_DATA
 * B2D_FCM_UN_REGISTRATION_DATA
 */

package com.redbend.swm_common;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;

/**
 * Parse FCM notification and send register request with updated sender id.
 */
public abstract class FcmHandler extends EventHandler
{
	private static final String LOG_TAG = "FcmHandler";
	
	abstract protected Class<?> getReceiverClass(); 

	public FcmHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {
		Class<?> receiverClass = getReceiverClass();
		
		byte[] bRegId = ev.getVarStrValue("DMA_VAR_NOTIF_REG_ID");
		byte[] bSenderId = ev.getVarStrValue("DMA_VAR_SENDER_ID");
		
		Intent intent = new Intent(ctx.getApplicationContext(), receiverClass);
		
		Log.d(LOG_TAG, "received request from FCM BL");

		if (bSenderId != null) {
			intent.putExtra(FcmReceiver.INTENT_EXTRA_SENDER_ID,	new String(bSenderId));
		}
		if (bRegId != null) {
			intent.putExtra(FcmReceiver.INTENT_EXTRA_REG_ID, new String(bRegId));
		}
			
		if (ev.getName().equals("B2D_FCM_REGISTRATION_DATA")) {
			intent.setAction(FcmReceiver.FCM_REGISTER_REQUEST);
			Log.d(LOG_TAG, "registration request from FCM BL");
		}
		else if (ev.getName().equals("B2D_FCM_UN_REGISTRATION_DATA")) {
			intent.setAction(FcmReceiver.FCM_UNREGISTER_REQUEST);
			Log.d(LOG_TAG, "unregistration request from FCM BL");
		}
		else {
			Log.e(LOG_TAG, "undefined request requested un-registration from FCM");
			return;
			}
		ctx.sendBroadcast(intent);
	}
}
