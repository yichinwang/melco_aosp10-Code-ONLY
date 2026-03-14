/*
 *******************************************************************************
 *
 * FlowManager.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Logic of a flow: a flow is a set of event handlers that belong to the same
 * task. SmmService uses the FlowManager logic.
 */

package com.redbend.app;

import java.util.EmptyStackException;
import java.util.NoSuchElementException;
import java.util.Stack;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class FlowManager {
	private Stack<Messenger> clients = new Stack<Messenger>();

	// notification icon id start offset
	private static final int BACKGROUND_NOTIF_ID = 100;
	private static final int REQUEST_ID_OFFSET = 100;

	private final String LOG_TAG = getClass().getSimpleName(); 

	private final int m_flowId;

	/** Variable that keeps whether there's an activity in the process of
	 *  being started. We are making sure that the next UI event's handling
	 *  is done only once the previous UI event successfully started the 
	 *  activity it requested to start */
	private boolean startingActivity = false;

	/** Indicates that inactive intent is waiting for activity witch is currently being started. */
	private boolean handleInactiveIntentOnAdd = false;

	/** Keeping the last component name, to detect whether the next intent is
	 * destined for the same component. */ 
	private ComponentName lastComponent;

	private NotificationBuilder backgroundNotif;

	private int uiMode = SmmService.UI_MODE_BACKGROUND;

	private ComponentName rootComponentName;

	private Intent inactiveIntent, lastIntent;
	private NotificationBuilder inactiveNotification;
	private boolean keepNotificationInForeground;
	
	private NotificationManager notificationManager;
	private ActivityManager activityManager;
	private final Messenger mMessenger;
	private Context ctx;

	public FlowManager(int m_flowId, Context ctx, Messenger mMessenger) {
		this.m_flowId = m_flowId;
		this.ctx = ctx;
		this.mMessenger = mMessenger;
		
		notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
		activityManager = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
		keepNotificationInForeground = false;
	}

	public int getFlowId() {
		return m_flowId;
	}

	public boolean isForeground() {
		return uiMode == SmmService.UI_MODE_FOREGROUND;
	}

	public boolean isBackground() {
		return uiMode == SmmService.UI_MODE_BACKGROUND;
	}

	public void changeUiMode(int mode) {		
		FlowUtils.dLog(LOG_TAG, m_flowId, "Chang UI mode to " + mode);
		uiMode = mode;	
	}

	public void setForeground() {
		uiMode = SmmService.UI_MODE_FOREGROUND;
		execInactiveIntent();
		if (!keepNotificationInForeground) {
			notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);
		}
	}

	@SuppressLint("NewApi")
	public void setBackground() {
		uiMode = SmmService.UI_MODE_BACKGROUND;
		execInactiveIntent();
		displayPendingNotification();
	}

	@SuppressLint("NewApi")
	public void cancelNotification() {
		FlowUtils.dLog(LOG_TAG, m_flowId, "+cancelNotification");
		backgroundNotif = null;
		inactiveNotification = null;
		notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);
	}

	private void displayPendingNotification() {
		FlowUtils.dLog(LOG_TAG, m_flowId, "+displayPendingNotification");
		if (!isEmpty() && backgroundNotif != null && inactiveNotification == null) {
			notificationManager.notify(BACKGROUND_NOTIF_ID + m_flowId, getNotification(backgroundNotif));
		} else if (inactiveNotification != null) {
			notificationManager.notify(BACKGROUND_NOTIF_ID + m_flowId, getNotification(inactiveNotification));
		} else {
			Log.d(LOG_TAG, "Not handled displayPendingNotification condition");
		}
	}

	public void reloadNotifications() {
		if (isBackground() || keepNotificationInForeground) {
			//reload
			notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);
			displayPendingNotification();
		}
	}

	public int getUiMode() {
		return uiMode;
	}

	public final static PendingIntent getReturnToFgIntent(Context serviceCtx, int m_flowId) {
		return PendingIntent.getService(serviceCtx, REQUEST_ID_OFFSET + m_flowId,
			new Intent(serviceCtx, serviceCtx.getClass())
			.putExtra(SmmService.returnFromBackground, true)
			.putExtra(SmmService.flowIdExtra, m_flowId),
			PendingIntent.FLAG_UPDATE_CURRENT);
	}

	public void setBackgroundNotif(Context ctx, int icon, int backgroundTitleId, int backgroundTextId) {
		backgroundNotif = NotificationBuilder.getInstance(ctx);
		backgroundNotif.setTickerId(backgroundTextId)
			.setContentTitleId(backgroundTitleId)
			.setContentTextId(backgroundTextId)
			.setSmallIcon(icon)
			.setOngoing(true)
			.setContentIntent(getReturnToFgIntent(ctx, m_flowId));
	}

	@SuppressWarnings("deprecation")
	@SuppressLint("NewApi")
	private static Notification getNotification(Notification.Builder notification) {
		if (notification != null){
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
				return notification.build();
			}
			return notification.getNotification();
		}
		return null;
	}

	public int add(Messenger m, ComponentName component) {
		Log.d(LOG_TAG, "Registering messenger for component=" + component.flattenToString() + ", pending execution of inactive intent=" + handleInactiveIntentOnAdd);
		clients.push(m);
		// if a client was added then we finish starting a new activity
		started();

		int size = size();

		/* if this is the start of a new task, remove the old notification */
		if (size == 1) {
			notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);

			/* The root component is usually saved when a new activity in a new
			 * task is launched. But sometimes the activity is being launched
			 * from outside the FlowManager, for example after a crash, Android
			 * relaunches the last visible activity. In this case the FlowManager
			 * misses the point where it should save the root activity. This call
			 * to setRootComponentName is intended to handle such a case. */
			setRootComponentName(component);
		}

		// If processing of inactive intent was started during activity startup we must finish it here.
		if (handleInactiveIntentOnAdd && inactiveIntent != null) {
			Log.v(LOG_TAG, "Handling pending inactive intent.");
			handleInactiveIntentOnAdd = false;
			handleActivity(inactiveIntent);
			inactiveIntent = null;
		}

		return size;
	}

	public int remove(Messenger m) {
		int i = clients.indexOf(m);

		if (i == -1) {
			return -1;
		}

		clients.remove(i);
		return i;
	}

	/** returns true if the provided intent is destined for the same component */
	public boolean compareAndSetLastComponent(Intent i) {
		ComponentName comp = lastComponent, newComp = i.getComponent();

		lastComponent = newComp;
		return comp != null && comp.compareTo(newComp) == 0;
	}

	public boolean isSameComponent(Intent i) {

		return lastComponent != null && lastComponent.compareTo(i.getComponent()) == 0;
	}

	public void reset(boolean keepIntent) {
		lastComponent = null;
		rootComponentName = null;		
		
		if (!keepIntent) {
			inactiveIntent = null;
			lastIntent = null;
			inactiveNotification = null;

			/* if there is some notification that isn't a generic one,
			 * then don't cancel it when finishing the task */
			keepNotificationInForeground = backgroundNotif == null;
		}
		else {
			Log.d(LOG_TAG, "Service informed of reset with request to keep the Intent");
			if (inactiveIntent == null) {
				Log.d(LOG_TAG, "No inactive intent was found when stopping the task, keep the last intent");
				inactiveIntent = lastIntent;
			}
			lastIntent = null;
		}
			
	}

	private Messenger get() {
		return clients.peek();
	}

	public void starting() {
		startingActivity = true;
	}

	public void started() {
		startingActivity = false;
	}

	public boolean isStarting() {
		return startingActivity;
	}

	public int size() {
		return clients.size();
	}

	public boolean isEmpty() {
		return clients.empty();
	}

	private Messenger getRoot() {
		try {
			return clients.firstElement();
		} catch (NoSuchElementException e) {
			return null;
		}
	}

	public void setRootComponentName(ComponentName root) {
		rootComponentName = root;
		lastComponent = root;
	}

	public ComponentName getRootComponentName() {
		return rootComponentName;
	}
	
	private void sendMsg(Messenger client, Message msg)
	{
		try {
			msg.replyTo = mMessenger;
			client.send(msg);
		} catch (RemoteException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private void sendMsg(Messenger client, int what)
	{
		sendMsg(client, Message.obtain(null, what));
	}

	private void sendMsg(Messenger client, int what, Object obj)
	{
		sendMsg(client, Message.obtain(null, what, obj));
	}

	private void handleActivity(Intent i)
	{
		lastIntent = i;

		/* we assume that the activity to be started extends DilActivity Class */
		i.putExtra(DilActivity.serviceName, ctx.getClass().getName());
		i.putExtra(SmmService.flowIdExtra, m_flowId);

		/* make sure that the called Activity inherits DilActivity, this is
		 * needed for synchronizing the actual Activity start, the Activity
		 * to be started should bind to this service and send
		 * MSG_REGISTER_CLIENT message */

		/* Here we're trying to get the top activity - In the past we first checked
		 * if isEmpty() - if the activity stack was empty (which could happen and it
		 * was normal), we had to start an activity to send the message to. If not,
		 * we called get() for the top activity. Sometimes due to race condition,
		 * isEmpty() returned false but by the time we called get() the stack was
		 * already empty and then we crashed. That's why we first call get(), which
		 * now throws an exception, and if the stack is empty we'll catch the
		 * exception and do what needed to be done in the case of isEmpty(). */
		Messenger client = null;
		try
		{
			/* the top activity messenger is used for requesting to start the next 
			 * activity or forwarding the next event to the top activity */
			client = get();
		}
		catch (EmptyStackException e)
		{
			/* if there's no activity, start a new task, the root activity is used
			 * when going to background and returning, all the next activities have 
			 * the flag FLAG_ACTIVITY_PREVIOUS_IS_TOP, which means they will be closed
			 * when starting the next activity */
			Intent root = i;

			FlowUtils.dLog(LOG_TAG, m_flowId, "No Root Activity, starting the root activity in a new task");
			root.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			root.addFlags(Intent.FLAG_ACTIVITY_NO_USER_ACTION);
			root.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);

			setRootComponentName(root.getComponent());
			starting();
			ctx.startActivity(root);
			return;
		}

		FlowUtils.dLog(LOG_TAG, m_flowId, "Sending new Intent Using Activity #" + size());

		/* checking whether the new event is destined for the same
		 * activity */
		if (compareAndSetLastComponent(i))
		{
			FlowUtils.dLog(LOG_TAG, m_flowId, "Sending event to the last activity " + i.getComponent().getClassName());
			sendMsg(client, SmmService.MSG_SEND_EVENT_TO_UI, i);
		}
		else /* starting a new activity */
		{
			/* XXX when the intent is sent through an activity that is in
			 * the background the new activity won't be started immediately,
			 * which means no further UI events will be handled, because of
			 * the starting activity sync mechanism,
			 * {@link #waitForActivity()} will block till the new activity
			 * is actually started and it's messenger is registered */
			i.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
			FlowUtils.dLog(LOG_TAG, m_flowId, "Starting a new activity " + i.getComponent().getClassName());
			starting();
			sendMsg(client, SmmService.MSG_START_ACTIVITY, i);
		}
		if (isBackground()) {
			/* starting the activity while we are already at background, so
			 * return to foreground */
			FlowUtils.dLog(LOG_TAG, m_flowId, "returning to foreground, in order to display the new activity");
			returnToForeground();
		}
	}

	@SuppressLint("NewApi")
	public void handle(EventHandler handler, Event ev, int ui) {
		FlowUtils.dLog(LOG_TAG, m_flowId, "+handle event " + ev.getName());
		try {
			handler.handle(ev, getFlowId());
		} catch (EventHandler.CancelNotif e) {
			notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);
			return;
		}
		
		if (handler.hasActivity()) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "handle::handler.hasActivity(), ui:"+ui + " getUiMode():" + getUiMode());
			Intent i = handler.getIntent();
			
			if ((ui & getUiMode()) == 0) {
				FlowUtils.dLog(LOG_TAG, m_flowId,
					MelcoPL.format("New intent for a background task, ui: %d uiMode: %d, isSameComp: %b",
					ui, getUiMode(), isSameComponent(i)));

				inactiveIntent = i;
				
				/* if there's running activity, inform it, that there's
				 * new intent that will be send once the ui mode will change */
				if (!isEmpty() && !isSameComponent(i)) {
					FlowUtils.dLog(LOG_TAG, m_flowId, "Informing the top activity of a new intent");
					sendMsg(get(), SmmService.MSG_ACTIVITY_NEW_INTENT);
				}
				else {
					FlowUtils.dLog(LOG_TAG, m_flowId, "Saving the intent for the background activity");
				}
			}
			else {
				if (isSameComponent(i)) {
					/* Sends also the event in case of top background activity, that receives
					 * a new event. This also supports the bizarre case of background activity,
					 * that was changed to other activity, but later in the flow re-displayed
					 * the first one, while the activity stays in the background */
					FlowUtils.dLog(LOG_TAG, m_flowId, "forwarding a new event to the activity that's in the background");
				}
				if ((ui & getUiMode()) != 0) {
					handleActivity(i);
				}
				inactiveIntent = null;
			}
		}
		else if (handler.hasNotification()) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "handle::handler.hasNotification(), ui:"+ui + " getUiMode():" + getUiMode());
			NotificationBuilder n = handler.getNotification();
			
			inactiveNotification = n;
			keepNotificationInForeground = (ui & SmmService.UI_MODE_FOREGROUND) != 0;
			if (n != null && (ui & getUiMode()) != 0)
			{
				Notification notif = getNotification(n);
				notificationManager.notify(BACKGROUND_NOTIF_ID + m_flowId, notif);
			}
		} else {
			FlowUtils.dLog(LOG_TAG, m_flowId, "-handle event " + ev.getName());
		}
		FlowUtils.dLog(LOG_TAG, m_flowId, "-handle event " + ev.getName());
	}

	private void execInactiveIntent() {
		if (inactiveIntent != null) {
			if (isStarting()) {
				handleInactiveIntentOnAdd = true;
			} else {
				handleInactiveIntentOnAdd = false;
				handleActivity(inactiveIntent);
				inactiveIntent = null;
			}
		}
	}

	public void returnToForeground()
	{
		/* setting "new task" even we didn't intent to start a new task,
		 * but to return to the "active" task */
		if (!isBackground()) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "ERROR: The flow isn't currently in background");
			return;
		}

		ComponentName topActivity = null;
		for (ActivityManager.RunningTaskInfo i :  activityManager.getRunningTasks(1024)) {
			Log.d(LOG_TAG, "Found running task=" + i.baseActivity.flattenToShortString() + 
					", Top activity=" + i.topActivity.flattenToShortString() + 
					", taskId=" + i.id);
			if (ctx.getPackageName().equals(i.topActivity.getPackageName())) {
				topActivity = i.topActivity;
			}
		}
		
		ComponentName cn = getRootComponentName();
		
		if (cn == null || (isEmpty() && inactiveIntent != null)) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "No task running for the current flow");
			setForeground();
			return;
		}
		if (topActivity != null && !cn.equals(topActivity) && topActivity.equals(lastComponent)) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "Reload the top activity from task stack");
			cn = topActivity;
		}
		
		Intent root = new Intent();

		root.putExtra(DilActivity.serviceName, ctx.getClass().getName());
		root.putExtra(SmmService.flowIdExtra, m_flowId);

		/* Android sometimes launches our supposedly background activity by calling
		 * its onCreate instead of onResume. This usually happens when the user
		 * declines permissions and our app is being killed. In this scenario we need
		 * to pass the event again to setActiveView in DilActivity so it can recreate
		 * the UI. */
		if (lastIntent != null) {
	        root.putExtra(DilActivity.eventMsg,
				lastIntent.getByteArrayExtra(DilActivity.eventMsg));
		}

		root.setComponent(cn);
		FlowUtils.dLog(LOG_TAG, getFlowId(), "The application returns to foreground, " + cn.flattenToShortString());
		root.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		ctx.startActivity(root);
	}

	public void removeRoot(Messenger client) {
		/* we want to make sure that while the root activity is shutting
		 * down no other intent will be forwarded (to be displayed) to it */
		Messenger root = getRoot();

		// if the activity was a single one, then it was the root
		if (root == null || root == client) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "No \"root\" activity, when finishing the task");
		    uiMode = SmmService.UI_MODE_BACKGROUND;
			return;
		}
		remove(root);

		FlowUtils.dLog(LOG_TAG, m_flowId, "Activity has finished, closing also the task root");
		sendMsg(root, SmmService.MSG_END_TASK, Boolean.TRUE); 
	}

	public void requestFinishFlow(boolean noTransition) {
		FlowUtils.dLog(LOG_TAG, m_flowId, "Request to finish the flow, dismiss notification");
		notificationManager.cancel(BACKGROUND_NOTIF_ID + m_flowId);
		try {
			sendMsg(get(), SmmService.MSG_END_TASK, Boolean.valueOf(noTransition));
		}
		catch (EmptyStackException e) {
			FlowUtils.dLog(LOG_TAG, m_flowId, "Tried to finish a flow without an activity");
		}
	}
}
