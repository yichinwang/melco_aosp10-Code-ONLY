/*
 *******************************************************************************
 *
 * SmmService.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Manages the DIL. An abstract implementation of the Android service.
 */

package com.redbend.app;

import java.io.*;
import java.util.*;

import android.os.*;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.text.TextUtils;
import androidx.legacy.content.WakefulBroadcastReceiver;

import java.lang.ref.WeakReference;

import android.annotation.TargetApi;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

@TargetApi(11)
abstract public class SmmService extends Service implements EventHandlerContext {

    public final String LOG_TAG = getClass().getSimpleName();

    /** extra asking to send event when starting the service */
    public static final String startServiceMsgExtra = "serviceStartMsg";
    public static final String startServiceFromSmmReceiveExtra = "startServiceFromSmmReceive";
    public static final String receivedEventExtra = "receivedEventExtra";
    public static final String returnFromBackground = "returnFromBackground";
    public static final String flowIdExtra = "flowId";
    public static final String deviceBooted = "deviceBooted";
    public static final String PREFS = "PREFERENCES";
    public static final String ALARM_TIME = "ALARM_TIME";

    /** application must be either in foreground or background,
     *  event can be handled in while the application is in foreground,
     *  background or both */
    protected static final int UI_MODE_BACKGROUND = 1;
    protected static final int UI_MODE_FOREGROUND = 2;
    protected static final int UI_MODE_BOTH_FG_AND_BG = UI_MODE_BACKGROUND | UI_MODE_FOREGROUND;

    /* messages used to pass data/events between the service and UI activities */
    static final int MSG_REGISTER_CLIENT = 1;
    static final int MSG_UNREGISTER_CLIENT = 2;
    static final int MSG_SEND_EVENT_TO_SM = 3;
    static final int MSG_START_ACTIVITY = 4;
    static final int MSG_SEND_EVENT_TO_UI = 5;
    static final int MSG_ACTIVITY_PAUSED = 6;
    static final int MSG_ACTIVITY_RESUMED = 7;
    static final int MSG_SET_TIMER = 8;
    static final int MSG_TIMER_EXPIRED = 9;
    static final int MSG_END_TASK = 10;
    static final int MSG_ACTIVITY_FINISHED = 11;
    static final int MSG_ACTIVITY_NEW_INTENT = 12;
    static final int MSG_CANCEL_NOTIFICATION = 13;

    /*
     * Default flow ID. Used in registerHandler().
     * The default flow has no GUI.
     *
     * When GUI is required, define a new flow for the handler.
     * Flow IDs should be defined in subclasses of this class.
     */
    protected static final int DEFAULT_FLOW = 1;

    private Hashtable<Integer,FlowManager> mFlows = new Hashtable<Integer,FlowManager>(2);
    private EventMultiplexer mEventMux;

    private IntentFilter mEventReceiverFilter;
    private ComponentName mSendToComponentName;
    private boolean mPrimaryUserInBackground;

    private SmmReceive mConfigurationChangedReceiver;
    private Handler mMainThreadHandler;

    /** If the next flow will be started in foreground */
    public void startFlowInForeground(int flowId) {
        FlowManager flow = mFlows.get(flowId);

        if (mPrimaryUserInBackground) {
            Log.i(LOG_TAG, "The Primary User is in background, don't need display.");
            return;
        }

        if (flow.isEmpty() && !flow.isForeground()) {
            flow.setForeground();
            Log.i(LOG_TAG, "Setting ui mode to foreground.");
        }
    }

    /** If the next flow will be started in background */
    public void startFlowInBackground(int flowId) {
        FlowManager flow = mFlows.get(flowId);

        if (flow.isEmpty() && !flow.isBackground()) {
            flow.setBackground();
            Log.i(LOG_TAG, "Setting ui mode to background.");
        } else {
            Log.d(LOG_TAG, "failed to set ui to background: flow.isEmpty=" +
                    flow.isEmpty() + " flow.isBackground=" + flow.isBackground());
        }
    }

    /**
     * Handler of incoming messages from clients.
     */
    private static class ActivityMsgHandler extends Handler {

        private final WeakReference<SmmService> mSmmService;
        private final static String LOG_TAG = "SmmService.ActivityMsgHandler";

        public ActivityMsgHandler(SmmService s) {
            mSmmService = new WeakReference<SmmService>(s);
        }

