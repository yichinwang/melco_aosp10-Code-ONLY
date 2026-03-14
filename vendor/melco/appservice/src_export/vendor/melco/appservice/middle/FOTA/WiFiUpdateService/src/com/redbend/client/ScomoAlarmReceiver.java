/*
 *******************************************************************************
 *
 * ScomoAlarmReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Listens for polling alarm set by ScomoAlarmSetter.
 *
 * Sends BL events:
 * D2B_DL_TIMESLOT_TIMEOUT: when a polling alarm expires
 */

package com.redbend.client;

import com.redbend.app.Event;
import com.redbend.app.SmmReceive;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

/** 
 * Listen for polling alarm set by \ref ScomoAlarmSetter.
 */
public class ScomoAlarmReceiver extends SmmReceive { 
    @Override
    public void onReceive(Context context, Intent intent) {
        
		Event event = new Event("D2B_DL_TIMESLOT_TIMEOUT");
		Log.v("ScomoAlarmReceiver", "Scomo alarm expired, sending event " + event.getName());
		sendEvent(context, ClientService.class, event);
    }
}
