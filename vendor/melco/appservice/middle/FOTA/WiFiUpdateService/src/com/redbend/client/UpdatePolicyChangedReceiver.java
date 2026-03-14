/*
 *******************************************************************************
 *
 * UpdatePolicyChangedReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.app.SmmReceive;

import android.content.Context;
import android.content.Intent;
import com.redbend.app.Event;

public class UpdatePolicyChangedReceiver extends SmmReceive{
	
	@Override
	public void onReceive(Context ctx, Intent intent)
	{
		Event event = new Event("D2B_UPDATE_POLICY_CHANGED");
		sendEvent(ctx, ClientService.class, event);
		ctx.unregisterReceiver(this);
	}
}
