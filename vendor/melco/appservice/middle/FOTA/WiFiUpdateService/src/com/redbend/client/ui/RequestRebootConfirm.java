/*
 *******************************************************************************
 *
 * RequestRebootConfirm.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client.ui;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.PowerManager;
import android.view.View;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.DilActivity;
import com.redbend.app.Event;

/**
 * Display a reboot to recovery mode dialog box. Reboots automatically if a silent update.
 */
public class RequestRebootConfirm extends DilActivity {
	
	private AlertDialog mDialog;
	private boolean mShouldForceReboot;
	protected final static String B2D_SCOMO_REBOOT_CONFIRM_REQUEST = "B2D_SCOMO_REBOOT_CONFIRM_REQUEST";

	private AlertDialog getDialog() {
		Log.d(LOG_TAG, "RequestRebootConfirm: +getDialog");
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setMessage(getString(R.string.scomo_title))
		.setIcon(R.drawable.ic_menu_rb)
		.setTitle(getString(R.string.reboot_popup))
		.setCancelable(false)
		.setPositiveButton(getString(R.string.ok),
				new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog, int id) {
				sendEvent(new Event("D2B_SCOMO_ACCEPT"));
			}
		});

		Log.d(LOG_TAG, "RequestRebootConfirm: -getDialog");
		return builder.create();
	}

	@Override
	protected void setActiveView(boolean start, Event ev) {
		Log.d(LOG_TAG, "RequestRebootConfirm: +setActiveView");
		if (ev.getName().equals(B2D_SCOMO_REBOOT_CONFIRM_REQUEST)){
			boolean isSilent = ev.getVarValue("DMA_VAR_SCOMO_ISSILENT") == 1;
			boolean isCritical = ev.getVarValue("DMA_VAR_SCOMO_CRITICAL") == 1;
			mShouldForceReboot = ev.getVarValue("DMA_VAR_IS_DUAL_PART_RECOVERY") == 0;
		
			if ((isSilent || isCritical) && mShouldForceReboot == true) {
				Log.d(LOG_TAG, "RequestRebootConfirm: forced reboot in silent or critical campaign");
				sendEvent(new Event("D2B_SCOMO_ACCEPT"));
				return;
			}

			if (mDialog == null) {
				if (mShouldForceReboot) {
					Log.d(LOG_TAG, "RequestRebootConfirm: forced reboot");
					mDialog = getDialog();
					mDialog.show();

					setVisible(true);
				} else {
					Log.d(LOG_TAG, "RequestRebootConfirm: showing no force reboot screen");
					// showNoForceRebootScreen();
				}
			}
		}
		Log.d(LOG_TAG, "RequestRebootConfirm: -setActiveView");
	}

	public void onDismissButtonClicked(View v){

		Log.d(LOG_TAG, "RequestRebootConfirm: +onDismissButtonClicked");
		Intent homeIntent = new Intent(Intent.ACTION_MAIN, null);
	    homeIntent.addCategory(Intent.CATEGORY_HOME);
	    homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
	    startActivity(homeIntent);
	}

	public void onRebootNowButtonClicked(View v){
		Log.d(LOG_TAG, "RequestRebootConfirm: +onRebootNowButtonClicked");

		PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
		pm.reboot(null);
	}

	@Override
	protected void onStop() {
		super.onStop();
	}

	@Override
	protected void doSetVisible(boolean isVisible) {
		// don't set visible from onStart()
		// rather do it after doing some logic based on event
	}
}
