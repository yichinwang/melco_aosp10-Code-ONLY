/*
 *******************************************************************************
 *
 * DevIdPermissionHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import java.io.IOException;
import java.util.ArrayList;

import com.redbend.app.Event;
import com.redbend.app.EventVar;

import android.content.DialogInterface;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.swm_common.permissions.PermissionHandler;

public class DevIdPermissionHandler extends PermissionHandler{

	private static final int SYNC_ACTIVITY_REQUEST_CODE = 1;
	private static final String ANDROID_PERMISSION_PHONE_STATE = Manifest.permission.READ_PHONE_STATE;
	public final static int SCOMO_MODE_USER = 3;
	
	private boolean isDuringRequest = true;
	private static int m_triggerMode = 0;
	private TextView m_textView;
	private Button m_confirmButton;

	@Override
	protected void setActiveView(boolean start, Event ev) {

		String eventName = ev.getName();
		if (eventName.equals("B2D_CHECK_DEV_ID_PERMISSION_STATUS"))	{
			// for event B2D_CHECK_DEV_ID_PERMISSION_STATUS - no view needed
			Log.i(LOG_TAG, "DevIdPermissionHandler activity got event, " + eventName + ", no need to set active view");
			return;
		}
		
		// Event B2D_ASK_DEV_ID_PERMISSIONS
		setContentView(R.layout.loading_activity);
		m_textView = (TextView) findViewById(R.id.loading_text);
		m_confirmButton = (Button) findViewById(R.id.ConfirmButton);
		m_confirmButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Log.i(LOG_TAG,
						"DevIdPermissionHandler: 'ok' button was clicked, move to background");
				moveTaskToBack(true);
			}
		});
		
		String resultText = getString(R.string.loading);
		m_textView.setText(resultText);
	}

	private void sendDevIdResponse(String devid) {
		sendEvent(new Event("D2B_DEV_ID_RESPONSE")
			.addVar(new EventVar("DMA_VAR_DEV_ID", devid)));
	}

	@Override
    public void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		byte event[] = getIntent().getByteArrayExtra("eventMsg");
		try {
			Event receivedEvent = new Event(event);
			Log.d(LOG_TAG, "Handling " + receivedEvent.getName());
			m_triggerMode = receivedEvent.getVarValue("DMA_VAR_DEV_ID_TRIGGER_MODE");
			
			switch (receivedEvent.getName()){
			case "B2D_ASK_DEV_ID_PERMISSIONS":
				String rationalMessage = (getString(R.string.swm_device_permissions_explanation) + "\n\n")
						.concat(getString(R.string.swm_device_permissions_phone));
				PermissionHandler.displayRationalMessage(rationalMessage,
						new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int which) {
								requestPermissions(new String[]{ANDROID_PERMISSION_PHONE_STATE},
										SYNC_ACTIVITY_REQUEST_CODE);
							}
						}, this);
				break;
			case "B2D_CHECK_DEV_ID_PERMISSION_STATUS":
				
				Log.d(LOG_TAG, "Handling B2D_CHECK_DEV_ID_PERMISSION_STATUS, triggerMode is: " + m_triggerMode);
				if (PermissionHandler.ShouldShowRational(this, ANDROID_PERMISSION_PHONE_STATE) == true)
				{
					// no permissions and should request
					Log.d(LOG_TAG, "should ask for permission: " + ANDROID_PERMISSION_PHONE_STATE);
					sendEvent(new Event("D2B_DEV_ID_SHOULD_ASK_PERMISSIONS"));
				}
				else{
					// no permissions but should NOT request since "Never ask again" option was chosen.
					// sending a response of a null devId to release the vdm thread.
					Log.d(LOG_TAG, "should not ask for permission: " + ANDROID_PERMISSION_PHONE_STATE);
					sendDevIdResponse(null);
				}
				isDuringRequest = false;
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
		Log.d(LOG_TAG, "+onRequestPermissionsResult");

		ArrayList<String> deniedPermissions = new ArrayList<String>();
		for (int i = 0; i < permissions.length; i++)
    	{
    		if (grantResults[i] != PackageManager.PERMISSION_GRANTED)
    		{  
    			deniedPermissions.add(permissions[i]);
    		}
    	}
		
    	if (deniedPermissions.isEmpty())
    	{
    		// permission granted
    		Log.d(LOG_TAG, "onRequestPermissionsResult - All permissions granted");
    		if (requestCode == SYNC_ACTIVITY_REQUEST_CODE) {
    			sendEvent(new Event("D2B_DEV_ID_PERMSSIONS_HAS_RESPONSE").addVar(new EventVar("DMA_VAR_HAS_PERMISSION", 1)));
    		}
    	}
    	else
    	{
    		// at least one permission was denied
    		Log.d(LOG_TAG, "onRequestPermissionsResult - At least one permission denied");

    		if (requestCode == SYNC_ACTIVITY_REQUEST_CODE) {
    			sendEvent(new Event("D2B_DEV_ID_PERMSSIONS_HAS_RESPONSE").addVar(new EventVar("DMA_VAR_HAS_PERMISSION", 0)));
    		}
    	}
    	
    	isDuringRequest = false;
    	Log.d(LOG_TAG, "onRequestPermissionsResult, triggerMode was: " + m_triggerMode);
    	if (m_triggerMode != SCOMO_MODE_USER) {
			finish();
		}
	}
	
	@Override
	protected void onDestroy() {

		if (isDuringRequest) {
			sendEvent(new Event("D2B_DEV_ID_PERMSSIONS_HAS_RESPONSE").addVar(new EventVar("DMA_VAR_HAS_PERMISSION", 0)));
			isDuringRequest = false;
		}			

		super.onDestroy();
	}

}