        @Override
        public void handleMessage(Message msg) {
            Messenger client = msg.replyTo;
            SmmService smmService = mSmmService.get();

            if (smmService == null) {
                return;
            }

            int flowId = (msg.what >> 8) & 0xff; // Mask for flow ID
            FlowManager flow = smmService.mFlows.get(flowId);

            switch (msg.what & 0xff) {
            case MSG_REGISTER_CLIENT:
                flow.add(client, (ComponentName)msg.obj);			
                FlowUtils.dLog(LOG_TAG, flowId, "Registering Activity #" + flow.size() + " client:" +
                        Integer.toHexString(client.hashCode()));

                if (flow.isBackground()) {
                    FlowUtils.dLog(LOG_TAG, flowId, "activity forced to return to foreground, removing the notification");
                    if (smmService.mPrimaryUserInBackground) {
                    	FlowUtils.dLog(LOG_TAG, flowId, "The Primary User is in background, don't need display.");
                    } else {
                        flow.setForeground();
                    }
                }
                smmService.unlockEventQueue();
                break;
            case MSG_SEND_EVENT_TO_SM:
                smmService.sendEvent((Event) msg.obj);
                break;
            case MSG_UNREGISTER_CLIENT:
                int index = flow.remove(client);

                FlowUtils.dLog(LOG_TAG, flowId, "Unregister Activity #" + (index+1) + " client:" +
                        Integer.toHexString(client.hashCode()));

                Boolean isStartingNewActivity = (Boolean) msg.obj;
                if (!isStartingNewActivity.booleanValue() || smmService.mFlows.size() != 1) {
                    // this is the regular flow
                    break;
                }
                if (flow.isBackground()) {
                    FlowUtils.dLog(LOG_TAG, flowId, "Requested to start a new activity while in background");
                    break;
                }
                FlowUtils.dLog(LOG_TAG, flowId, "Starting a new activity at the same time going to background");
                //$FALL-THROUGH$ continue with next case
            case MSG_ACTIVITY_PAUSED:
                FlowUtils.dLog(LOG_TAG, flowId, "activity paused, application goes to background");
                flow.setBackground();
                break;
            case MSG_CANCEL_NOTIFICATION:
                FlowUtils.dLog(LOG_TAG, flowId, "cancelling notification");
                flow.cancelNotification();
                break;
            case MSG_ACTIVITY_RESUMED:
                FlowUtils.dLog(LOG_TAG, flowId, "activity resumed, application returned to foreground");
                if (smmService.mPrimaryUserInBackground) {
                    Log.i(LOG_TAG, "The Primary User is in background, don't need display.");
                } else {
                    Log.i(LOG_TAG, "The Primary User is in foreground, don't need display.");
                    flow.setForeground();
                }
                break;
            case MSG_SET_TIMER:
                smmService.setTimer((Long)msg.obj);
                break;
            case MSG_TIMER_EXPIRED:
                /* XXX the service shouldn't implement logic that sends events */
                /* XXX the timer event shouldn't contain any variable */
                FlowUtils.dLog(LOG_TAG, flowId, "timer expired, sending event");
                break;
            case MSG_ACTIVITY_FINISHED:
                boolean finishingOnStop = (Boolean)msg.obj;
                /* The activity informed us that it has finished, so we cannot
                 * send any more events to it */
                flow.remove(client);
                flow.reset(finishingOnStop);

                /* reset the foreground/background configuration of the task */
                if (!finishingOnStop) {
                    if (smmService.mPrimaryUserInBackground) {
                    	FlowUtils.dLog(LOG_TAG, flowId, "The Primary User is in background, don't need display.");
                    } else {
                        flow.setForeground();
                    }
                }

                FlowUtils.dLog(LOG_TAG, flowId, "Activity has finished, clear the flow data, client:" +
                        Integer.toHexString(client.hashCode()));
                flow.removeRoot(client);
                break;
            default:
                super.handleMessage(msg);
                break;
            }
        }
    }

    class CancelTimerHandler extends EventHandler {
        public CancelTimerHandler(Context ctx) {
            super(ctx);
        }

        @Override
        protected void genericHandler(Event ev) {
            ((SmmService)ctx).cancelTimer();
        }
    }

	/**
	 * Runnable wrapper around {@link FlowManager} event handling.
	 * Used to executed event handling logic on main application thread.
	 */
	class FlowManagerHandleRunnable implements Runnable {
		SmmService smmService;
		EventHandler handler;
		Event ev;
		int flowId;
		int uiMode;

