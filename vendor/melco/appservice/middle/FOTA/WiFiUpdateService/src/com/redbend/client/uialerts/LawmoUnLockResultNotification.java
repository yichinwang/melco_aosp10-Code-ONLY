/*
 *******************************************************************************
 *
 * LawmoUnLockResultNotification.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a notification that the device was unlocked.
 *
 * Receives DIL events:
 * B2D_LAWMO_UNLOCK_RESULT_SUCCESS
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
 * Display a UnLock result notification.
 */
public class LawmoUnLockResultNotification extends EventHandler {
	private final String LOG_TAG = getClass().getSimpleName();
	
	public LawmoUnLockResultNotification(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		
		NotificationBuilder notificationBuilder = null;
		int showText = -1;
		Log.d(LOG_TAG, "event: " + ev.getName());
		
		if ("B2D_LAWMO_UNLOCK_RESULT_SUCCESS".equals(ev.getName())) {
			showText = R.string.device_unlocked;
		}
		else
		{
			showText = R.string.device_cannot_be_unlocked;
		}
		
		notificationBuilder =  NotificationBuilder.getInstance(ctx);
		notificationBuilder.setContentTitleId(R.string.lock_result)
			.setContentTextId(showText)
			.setTickerId(showText)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setWhen(0)
			.setOngoing(false)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		Log.d(LOG_TAG, "description: " + showText);
		return notificationBuilder;
	}
}
