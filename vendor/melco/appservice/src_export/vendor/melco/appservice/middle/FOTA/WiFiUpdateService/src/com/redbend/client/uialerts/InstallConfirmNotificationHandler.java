/*
 *******************************************************************************
 *
 * InstallConfirmNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays an installation confirmation notification.
 *
 * Receives DIL events:
 * B2D_SCOMO_INS_CONFIRM_UI if device is initiated (not silent update only, background only)
 */

package com.redbend.client.uialerts;

import android.content.Context;
import android.os.Build;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
/**
 * Display an installation confirmation notification.
 */
public class InstallConfirmNotificationHandler extends EventHandler {
	
	private final String LOG_TAG = "InstallConfirmNotificationHandler::";

	public InstallConfirmNotificationHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder.setTickerId(R.string.scomo_install_waiting_notify_ticker)
			.setContentTitleId(R.string.scomo_install_waiting_notify_title)
			.setContentTextId(R.string.scomo_install_waiting_notify_text)
			.setSmallIcon(R.drawable.ic_notify_success)
			.setOngoing(true)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		return notificationBuilder;
	}
}
