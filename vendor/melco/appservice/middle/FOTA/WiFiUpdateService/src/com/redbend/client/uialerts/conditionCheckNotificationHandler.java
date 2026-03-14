/*
 *******************************************************************************
 *
 * conditionCheckNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays an conditions unmet notification.
 *
 * Receives DIL events:
 * B2D_SCOMO_INS_UI_CONDITIONS if device is initiated (not silent update only, background only)
 */

package com.redbend.client.uialerts;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;

/**
 * Display an installation confirmation notification.
 */
public class conditionCheckNotificationHandler extends EventHandler {

	protected final String LOG_TAG = getClass().getSimpleName();

	public conditionCheckNotificationHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+conditionCheckNotificationHandler");
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder.setTickerId(R.string.condition_check_waiting_notify_ticker)
			.setContentTitleId(R.string.condition_check_waiting_notify_title)
			.setContentTextId(R.string.condition_check_waiting_notify_text)
			.setSmallIcon(R.drawable.ic_notify_success)
			.setOngoing(true)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		Log.d(LOG_TAG, "-conditionCheckNotificationHandler");
		return notificationBuilder;
	}
}

