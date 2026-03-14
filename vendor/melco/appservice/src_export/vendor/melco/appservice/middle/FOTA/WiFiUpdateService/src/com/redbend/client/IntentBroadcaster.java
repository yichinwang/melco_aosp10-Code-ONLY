/*
 *******************************************************************************
 *
 * IntentBroadcaster.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Sends intents.
 *
 * Receives DIL events:
 * B2D_SCOMO_DL_CONFIRM_UI
 * B2D_SCOMO_NOTIFY_DL_UI
 * B2D_SCOMO_INSTALL_DONE
 */

package com.redbend.client;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;

import android.content.ComponentName;
import android.content.Intent;
import android.content.Context;
import android.os.Build;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class IntentBroadcaster extends EventHandler
{
	// handling SWM client intents
	public static final String TAG = "SwmcReceiver";
	
	private static final String PACKAGE_AVAILABLE_ACTIVITY = "B2D_SCOMO_DL_CONFIRM_UI";
	private static final String PACKAGE_AVAILABLE_NOTIFICATION = "B2D_SCOMO_NOTIFY_DL_UI";
	
	private static final String NEW_UPDATE_AVAILABLE = DeviceUpdateReceiver.INTENT_PREFIX + "NEW_UPDATE_AVAILABLE";
	private static final String UPDATE_SESSION_END = DeviceUpdateReceiver.INTENT_PREFIX + "UPDATE_SESSION_END";
		
	public IntentBroadcaster(Context ctx) {
		super(ctx);
	}

	private final static String LOG_TAG = "IntentBroadcaster";

	private static Intent preIntent(String eventName)
	{
		Intent intent = new Intent();
		String intentName = null;
		if (eventName.equals(PACKAGE_AVAILABLE_ACTIVITY) || eventName.equals(PACKAGE_AVAILABLE_NOTIFICATION)) {
			intentName = NEW_UPDATE_AVAILABLE;
		} else {
			intentName = UPDATE_SESSION_END;
		}
		
       	intent.setAction(intentName);
		if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
			intent.setComponent(Ipl.getExternalComponentName(intentName));
		}
		Log.d(LOG_TAG, "Broadcasts Intent: " + intentName);
       	return intent;
	}
	
	@Override
	protected void genericHandler(Event ev) {
		Intent intent = preIntent(ev.getName()); 
		ctx.sendBroadcast(intent);
	}
}
