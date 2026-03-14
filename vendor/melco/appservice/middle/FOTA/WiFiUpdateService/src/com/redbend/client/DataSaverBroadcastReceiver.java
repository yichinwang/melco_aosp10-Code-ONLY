/*
 *******************************************************************************
 *
 * DataSaverBroadcastReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.app.SmmReceive;
import com.redbend.client.DataSaverUtils;
import com.redbend.client.ui.DataSaverNotification;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class DataSaverBroadcastReceiver extends SmmReceive {

	@Override
	public void onReceive(Context context, Intent intent) {

		Log.d(LOG_TAG, "DataSaver status changed");

		if (DataSaverUtils.isEnabled(context) &&
			!DataSaverUtils.isWhitelisted(context)) {
			
			Log.d(LOG_TAG, "Active network metered, data saver enabled, client not whitelisted");
			
			DataSaverNotification.show(context,	R.string.datasaver_notify_title, 
					R.string.datasaver_notify_msg, DataSaverUtils.ENABLE_DS_NOTIF_ID);

		} else {
			Log.d(LOG_TAG, "data saver disabled");
			DataSaverNotification.dismiss(context, DataSaverUtils.ENABLE_DS_NOTIF_ID);
		}
	}
}
