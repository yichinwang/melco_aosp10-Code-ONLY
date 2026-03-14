/*
 *******************************************************************************
 *
 * DescmoNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.swm_common.uialerts;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Display notification when admin permissions are required.
 */
public class DescmoNotificationHandler extends EventHandler {
	
	private final String LOG_TAG = "DescmoNotificationHandler";

	public DescmoNotificationHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");	
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder
			.setTickerId(R.string.common_descmo_missing_admin_permissions)
			.setContentTitleId(R.string.common_descmo_title_missing_admin_permissions)
			.setContentTextId(R.string.common_descmo_text_missing_admin_permissions)
			.setSmallIcon(R.drawable.common_dlandins_complete)
			.setOngoing(true)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		return notificationBuilder;
	}
}
