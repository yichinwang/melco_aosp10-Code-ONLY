/*
 *******************************************************************************
 *
 * UninstallReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.SmmReceive;
import com.redbend.client.ui.InstallApk;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;


public class UninstallReceiver extends SmmReceive
{
	
	static private final String REMOVE_RESULT_EVENT = "D2B_SCOMO_REMOVE_COMP_RESULT";
	static private final String REMOVE_RESULT_VAR = "DMA_VAR_SCOMO_REMOVE_COMP_RESULT";
	@Override
	public void onReceive(Context context, Intent intent)
	{
		int result = -1;
		String msg = "";
		if (intent != null){
			result = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, 
					InstallApk.SWM_UA_ERR_FAILED_TO_UNINSTALL_APK);
			msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
		}
		
		if (result == PackageInstaller.STATUS_SUCCESS){
			result = InstallApk.SWM_RESULT_SUCCESS;
		} else {
			result = InstallApk.SWM_UA_ERR_FAILED_TO_UNINSTALL_APK;
			Log.d(LOG_TAG, "DmcUninstallReceiver: Failed to uninstall apk: " + msg);
		}		
		sendEvent(context, ClientService.class, new Event(REMOVE_RESULT_EVENT).
				addVar(new EventVar(REMOVE_RESULT_VAR, result)));
		Log.i(LOG_TAG, "onReceive DmcUninstallReceiver sending uninstall result: " + result);
	}
}
