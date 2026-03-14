/*
 *******************************************************************************
 *
 * BatteryLowNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Notifies the end-user that the update was interrupted by a low battery.
 * After user-confirmation, the business logic checks the battery level using
 * GetBatteryLevelHandler. If the battery level is too low, this class handles
 * background notification while the class BatteryLow handles foreground
 * notification.
 *
 * Receives DIL events:
 * B2D_SCOMO_INS_CHARGE_BATTERY_UI (background only)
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
 * Display Charge Request notification
 */
public class BatteryLowNotificationHandler extends EventHandler {
	
	protected final String LOG_TAG = getClass().getSimpleName();

	public BatteryLowNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
			throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");
			NotificationBuilder builder = NotificationBuilder.getInstance(ctx);
			builder.setContentTitleId(R.string.charge_request_notification_title)
				.setContentTextId(R.string.charge_request_notification_text)
				.setTickerId(R.string.charge_request_notification_ticker)
				.setSmallIcon(R.drawable.ic_notify_rb)
				.setOngoing(false)
				.setAutoCancel(true)
				.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		Log.d(LOG_TAG, "-notificationHandler");
		return builder;
	}
}
