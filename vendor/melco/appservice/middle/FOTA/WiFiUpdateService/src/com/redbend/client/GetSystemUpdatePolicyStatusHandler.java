/*
 *******************************************************************************
 *
 * GetSystemUpdatePolicyStatusHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * send the system update permission to the business logic.
 *
 * Receives DIL events:
 * B2D_GET_SYSTEM_UPDATE_POLICY_STATUS
 *
 * Sends BL events:
 * D2B_GET_SYSTEM_UPDATE_POLICY_STATUS_RESPONSE with variable DMA_VAR_POLICY_STATUS
 */

package com.redbend.client;

import android.content.Context;
import android.app.admin.DevicePolicyManager;
import android.app.admin.SystemUpdatePolicy;
import android.os.Build;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

/**
 * Get System update permission type.
 */
public class GetSystemUpdatePolicyStatusHandler extends EventHandler
{
	private static final String LOG_TAG = "GetSystemUpdatePolicyStatusHandler";
	
	private final static String B2D_GET_SYSTEM_UPDATE_POLICY_STATUS = "B2D_GET_SYSTEM_UPDATE_POLICY_STATUS";
	private final static String D2B_GET_SYSTEM_UPDATE_POLICY_STATUS_RESPONSE = "D2B_GET_SYSTEM_UPDATE_POLICY_STATUS_RESPONSE";
	private final static String DMA_VAR_POLICY_STATUS = "DMA_VAR_POLICY_STATUS";
	private final static String DMA_VAR_POLICY_UPDATE_WINDOW_START = "DMA_VAR_POLICY_UPDATE_WINDOW_START";
	private final static String DMA_VAR_POLICY_UPDATE_WINDOW_END = "DMA_VAR_POLICY_UPDATE_WINDOW_END";
	private final static int SYSTEM_UPDATE_PERMITTED = 1;
	private final static int SYSTEM_UPDATE_WINDOWED = 2;
	private final static int SYSTEM_UPDATE_NOT_PERMITTED = 3;
			
	public GetSystemUpdatePolicyStatusHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {

		if (!ev.getName().equals(B2D_GET_SYSTEM_UPDATE_POLICY_STATUS))	{
			Log.i(LOG_TAG, "handler got event, " + ev.getName() + ", ignoring");
			return;
		}
		
		Event event = getUpdatePolicyEvent();
		((ClientService)ctx).sendEvent(event);
	}
	
	private Event getUpdatePolicyEvent() {
		Log.d(LOG_TAG, "+getSystemUpdatePermission");
			
		Event event = getDefaultPolicyEvent();
		
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M){
			return event;
		}
		
		DevicePolicyManager dpm =
			    (DevicePolicyManager)this.ctx.getSystemService(Context.DEVICE_POLICY_SERVICE);
		if (dpm == null) {
			Log.d(LOG_TAG, "getSystemUpdatePermission no DevicePolicyManager");
			return event;
		}
		
		Log.i(LOG_TAG, "getSystemUpdatePermission DevicePolicyManager: " + dpm.toString());
		SystemUpdatePolicy sup = null;
		
		try {
			sup = dpm.getSystemUpdatePolicy();
		} catch (Exception e) {
			Log.d(LOG_TAG, "getSystemUpdatePermission exception from getSystemUpdatePolicy" + e.getMessage());
			sup = null;
		}
		if (sup == null) {
			Log.d(LOG_TAG, "getSystemUpdatePermission no SystemUpdatePolicy");
			return event;
		} 
		Log.i(LOG_TAG, "getSystemUpdatePermission SystemUpdatePolicy: " + sup.toString());
		
		int p =  sup.getPolicyType();
		Log.d(LOG_TAG, "getSystemUpdatePermission policy type is: " + p);
		
		int permissionStatus = SYSTEM_UPDATE_PERMITTED;
		int startTime = 0;
		int endTime = 0;
		
		switch (p) {
        	case SystemUpdatePolicy.TYPE_POSTPONE:
        		permissionStatus = SYSTEM_UPDATE_NOT_PERMITTED;
                break;
        	case SystemUpdatePolicy.TYPE_INSTALL_WINDOWED:
        		startTime = sup.getInstallWindowStart();
        		endTime = sup.getInstallWindowEnd();
        		permissionStatus = SYSTEM_UPDATE_WINDOWED;
        		break;
        	case SystemUpdatePolicy.TYPE_INSTALL_AUTOMATIC:   
        	default: 
        		permissionStatus = SYSTEM_UPDATE_PERMITTED;
                break;
		}
		
		event = new Event(D2B_GET_SYSTEM_UPDATE_POLICY_STATUS_RESPONSE)
				.addVar(new EventVar(DMA_VAR_POLICY_STATUS, permissionStatus))
				.addVar(new EventVar (DMA_VAR_POLICY_UPDATE_WINDOW_START, startTime))
				.addVar(new EventVar (DMA_VAR_POLICY_UPDATE_WINDOW_END, endTime));
		
		Log.d(LOG_TAG, "ScomoConfirm systemUpdatePermission is: " +  permissionStatus +
				" startTime =" + startTime + ", endTime = " + endTime);					
		Log.i(LOG_TAG, "-getSystemUpdatePermission");
		return event;		
	}
	
	private static Event getDefaultPolicyEvent(){
		Event event = new Event(D2B_GET_SYSTEM_UPDATE_POLICY_STATUS_RESPONSE)
				.addVar(new EventVar(DMA_VAR_POLICY_STATUS, SYSTEM_UPDATE_PERMITTED))
				.addVar(new EventVar (DMA_VAR_POLICY_UPDATE_WINDOW_START, 0))
				.addVar(new EventVar (DMA_VAR_POLICY_UPDATE_WINDOW_END, 0));
		
		return event;
	}
}
