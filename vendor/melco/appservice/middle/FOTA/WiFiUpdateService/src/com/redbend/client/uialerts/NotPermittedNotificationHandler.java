/*
 *******************************************************************************
 *
 * NotPermittedNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a notification that an update was not done because of policy.
 *
 * Receives DIL events:
 * DMA_MSG_SCOMO_NOTIFY_NOT_PERMITTED
 *
 * Sends BL events:
 * NONE
 */

package com.redbend.client.uialerts;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.NotificationBuilder;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Display notification informing the end-user that an update was not done because of policy.
 */
public class NotPermittedNotificationHandler extends EventHandler{

	private final String LOG_TAG = "NotPermittedNotificationHandler::";
	
	public NotPermittedNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");		
		if (!ev.getName().equals("B2D_SYSTEM_UPDATE_POLICY_STATUS_NOT_PERMITTED_UI")) {
			throw new CancelNotif();
		}
		Log.i(LOG_TAG, "NotPermittedNotificationHandler got the expected event, " + ev.getName() + ".");
		

		Log.d(LOG_TAG, "notificationHandler:Notification.Builder notificationBuilder");	
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder.setContentTitleId(R.string.scomo_dl_notification_title)
			.setContentTextId(R.string.Update_rejected_due_to_policy)
			.setTickerId(R.string.scomo_dl_notification_ticker)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setOngoing(false)
			.setAutoCancel(true)
			.setContentIntent(PendingIntent.getActivity(ctx, 0, new Intent(), 0));
		
		Log.d(LOG_TAG, "-notificationHandler");	
		return notificationBuilder;
	}
}

