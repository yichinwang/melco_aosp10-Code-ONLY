/*
 *******************************************************************************
 *
 * DownloadCompleteNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a download complete notification.
 *
 * Receives DIL events:
 * B2D_SET_DL_COMPLETED_ICON
 */

package com.redbend.client.uialerts;

import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.*;

import android.content.Context;
import android.os.Build;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;


/**
 * Display a download complete notification.
 */
public class DownloadCompleteNotificationHandler extends EventHandler {
	
	private final String LOG_TAG = getClass().getSimpleName();
		
	public DownloadCompleteNotificationHandler(Context ctx) {
		super(ctx);
	}	

	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		
		NotificationBuilder notificationBuilder = null;
		String eventName = ev.getName();
		
		if (eventName != null && eventName.equals("B2D_SET_DL_COMPLETED_ICON")) {
			Log.d(LOG_TAG, "notificationHandler: event B2D_SET_DL_COMPLETED_ICON");

			notificationBuilder = NotificationBuilder.getInstance(ctx);
			notificationBuilder.setTickerId(R.string.scomo_dl_complete_notify_ticker)
				.setContentTitleId(R.string.scomo_dl_complete_notify_title)
				.setContentTextId(R.string.scomo_dl_complete_notify_text)
				.setSmallIcon(R.drawable.ic_notify_success)
				.setAutoCancel(true)
				.setWhen(0).setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));
		}
		Log.d(LOG_TAG, "-notificationHandler");
		return notificationBuilder;
	}
}
