/*
 *******************************************************************************
 *
 * SmsPermissionHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import java.io.IOException;

import com.redbend.app.Event;
import com.redbend.app.EventVar;

import android.Manifest;
import android.content.DialogInterface;
import android.os.Bundle;
import com.redbend.swm_common.permissions.PermissionHandler;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class SmsPermissionHandler extends PermissionHandler{

	private static final int ASYNC_ACTIVITY_REQUEST_CODE = 2;

	private static final String ANDROID_PERMISSION_RECEIVE_SMS = Manifest.permission.RECEIVE_SMS;
    private static final String ANDROID_PERMISSION_RECEIVE_WAP = Manifest.permission.RECEIVE_WAP_PUSH;
    
	@Override
	protected void setActiveView(boolean start, Event ev) {

	}
	
	@Override
    public void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);

		byte event[] = getIntent().getByteArrayExtra("eventMsg");
		try {
			Event receivedEvent = new Event(event);
			Log.d(LOG_TAG, "Handling " + receivedEvent.getName());
			switch (receivedEvent.getName()){
			case "B2D_ASK_SMS_PERMISSIONS":
				String rationalMessage = (getString(R.string.swm_device_permissions_explanation) + "\n\n")
						.concat(getString(R.string.swm_device_permissions_sms));
				PermissionHandler.displayRationalMessage(rationalMessage,
						new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int which) {
								requestPermissions(new String[]{ANDROID_PERMISSION_RECEIVE_SMS},
										ASYNC_ACTIVITY_REQUEST_CODE);
							}
						}, this);
				break;
			case "B2D_GET_SMS_PERMISSION":
				// check if Android M and above
				if (PermissionHandler.ShouldHandlePermissions() == true) {
					if (PermissionHandler.hasPermission(ANDROID_PERMISSION_RECEIVE_SMS, this) == true) {
						Log.d(LOG_TAG, "has permission: " + ANDROID_PERMISSION_RECEIVE_SMS);
					}
					else {
						// check if should show rational, and never show me again is on
						if (PermissionHandler.ShouldShowRational(this, ANDROID_PERMISSION_RECEIVE_SMS) == true) {
							sendEvent(new Event("D2B_NO_SMS_PERMISSION")
							.addVar(new EventVar("DMA_VAR_SHOULD_ASK_PERMISSIONS", 1)));
						}
						else {
							sendEvent(new Event("D2B_NO_SMS_PERMISSION")
							.addVar(new EventVar("DMA_VAR_SHOULD_ASK_PERMISSIONS", 0)));
						}
						Log.d(LOG_TAG, "doesn't have permission: " + ANDROID_PERMISSION_RECEIVE_SMS);
					}
				}
				else {
					Log.d(LOG_TAG, "Permissions are not supported in this SDK");
				}
				finish();
				break;
			default:
				break;
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			finish();
		}
	}
	
	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		Log.d(LOG_TAG, "+onRequestPermissionsResult - no need to do anything");
		sendEvent(new Event("D2B_SMS_PERMISSION_ASKED"));

	    finish();
	}

}
