/*
 *******************************************************************************
 *
 * ApkInstallReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.SmmReceive;
import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.client.ui.InstallApk;

public class ApkInstallReceiver extends SmmReceive {
	static private final String INSTALL_RESULT_EVENT = "D2B_SCOMO_INSTALL_COMP_RESULT";
	static private final String INSTALL_RESULT_VAR = "DMA_VAR_SCOMO_INSTALL_COMP_RESULT";

	@Override
	public void onReceive(Context context, Intent intent) {
		int result = -1;
		String msg = "";
		if (intent != null) {
			result = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, InstallApk.SWM_UA_ERR_FAILED_TO_INSTALL_APK);
			msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
			
			switch (result) {
				case (PackageInstaller.STATUS_SUCCESS): {
					Log.i(LOG_TAG, "onReceive installation succeeded");
					result = InstallApk.SWM_RESULT_SUCCESS;
				}
				break;
		        case (PackageInstaller.STATUS_PENDING_USER_ACTION): {
		        	Log.i(LOG_TAG, "onReceive calling for user action");
		        	Intent activityIntent = new Intent((Intent) intent.getParcelableExtra(Intent.EXTRA_INTENT));
		        	activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		        	context.startActivity(activityIntent);
		            return;
		        }
		        default: {
					Log.d(LOG_TAG, "Failed to install apk: PackageInstaller result " + result +
							" msg = " + msg);
					result = InstallApk.SWM_UA_ERR_FAILED_TO_INSTALL_APK;
		        }
			}
		}

		sendEvent(context, ClientService.class,
				new Event(INSTALL_RESULT_EVENT).addVar(new EventVar(INSTALL_RESULT_VAR, result)));
		Log.i(LOG_TAG, "onReceive ApkInstallReceiver sending install result: " + result);
	}
}
