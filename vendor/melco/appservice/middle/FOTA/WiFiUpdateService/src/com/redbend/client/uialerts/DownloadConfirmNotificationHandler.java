/*
 *******************************************************************************
 *
 * DownloadConfirmNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a notification prompting the end-user to that a download is
 * available.
 *
 * Receives DIL events:
 * B2D_SCOMO_NOTIFY_DL_UI (not silent update only, background only)
 *
 * Sends BL events:
 * D2B_SCOMO_NOTIFY_DL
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
import com.redbend.app.NotificationBuilder;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Display notification prompting the end-user to confirm or reject the
 * download.
 */
public class DownloadConfirmNotificationHandler extends EventHandler{

	private final String LOG_TAG = "DownloadConfirmNotificationHandler::";
	
	public DownloadConfirmNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
		throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");		
		if (!ev.getName().equals("B2D_SCOMO_NOTIFY_DL_UI") &&
				!ev.getName().equals("B2D_SCOMO_DL_CONFIRM_UI")) {
			throw new CancelNotif();
		}
		int msg;
		Log.d(LOG_TAG, "notificationHandler:NotificationBuilder notificationBuilder");	
		if (ev.getVarValue("DMA_VAR_SCOMO_IS_ADDITIONAL_UPDATE") == 0){
			msg = R.string.scomo_dl_notification_text;
		}
		else {
			msg = R.string.scomo_additional_dl_notification;
		}

		NotificationBuilder notificationBuilder = NotificationBuilder.getInstance(ctx);
		notificationBuilder
			.setTickerId(R.string.scomo_dl_notification_ticker)
			.setContentTitleId(R.string.scomo_dl_notification_title)
			.setContentTextId(msg)
			.setSmallIcon(R.drawable.ic_notify_download)
			.setOngoing(true)
			.setAutoCancel(true);

		try {
			Intent notificationIntent = new Intent(ctx, ClientService.class);
			byte[] e = new Event("D2B_SCOMO_NOTIFY_DL").toByteArray();
			//Add extra for send event to SMM, flowId, also for returning flow activity to foreground
			notificationIntent.putExtra(SmmService.flowIdExtra, flowId);
			notificationIntent.putExtra(SmmService.startServiceMsgExtra, e);
			notificationIntent.putExtra(SmmService.returnFromBackground, true);
			notificationBuilder.setContentIntent(PendingIntent.getService(ctx, 0, notificationIntent,
					PendingIntent.FLAG_UPDATE_CURRENT));
		}
		catch (IOException e) {
			e.printStackTrace();
		}
		//notificationBuilder.setWhen(0).setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		Log.d(LOG_TAG, "-notificationHandler");	
		return notificationBuilder;
	}
}
