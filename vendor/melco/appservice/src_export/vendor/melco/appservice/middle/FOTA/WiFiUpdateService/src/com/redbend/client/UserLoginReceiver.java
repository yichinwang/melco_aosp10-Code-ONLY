/*
 *******************************************************************************
 *
 * UserLoginReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import android.content.Intent;

import com.redbend.app.Event;
import com.redbend.app.SmmReceive;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
/*	
 * UserLoginReceiver - When the user logs into Android - initiate the unlock BL
 * Listening to android.intent.action.USER_PRESENT
 */

public class UserLoginReceiver extends SmmReceive
{
	@Override
	public void onReceive(Context context, Intent intent)
	{
		Log.i(LOG_TAG, "+onReceive");
		sendEvent(context, ClientService.class, new Event("D2B_USER_LOGGED_IN"));
	}
}
