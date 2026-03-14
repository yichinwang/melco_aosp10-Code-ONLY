/*
 *******************************************************************************
 *
 * SmsPermissionNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 *******************************************************************************
 *
 * Notifies the end-user that the the sms\wap permission is needed
 * in order the application to receive WAP push.
 *
 * Receives DIL events:
 * B2D_ASK_SMS_PERMISSIONS (background only)
 *
 *******************************************************************************
 */

package com.redbend.client.uialerts;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Display sms permission notification
 */
public class SmsPermissionNotificationHandler extends EventHandler {
	
	protected final String LOG_TAG = getClass().getSimpleName();
	
	public SmsPermissionNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
			throws CancelNotif {
		if (!ev.getName().equals("B2D_ASK_SMS_PERMISSIONS")) {
			Log.d(LOG_TAG, "SmsPermissionNotificationHandler: should not handle permissions, Event is: " 
				+ ev.getName());
			throw new CancelNotif();
		}
		Log.d(LOG_TAG, "+SmsPermissionNotificationHandler");
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder.setContentTitleId(R.string.swm_device_permissions_notify_title)
			.setContentTextId(R.string.swm_device_permissions_notify_text)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setOngoing(true)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		Log.d(LOG_TAG, "-SmsPermissionNotificationHandler");
		return notificationBuilder;
	}
}
