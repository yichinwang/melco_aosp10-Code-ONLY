/*
 *******************************************************************************
 *
 * EventHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Handles DIL events.
 */

package com.redbend.app;

import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public abstract class EventHandler {
	private final String LOG_TAG="EventHandler";
	public class CancelNotif extends Exception {

		private static final long serialVersionUID = 1L;

	}

	protected Context ctx;
	private Intent intent;
	private NotificationBuilder notif;
	
	public EventHandler(Context ctx) {
		this.ctx = ctx;
	}
	
	/**
	 * @param ev  Event to Handle
	 * @return an Activity to display
	 */
	protected Intent activityHandler(Event ev) {
		return null;
	}
	
	/**
	 * @param ev  Event to Handle
	 * @param flowId  flow for which to display the notification
	 * @return a Notification.Builder for notification to show
	 * @throws CancelNotif  In order to remove the notification, throw it
	 */
	protected NotificationBuilder notificationHandler(Event ev, int flowId) throws CancelNotif {
		return null;
	}
	
	/**
	 * @param ev  Event to Handle
	 */
	protected void genericHandler(Event ev) {
		// empty
	}
	
	public final void handle(Event ev, int flowId) throws CancelNotif {
		intent = activityHandler(ev);
		if (intent != null) {
			Log.d(LOG_TAG, "is activity");
			return;
		}
		notif = notificationHandler(ev, flowId);
		if (notif != null) {
			Log.d(LOG_TAG, "is notification");
			return;
		}
		Log.d(LOG_TAG, "is genericHandler");
		genericHandler(ev);
	}
	
	public final void cancelNotif() throws CancelNotif {
		throw new CancelNotif();
	}
	
	public final boolean hasActivity() {
		return intent != null;
	}
	
	public final boolean hasNotification() {
		return notif != null;
	}
	
	public final Intent getIntent() {
		return intent;
	}
	
	public final NotificationBuilder getNotification() {
		return notif;
	}
}

