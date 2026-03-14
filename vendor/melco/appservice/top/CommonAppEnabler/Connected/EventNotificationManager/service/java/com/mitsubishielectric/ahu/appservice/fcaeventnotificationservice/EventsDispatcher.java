/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static java.util.AbstractMap.SimpleImmutableEntry;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public final class EventsDispatcher {

    // period of events broadcasting in ms
    public static final int DELAY_OF_EVENT_BROADCASTING = 50;

    // default hashcode for events' identification
    private static final int DEFAULT_HASHCODE = 0;

    /**
     * The main purpose of this map is to simplify access to event's subscribers.
     * Key of the map is eventName (see public constants above)
     * Value is all event's subscribers, stored in the Set of SimpleImmutableEntries
     * (pair packageName-className).
     *
     * Scheme of the map is shown below.
     * {eventName1 : [(p1 - c1), (p2 - c2)]}, {eventName2 : [(p1 - c1)]}, {eventName3 : []]}
     * {key : value} - map entry
     * [] - set
     * (key - value) - entry
     * p, c - packageName, className
     */
    private final Map<String,Set<SimpleImmutableEntry<String,String>>>
            mEventsSubscriptions = new ConcurrentHashMap<>();

    private final Queue<IEventBroadcastCommand> mEventsQueue = new ConcurrentLinkedQueue<>();

    private static ScheduledExecutorService mEventsExecutionThreadPool = null;

    // Early Loading Singletone
    private final static EventsDispatcher INSTANCE = new EventsDispatcher();

    public static EventsDispatcher getInstance() {
        return INSTANCE;
    }

    private EventsDispatcher() {
        // Initialization of Sets in map with events subscribers
        mEventsSubscriptions.put(FirmwareEventsManager.TUTORIAL_REQUEST,
                ConcurrentHashMap.newKeySet());
        mEventsSubscriptions.put(FirmwareEventsManager.CPA_NEW_LOGIN,
                ConcurrentHashMap.newKeySet());
        mEventsSubscriptions.put(FirmwareEventsManager.CPA_EDIT_LOGIN,
                ConcurrentHashMap.newKeySet());
        mEventsSubscriptions.put(FirmwareEventsManager.TOUCH_EVENT,
                ConcurrentHashMap.newKeySet());
        mEventsSubscriptions.put(FirmwareEventsManager.KEY_EVENT,
                ConcurrentHashMap.newKeySet());
        mEventsSubscriptions.put(FirmwareEventsManager.SCREEN_EVENT,
                ConcurrentHashMap.newKeySet());
    }

    private Context mServiceContext = null;

    /**
     * Set service Context  that is used for starting another activity (tutorials app) from
     * EventsDispatcher and starts event exucution timer
     * @param context cannot be null (app is simply crashed when context is null)
     */
    public void initialize(@NonNull Context context) {
        mServiceContext = context;

        // Create new thread pool with one worker thread to execute intents from the queue
        mEventsExecutionThreadPool = Executors.newSingleThreadScheduledExecutor();
        mEventsExecutionThreadPool.scheduleAtFixedRate(mEventsExecutionRunnable,
                DELAY_OF_EVENT_BROADCASTING, DELAY_OF_EVENT_BROADCASTING, TimeUnit.MILLISECONDS);
    }

    /**
     * Stop the event execution timer
     */
    public void terminate() {
        if (mEventsExecutionThreadPool != null && !mEventsExecutionThreadPool.isShutdown()) {
            mEventsExecutionThreadPool.shutdown();
        }
    }

    public void addAppToSubscribers(@NonNull String eventName,
            @NonNull String packageName,
            @NonNull String className) {

        if (!checkEventExistence(eventName)) {
            return;
        }

        mEventsSubscriptions.get(eventName)
                .add(new SimpleImmutableEntry(packageName, className));

        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SUBSCRIBERS_OBTAINED,
                eventName + " / " + packageName + ":" + className);
    }

    public void removeAppFromSubscribers(String packageName) {
        mEventsSubscriptions.values().stream()
                .forEach(e -> e.removeIf(pair -> pair.getKey().equals(packageName)));

        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SUBSCRIBERS_REMOVED, packageName);
    }

    private boolean checkEventExistence(String eventName) {
        boolean res = true;

        if (!mEventsSubscriptions.containsKey(eventName)) {
            MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_EVENT_UNKNOWN, eventName);
            res = false;
        }
        return res;
    }

    // 'Command' pattern
    interface IEventBroadcastCommand {
        public void execute();
        public String getAssociatedEventName();
    }

    private final class EventBroadcastCommand implements IEventBroadcastCommand {
        Intent mIntent = null;
        /**
         * Default hashcode value will be used for events TUTORIAL_REQUEST, CPA_NEW_LOGIN,
         * CPA_EDIT_LOGIN because they are don't imply any extra data (bundle is null) and don't
         * need additional identification.
         */
        int mBundleHashCode = DEFAULT_HASHCODE;
        private String mAssociatedEventName = null;

        public EventBroadcastCommand(@NonNull Intent intent, @NonNull int hash,
                @NonNull String eventName) {
            mIntent = intent;
            mBundleHashCode = hash;
            mAssociatedEventName = eventName;
        }

        public void execute() {
            mServiceContext.sendBroadcast(mIntent);
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_SENT_BROADCAST, mBundleHashCode);
        }

        public String getAssociatedEventName() {
            return mAssociatedEventName;
        }
    }

    private final Runnable mEventsExecutionRunnable = () -> {
        if(!mEventsQueue.isEmpty() && !SystemLoadMonitor.getInstance().isSystemLoadHigh()) {
            mEventsQueue.poll().execute();
        }
    };

    /**
     * Send broadcast intent with optional data to all event's subscribers
     * @param eventName
     * @param bundle extra data, should be null if not used
     */
    public void sendBroadcast(@NonNull String eventName, @Nullable Bundle bundle) {
        if (!checkEventExistence(eventName)) {
            return;
        }

        if (!FirmwareEventsManager.getInstance().isEventActive(eventName)) {
            MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_EVENT_DEACTIVATED, eventName);
            return;
        }

        for (SimpleImmutableEntry<String,String> entry : mEventsSubscriptions.get(eventName)) {
            String packageName = entry.getKey();
            String className = entry.getValue();
            int bundleHash = DEFAULT_HASHCODE;
            Intent broadcastIntent = new Intent();
            broadcastIntent.setClassName(packageName, className);
            if (bundle != null) {
                broadcastIntent.putExtras(bundle);
                bundleHash = bundle.hashCode();
            }

            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_EVENT_ADDED_INTO_QUEUE,
                    bundleHash, className);

            mEventsQueue.add(new EventBroadcastCommand(broadcastIntent, bundleHash, eventName));
        }
    }

    /**
     * Start activity of all event's subscribers
     * @param eventName - name of the event
     */
    public void startActivity(String eventName) {
        if (!checkEventExistence(eventName)) {
            return;
        }

        for (SimpleImmutableEntry<String,String> entry : mEventsSubscriptions.get(eventName)) {
            String packageName = entry.getKey();
            String className = entry.getValue();
            Intent launchIntent = new Intent();
            launchIntent.setClassName(packageName, className);
            if (mServiceContext != null &&
                    launchIntent.resolveActivity(mServiceContext.getPackageManager()) != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        | Intent.FLAG_ACTIVITY_NEW_TASK);

                mServiceContext.startActivity(launchIntent);

                MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_SENT_START_ACTIVITY,
                        packageName + " : " + className);
            } else {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_UNRESOLVED_ACTIVITY, className);
            }
        }
    }

    public void clearPendingEventCommands(@NonNull String eventName) {
        mEventsQueue.removeIf(entry -> eventName.equals(entry.getAssociatedEventName()));
    }
}
