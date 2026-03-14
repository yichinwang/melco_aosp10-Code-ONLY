/*
 *******************************************************************************
 *
 * ErrorNotifyHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client.uialerts;

import com.redbend.app.*;
import com.redbend.client.ui.DataSaverNotification;
import com.redbend.client.DataSaverUtils;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class ErrorNotifyHandler extends EventHandler{
	
	protected final String LOG_TAG = "ErrorNotifyHandler::";

	public ErrorNotifyHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event event, int flowId)
			throws CancelNotif {
		String eventName = event.getName();
		Log.d(LOG_TAG, "event name: " + eventName);
		
		if(DataSaverNotification.isDataSaverCase(ctx, event))
		{
			//check about notify datasaver
			if (DataSaverUtils.getDataSaverShouldNotifyFlag(ctx)){
				NotificationBuilder notificationBuilder = DataSaverNotification.build(ctx, R.string.datasaver_whitelist_req_notify_title, 
						R.string.datasaver_whitelist_req_notify_msg);
				DataSaverUtils.setDataSaverShouldNotifyFlag(ctx, false);
				return notificationBuilder;		
			}	
			Log.d(LOG_TAG, "notificationHandler=> Data Saver notification is displayed");		
			
			return null;
		}

		NotificationBuilder builder = NotificationBuilder.getInstance(ctx);
		builder.setContentTitleId(R.string.app_name)
			.setContentTextId(R.string.error_msg)
			.setTickerId(R.string.error_msg)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setOngoing(false)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));

		return builder;
	}		
}
