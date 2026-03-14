/*
 *******************************************************************************
 *
 * ProcessingUpdateNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a notification prompting the end-user to that a the DP
 * 	in the server is being processing. 
 * 
 * Receives DIL events:
 * B2D_DP_PROCESSING_UPDATE_UI (background only)
 *
 * Sends BL events:
 * 
 */

package com.redbend.client.uialerts;

import java.io.IOException;
import android.app.PendingIntent;
import android.content.Intent;
import com.redbend.app.SmmService;
import com.redbend.client.ClientService;

import android.content.Context;
import android.os.Build;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;



/**
 * Display Processing Update notification 
 */
public class ProcessingUpdateNotificationHandler extends EventHandler{

	private final String LOG_TAG = "ProcessingUpdateNotificationHandler::";
	
	public ProcessingUpdateNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");		
		if (!ev.getName().equals("B2D_DP_PROCESSING_UPDATE_UI")) {
			throw new CancelNotif();
		}

		Log.d(LOG_TAG, "notificationHandler:NotificationBuilder");	
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder
			.setTickerId(R.string.processing_update)
			.setContentTitleId(R.string.processing_update)
			.setContentTextId(R.string.processing_update)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setOngoing(true)
			.setAutoCancel(true)
			.setWhen(0).setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));;

		Log.d(LOG_TAG, "-notificationHandler");	
		return notificationBuilder;
	}
}
