/*
 *******************************************************************************
 *
 * RequestAbRebootNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Reboots to recovery mode.
 *
 * Receives DIL events:
 * B2D_SCOMO_REBOOT_REQUEST
 *
 * Sends BL events:
 * D2B_SCOMO_INSTALL_CANNOT_PROCEED
 * D2B_SCOMO_VERIFICATION_FAILURE
 */

package com.redbend.client.uialerts;

import android.app.Notification;
import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;

/**
 * Display a reboot to recovery mode dialog box. Reboots automatically if a silent update.
 */
public class RequestAbRebootNotificationHandler extends EventHandler {

	private final String B2D_SCOMO_REBOOT_REQUEST = "B2D_SCOMO_REBOOT_REQUEST";
	private final String B2D_SCOMO_REBOOT_CONFIRM_REQUEST = "B2D_SCOMO_REBOOT_CONFIRM_REQUEST";

	private final String LOG_TAG = "RequestAbRebootNotificationHandler";

	public RequestAbRebootNotificationHandler(Context ctx) { super(ctx); }

	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
			throws CancelNotif {

		Log.d(LOG_TAG, "+notificationHandler");
		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder.setSmallIcon(R.drawable.ic_notify_rb)
				.setStyle(new Notification.BigTextStyle())
				.setOngoing(true)
				.setAutoCancel(true)
				.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		if (ev.equals(B2D_SCOMO_REBOOT_REQUEST)) {
			notificationBuilder.setTickerId(R.string.dualpart_notify_force_reboot_req_title)
					.setContentTitleId(R.string.dualpart_notify_force_reboot_req_title);
		} else if (ev.equals(B2D_SCOMO_REBOOT_CONFIRM_REQUEST)) {
			notificationBuilder.setTickerId(R.string.dualpart_notify_reboot_req_title)
				.setContentTitleId(R.string.dualpart_notify_reboot_req_title);
		}
		return notificationBuilder;
	}
}
