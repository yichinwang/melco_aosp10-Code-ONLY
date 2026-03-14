/*
 *******************************************************************************
 *
 * DataSaverNotification.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client.ui;

import com.redbend.client.DataSaverUtils;

import com.redbend.app.*;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public final class DataSaverNotification {
	
	private static final String LOG_TAG = "DataSaverNotification::";
	private final static int VDM_ERR_COMMS_NON_FATAL = 0x6303;   
	private final static int VDM_ERR_COMMS_SOCKET_TIMEOUT = 0x6304; 
	private final static int VDM_ERR_COMMS_SOCKET_ERROR = 0x6305;
	private final static int ERR_TYPE_DL_NETWORK  = 0x6381;
	private final static int ERR_TYPE_DM_GENERAL = 0x6382;
	
	private DataSaverNotification() {}
	
	public static void show(Context context, int titleResourceID, 
			int textResourceID, int notificationID ){
		
		NotificationManager notificationManager = (NotificationManager) context
				.getSystemService(Context.NOTIFICATION_SERVICE);

		NotificationBuilder builder = build(context, titleResourceID, textResourceID);

		notificationManager.notify(notificationID, builder.build());
	}
	
	public static void dismiss(Context context, int notificationID){
		NotificationManager notificationManager = (NotificationManager) context
				.getSystemService(Context.NOTIFICATION_SERVICE);
		
		notificationManager.cancel(notificationID);
	}
	

	public static NotificationBuilder build(Context context, int titleResourceID, 
			int textResourceID){
		
		NotificationBuilder builder = NotificationBuilder.getInstance(context);
		
		Intent enableIntent = new Intent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS,
				Uri.parse("package:" + context.getPackageName()));
		enableIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

		PendingIntent enablePendingIntent = PendingIntent.getActivity(context, (int)System.currentTimeMillis(), enableIntent,
				PendingIntent.FLAG_UPDATE_CURRENT);
		
		builder.setContentTitleId(titleResourceID)
			.setContentTextId(textResourceID)
			.setSmallIcon(R.drawable.ic_notify_rb)
			.setStyle(new Notification.BigTextStyle())
			.setOngoing(false).setAutoCancel(true)
			.setContentIntent(enablePendingIntent);
		
		return builder;		
	}
	
	public static boolean isDataSaverCase(Context ctx, Event event) 
	{
		String eventName = event.getName();
		boolean isDataSaver = false;
		if (eventName.equals("B2D_DNLD_FAILURE") || eventName.equals("B2D_DM_ERROR_UI") || eventName.equals("B2D_DM_ABORTED_UI")){
			if (DataSaverNotification.isNetworkError(event) && DataSaverUtils.isDataSaverBlocking(ctx)) {
				isDataSaver = true;
			}
		}
		Log.d(LOG_TAG, "notificationHandler=> isDataSaverCase returned " + isDataSaver);
		return isDataSaver;
	}

	public static boolean isNetworkError(Event event){
		EventVar err_var = null;
		
		if (event.getName().equals("B2D_DM_ABORTED_UI")){
			return true;
		}

		try {
			err_var = event.getVar("DMA_VAR_ERROR");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			err_var = null;
		}
		
		boolean result = (err_var != null && 
				(err_var.getValue() == VDM_ERR_COMMS_NON_FATAL ||
				err_var.getValue() == VDM_ERR_COMMS_SOCKET_TIMEOUT ||
				err_var.getValue() == VDM_ERR_COMMS_SOCKET_ERROR ||
				err_var.getValue() == ERR_TYPE_DM_GENERAL || 
				err_var.getValue() == ERR_TYPE_DL_NETWORK));
		Log.d(LOG_TAG, "notificationHandler=> isNetworkError returned " + result);
		return result;
	}

}
