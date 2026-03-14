/*
 *******************************************************************************
 *
 * DataSaverUtils.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Build;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;


public final class DataSaverUtils {
	
	// random ID number for notification from broadcast receiver
	public static final int ENABLE_DS_NOTIF_ID = 243;
	public static final String PREFS = "com.redbend.client.DataSaverUtils.PREFERENCES";
	public static final String DATA_SAVER_NOTIF_FLAG = "dataSaverShouldNotifyFlag";
	public static final String LOG_TAG = "DataSaverUtils";
	private DataSaverUtils() {}
	
	@TargetApi(24)
	public static boolean isEnabled(Context context){
		return ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED != getBackgroundStatus(context);
	}

	@TargetApi(24)
	public static boolean isWhitelisted(Context context){
		return ConnectivityManager.RESTRICT_BACKGROUND_STATUS_WHITELISTED == getBackgroundStatus(context);
	}
	
	public static boolean isActiveNetworkMetered(Context context){
		ConnectivityManager connMgr = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
		if (connMgr == null) {
			throw new RuntimeException("Connectivity manager == null");
		}
		boolean isMetered = connMgr.isActiveNetworkMetered();
		Log.d(LOG_TAG, "DataSaverUtils=> isActiveNetworkMetered returned " + isMetered);
		return isMetered;
	}
	
	@TargetApi(24)
	private static int getBackgroundStatus(Context context){
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
			return ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED;
		}
		
		ConnectivityManager connMgr = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
		if (connMgr == null) {
			throw new RuntimeException("Connectivity manager == null");
		} 
		return connMgr.getRestrictBackgroundStatus();
	}
	
	public static boolean getDataSaverShouldNotifyFlag(Context ctx){
		SharedPreferences sharedPref = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
		return sharedPref.getBoolean(DATA_SAVER_NOTIF_FLAG, false);
	}
	
	public static void setDataSaverShouldNotifyFlag(Context ctx, boolean value){
		SharedPreferences.Editor sharedPrefEdit = 
				ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
		sharedPrefEdit.putBoolean(DATA_SAVER_NOTIF_FLAG, value);
		sharedPrefEdit.apply();
	}
	
	public static boolean isDataSaverBlocking(Context ctx){
		return (isActiveNetworkMetered(ctx) && isEnabled(ctx) && 
				!isWhitelisted(ctx));
	}
}