		FlowManagerHandleRunnable(SmmService smmService, EventHandler handler,
				Event ev, int flowId, int uiMode) {
			this.smmService = smmService;
			this.handler = handler;
			this.ev = ev;
			this.flowId = flowId;
			this.uiMode = uiMode;
		}

		@Override
		public void run() {
			Log.v(LOG_TAG, "+FlowManagerHandleRunnable");
			FlowManager flow = mFlows.get(flowId);
			if (flow != null && ev != null) {
				Log.v(LOG_TAG, "Handling event: " + ev.getName());
				flow.handle(handler, ev, uiMode);
				if (!flow.isStarting()) {
					Log.v(LOG_TAG, "Main thread post event: not waiting for Activity, " +
							"unblocking event queue.");
					smmService.unlockEventQueue();
				}
			} else {
				Log.e(LOG_TAG, "Cannot handle: no event or unknown flow.");
			}
			Log.v(LOG_TAG, "-FlowManagerHandleRunnable");
		}
	}

	private void unlockEventQueue() {
		mEventMux.setEventQueueBlocked(false);
	}

    /** this method is called through the SM and Event Multiplexer, the SM
     * logic implements UI events posting through the SM exec thread, which
     * means they are synchronized
     * Called from EventMultiplexer thread
     */
    public void exec(EventHandler handler, Event ev, int flowId, int uiMode) {
        Log.v(LOG_TAG, "Executing queued event - posting callback on UI thread.");
        mEventMux.setEventQueueBlocked(true);

        FlowManagerHandleRunnable mFlowManagerHandleRunnable =
                new FlowManagerHandleRunnable(this, handler, ev, flowId, uiMode);
        mMainThreadHandler.post(mFlowManagerHandleRunnable);
    }

    private final Handler mHandler = new ActivityMsgHandler(this);

    /**
     * Target we publish for clients to send messages to IncomingHandler.
     */
    private final Messenger mMessenger = new Messenger(mHandler);

    /** method called on UI event receive */
    protected void recvEvent(Event ev) {
        Log.d(LOG_TAG, "Received event " + ev.getName());
        mEventMux.handleEvent(ev);
    }

    /** used to send events to SMM */
    abstract public void sendEvent(Event ev);

    /** register a handler to event from the SMM */
    protected void registerHandler(int flowId, Event ev, int uiMode, EventHandler h) {
    	if (!mFlows.containsKey(flowId)) {
            mFlows.put(flowId, new FlowManager(flowId, this, mMessenger));
        }

        mEventMux.addEventHandler(flowId, ev, uiMode, h);
       	mEventReceiverFilter.addAction(Event.intentActionPrefix + ev.getName());
    }

    /** Unregister all handler to event from the SMM */
    protected void unRegisterEventAllHandler(Event ev)  {
    	mEventMux.removeEventHandler(ev);
    }

    /** Unregister special handler to event from the SMM */
    protected void unRegisterEventHandler(int flowId, Event ev, int uiMode, EventHandler h) {
        mEventMux.removeEventHandler(flowId, ev, uiMode, h);
    }

    protected final void setBackgroundNotification(int flowId, int icon,
            int titleId, int textId) {
        FlowManager flow = mFlows.get(flowId);

        flow.setBackgroundNotif(this, icon, titleId, textId);
    }

    public void setPrimaryUserInBackground(int flowId, boolean inBackground) {
        Log.i(LOG_TAG,  "setPrimaryUserInBackground(" + inBackground + ")");
        mPrimaryUserInBackground = inBackground;
        if (mPrimaryUserInBackground) {
            FlowManager flow = mFlows.get(flowId);
            flow.setBackground();
        }
    }

    private void reloadNotifications() {
        for (FlowManager flowManager : mFlows.values()) {
            flowManager.reloadNotifications();
        }
    }

    private void initConfigurationChangedReceiver() {
        mConfigurationChangedReceiver = new SmmReceive() {
            private String mCurrentLanguageCode = Locale.getDefault().toString();

            @Override
            public void onReceive(Context context, Intent intent) {
                Log.d(LOG_TAG, "Configuration changed, current language: " + mCurrentLanguageCode);
                if (intent != null && Intent.ACTION_CONFIGURATION_CHANGED.equals(intent.getAction())) {
                    if (!TextUtils.isEmpty(mCurrentLanguageCode)) {
                        if (!mCurrentLanguageCode.equals(Locale.getDefault().toString())) {
                            mCurrentLanguageCode = Locale.getDefault().toString();
                            Log.d(LOG_TAG, "Language changed, new language: " + mCurrentLanguageCode + " , update pending notification");
                            //recreate notification
                            reloadNotifications();
                        }
                    } else {
                        mCurrentLanguageCode = Locale.getDefault().toString();
                    }
                }
            }
        };
        registerReceiver(mConfigurationChangedReceiver, new IntentFilter(Intent.ACTION_CONFIGURATION_CHANGED));
    }

