/*
 *******************************************************************************
 *
 * EventIntentService.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Generates Android Intents when receiving DIL events, and generates BL events
 * when receiving Android Intents.
 */

package com.redbend.app;

import java.io.IOException;
import java.util.TreeSet;

import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.*;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;

abstract public class EventIntentService extends Service
{
	private static final String LOG_TAG = "EventIntentService";
	public static final String PERMISSION = "com.redbend.permission.EVENT_INTENT";

	private TreeSet<String> uiEventsFilter = new TreeSet<String>();
	private TreeSet<String> eventsFilter = new TreeSet<String>();

	private void printVersion()
	{
		String version;

		try {
			version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
		} catch (PackageManager.NameNotFoundException e) {
			version = "unknown";
		}
		Log.d(LOG_TAG, " **** Red Bend Software EventIntentService Version: " + version + " ****");
	}

	/* method that need to be implemented how an event will be forwarded to SMM */
	abstract protected void sendEvent(Event ev);
	
	/* method that need to be implemented how the communication with the SMM is closed */
	abstract protected void shutdown();
	
	private final BroadcastReceiver m_shutdownReceiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			Log.i(LOG_TAG, "System in shutdown, stopping the service");
			shutdown();
			stopSelf();
		}
	};

	@Override
	public void onCreate()
	{
		super.onCreate();		
		printVersion();
		registerReceiver(m_shutdownReceiver, new IntentFilter(Intent.ACTION_SHUTDOWN));
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		try{
			unregisterReceiver(m_shutdownReceiver);
		} catch (IllegalArgumentException e) {
			// we dont really care if there was exception or not - we just 
			// dont want to crash. An exception could occur if the receiver 
			// was not register before calling the unregisterReceiver method.
		}
		Log.d(LOG_TAG, "-onDestroy");
	}

	@Override
	public IBinder onBind(Intent intent) {
		return null;
	}

	protected void addEventToSmm(String eventName) {
		eventsFilter.add(eventName);
	}

	protected void addEventFromSmm(String eventName) {
		uiEventsFilter.add(eventName);
	}

	/* methods that return true if the event should be forwarded */
	protected boolean filterEventFromSmm(String eventName) {
		return uiEventsFilter.contains(eventName);
	}

	protected boolean filterEventToSmm(String eventName) {
		return eventsFilter.contains(eventName);
	}

	@SuppressLint("InlinedApi")
	protected void recvEvent(Event ev) {
		if (!filterEventFromSmm(ev.getName())) {
			Log.i(LOG_TAG, "Incoming Event " + ev.getName() + " filtered out");
			return;
		}

		// Send intent to client service
		Intent i = ev.createIntent();
		if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.JELLY_BEAN) {
			i.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
		}
		Log.i(LOG_TAG, "Received event " + ev.getName());
		i.setComponent(new ComponentName(getApplicationContext(), "com.redbend.client.ClientService"));
		try {
        	i.putExtra(SmmService.receivedEventExtra, ev.toByteArray());
        }
        catch (IOException e) {
        	Log.e(LOG_TAG, "Error serializing event, " + e.getMessage());
            return;
       }
       Log.i(LOG_TAG, "Starting service with:" + i.getAction() + " event:" + ev.getName());
       
       startService(i);
	}

	/** Returns true if the event has been processed, and shouldn't be sent.
	 * @param ev The event that has been received
	 * @return True if the event has been processed and shouldn't be transmitted
	 */
	protected boolean processEvent(Event ev)
	{
		return false;
	}
	
	/**workaround for: service was killed by swipe application
	*out and was not restored as a sticky (Android 4.4, 4.4.2 bug)
	*/
	@Override
	public void onTaskRemoved(Intent rootIntent) {
		Log.i(LOG_TAG, "+onTaskRemoved");
	    Intent restartServiceIntent = new Intent(getApplicationContext(),
	            this.getClass());
	    restartServiceIntent.setPackage(getPackageName());

	    PendingIntent restartServicePendingIntent = PendingIntent.getService(
	            getApplicationContext(), 1, restartServiceIntent,
	            PendingIntent.FLAG_ONE_SHOT);
	    AlarmManager alarmService = (AlarmManager) getApplicationContext()
	            .getSystemService(Context.ALARM_SERVICE);
	    alarmService.set(AlarmManager.ELAPSED_REALTIME,
	            SystemClock.elapsedRealtime() + 1000,
	            restartServicePendingIntent);

	    Log.i(LOG_TAG, "-onTaskRemoved");
	    super.onTaskRemoved(rootIntent);
	}
	
	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		Log.i(LOG_TAG, "onStartCommand received intent: " + intent);
		if (intent == null || intent.getAction() == null) {
			return START_STICKY;
		}

		Event ev;

		try {
			ev = new Event(intent);
		} catch (IOException e) {
			Log.e(LOG_TAG, "Error receiving " + intent + e.getMessage());
			return START_STICKY;
		}

		String eventName = ev.getName();

		if (processEvent(ev)) {
			Log.i(LOG_TAG, "Outgoing Event " + eventName + " was processed and won't be sent.");
		}
		else if (!filterEventToSmm(eventName)) {
			Log.i(LOG_TAG, "Outgoing Event " + eventName + " was filtered out.");
		}
		else {
			Log.i(LOG_TAG, "Outgoing Event " + eventName);
			sendEvent(ev);
		}
		return START_STICKY;
	}
}