    @Override
    public void onCreate() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "EventMultiplexer WakeLock");

        mEventMux = new EventMultiplexer(this, wl);
        mMainThreadHandler = new Handler(this.getMainLooper());

        /* XXX no handlers should be defined on this level, in the future,
         * the timers will be handled exclusively by the SM Manager
         * 1 stands for the default flow */
        if (mEventReceiverFilter != null) {
        	registerHandler(DEFAULT_FLOW, new Event("DMA_MSG_INT_CANCEL_TIMER"),
                UI_MODE_BOTH_FG_AND_BG, new CancelTimerHandler(this));
        }
        mPrimaryUserInBackground = false;

        initConfigurationChangedReceiver();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mEventMux.destroy();
        if (mConfigurationChangedReceiver != null) {
            unregisterReceiver(mConfigurationChangedReceiver);
        }
    }

    protected void defineIntentReceiver(String receiverPkgName, String receiverClassName, String componentPkgName) {
        Log.i(LOG_TAG, "Service has Intent receiver. Component name is: Pkg = " + componentPkgName + ", class = " + getClass().getName());
        mEventReceiverFilter = new IntentFilter();


        Log.d(LOG_TAG, "Component to send to from Pkg " + componentPkgName + " to pkg "+ receiverPkgName + " class " + receiverClassName);
        String fullClassName = new String (receiverPkgName + "." + receiverClassName);
        Log.d(LOG_TAG, "FullClassName is: " + fullClassName);
        mSendToComponentName = new ComponentName(componentPkgName, fullClassName);
        Log.d(LOG_TAG, "ComponentName is " + mSendToComponentName.toString());
    }

    protected void sendIntentEvent(Event ev) {
        Log.d(LOG_TAG, "SmmService Transmitting event: " + ev.getName());
        Intent intent = ev.createIntent();
        Log.d(LOG_TAG, "starting service: " + mSendToComponentName.toString());
        intent.setComponent(mSendToComponentName);
        startService(intent);
    }

    private void restoreAlarm() {
        // check pending alarm after reboot
        if (!getSharedPreferences(PREFS, 0).contains(ALARM_TIME)) {
            return;
        }

        long alarmTime = getSharedPreferences(PREFS, 0).getLong(ALARM_TIME, 0);
        setTimer(alarmTime);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if(intent == null){
            return START_STICKY;
        }

        byte receivedEvent[] = intent.getByteArrayExtra(receivedEventExtra);
        Event eventRec = null;
        if (receivedEvent != null) {
            try {
            	eventRec = new Event(receivedEvent);
            	// filter events- get only events that exist in filter 
            	if (!mEventReceiverFilter.hasAction(Event.intentActionPrefix + eventRec.getName())) 
            	{
            		Log.i(LOG_TAG, "event " + eventRec.getName() + " not exist in filter- event ignored");
            	}
            	 else
            	{
            		recvEvent(eventRec);
            		WakefulBroadcastReceiver.completeWakefulIntent(intent);
            	}
            } catch (IOException e) {
                Log.i(LOG_TAG, "Error receiving an event, " + e.getMessage());
            }
            return START_STICKY;
        }
        
        int flowId = intent.getIntExtra(flowIdExtra, 0);
        FlowUtils.dLog(LOG_TAG, flowId, "Received start id " + startId + ": " + intent);
        boolean startedFromSmmReceive = intent.getBooleanExtra(startServiceFromSmmReceiveExtra, false); 
        
        Event event = null;
        try {
        	byte eventExtra[] = intent.getByteArrayExtra(startServiceMsgExtra);
            if (eventExtra != null)
            {
                event = new Event(eventExtra);
                if (mFlows.get(flowId) != null)				
                {					
                    FlowUtils.dLog(LOG_TAG, flowId, "uiMode " + mFlows.get(flowId).getUiMode());					
                    if (flowId != 0 && "D2B_SESS_INITIATOR_USER_SCOMO".equals(event.getName())) 
                    {						
                         if( mFlows.get(flowId).isForeground() == true )
                         {							
                               Log.i(LOG_TAG, "onStart: initiate by Application or User, change ui mode to background");	
                               mFlows.get(flowId).changeUiMode(UI_MODE_BACKGROUND);						
                         }					
                     }
                    else if (flowId != 0 && "D2B_CLIENT_STARTED".equals(event.getName())) 
                    {						
                    	if( mFlows.get(flowId).isForeground() == false )
                    	{							
                    		Log.i(LOG_TAG, "launched application, change ui mode to foreground");	
                    		mFlows.get(flowId).changeUiMode(UI_MODE_FOREGROUND);						
                    	}					
                    } else {
                        Log.i(LOG_TAG, "not handled flowId");
                    }
                }
            }
        } catch (IOException error) {
            error.printStackTrace();
        }

        /* When the service is stared with flowId, this means an application
         * requested to start a flow */
        if (flowId != 0) {
            FlowManager flow = mFlows.get(flowId);

            if (intent.getBooleanExtra(returnFromBackground, false)) {
                Log.i(LOG_TAG, "onStart: Application requested to return to foreground");
                flow.returnToForeground();
                if (event != null) {
                    sendEvent(event);
                }
            }
            /* if the flow is already executed and showing something, then just restore
             * to foreground, otherwise, send the provided initial event */
            else if (flow.isEmpty()) {
                Log.i(LOG_TAG, "onStart: User started the application, sending an initial event");
                flow.changeUiMode(UI_MODE_FOREGROUND);
                if (event != null) {
                    sendEvent(event);
                } else {
                    FlowUtils.dLog(LOG_TAG, flowId, "ERROR: Tried to start a flow without an initial event");
                }
            }
            else {
                Log.i(LOG_TAG, "onStartCommand: User started an active application, request to return to foreground");
                flow.returnToForeground();
            }
        } else if (event != null) {
            // if no flowId is provided then unconditionally send the event
            Log.d("SMM", "Sending event " + event.getName());
            sendEvent(event);
        } else {
            Log.d("SMM", "flowId = 0 amd event = null");
        }

        if (intent.getBooleanExtra(deviceBooted, false)) {
            restoreAlarm();
        }

        if (startedFromSmmReceive) {
            WakefulBroadcastReceiver.completeWakefulIntent(intent);
        }

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mMessenger.getBinder();
    }

    private void setTimer(long alarmTime) {
        long delay = alarmTime - System.currentTimeMillis();

        Log.d(LOG_TAG, "setting delayed message after "+ delay/1000 + " s");

        if (delay > 0) {
            mHandler.sendEmptyMessageDelayed(MSG_TIMER_EXPIRED, delay);
        } else {
            mHandler.sendEmptyMessage(MSG_TIMER_EXPIRED);
        }

        // saves the alarm time to preferences
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, 0).edit();
        editor.putLong(ALARM_TIME, alarmTime);
        editor.commit();
    }

    /** Cancel the timer. Used by SM Handler, when the SM goes to another state,
     * while in deferred state */
    private void cancelTimer() {
        Log.d(LOG_TAG, "removed delayed timer messages");
        mHandler.removeMessages(MSG_TIMER_EXPIRED);

        // removes the alarm from preferences
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, 0).edit();
        editor.remove(ALARM_TIME);
        editor.commit();
    }


    /** Send a finish request to the top activity.
     *  Intended to be called from an event handler */
    public void requestFinishFlow(int flowId, boolean noTransition) {
        FlowManager flow = mFlows.get(flowId);

        if (flow == null) {
            Log.e(LOG_TAG, "Requested to finish flow on invalid flow " + flowId);
            return;
        }
        flow.requestFinishFlow(noTransition);
    }

    public void finishAllFlows(boolean noTransition)
    {
        if (mFlows.isEmpty()) {
            return;
        }
        for (FlowManager flow : mFlows.values()) {
            if (flow != null && flow.isEmpty() == false) {
                flow.requestFinishFlow(noTransition);
            }
        }
    }

    protected boolean isFlowInForeground(int flowId)
    {
        if (mFlows.get(flowId) != null) {
            return mFlows.get(flowId).isForeground();
        }
        return false;
    }

    /**
     * Get a flag indicating whether a permission was granted.
     *
     * @param permName permission name
     * @return true if the permission was granted, false otherwise
     *
     */
    public static boolean isPermissionGranted(String permName, Context inContext) {
        PackageManager pm = inContext.getPackageManager();
        boolean isGranted = (pm.checkPermission(permName,
                inContext.getPackageName()) == PackageManager.PERMISSION_GRANTED);

        return isGranted;
    }
}
