/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_APP_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_KEY_ACTION;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TIMESTAMP;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TOUCH_X_LOCATION;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TOUCH_Y_LOCATION;

import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class TouchEventsHandler {

    private static boolean mIsNativeLibraryLoad = false;

    static {
        try {
            System.loadLibrary("touch_events_jni");
            mIsNativeLibraryLoad = true;
        } catch (UnsatisfiedLinkError e) {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_UNSATISFIED_LINK_ERROR_OCCURRED,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    private ExecutorService mTouchEventsHandlerThreadPool = null;

    // Early Loading Singleton
    private static final TouchEventsHandler INSTANCE = new TouchEventsHandler();

    private TouchEventsHandler() {
        // Active slot is 0 by default
        mActiveBundle = new Bundle();
        mSlots.add(mActiveBundle);
    }

    public static TouchEventsHandler getInstance() {
        return INSTANCE;
    }

    public void initialize() {
        if (mIsNativeLibraryLoad) {
            mTouchEventsHandlerThreadPool = Executors.newSingleThreadExecutor();
            startMonitoring();
            MLog.i(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_TOUCH_EVENTS_HANDLER_INITIALIZE);
        } else {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_TOUCH_EVENTS_JNI_NOT_LOADED);
        }
    }

    public void terminate() {
        if (mIsNativeLibraryLoad && mTouchEventsHandlerThreadPool != null) {
            stopMonitoring();
            mTouchEventsHandlerThreadPool.shutdownNow();
        } else {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_TOUCH_EVENTS_HANDLER_NOT_INITIALIZE);
        }
    }

    /**
     * List of constants, gained from TouchMonitorDaemon as event code
     */
    // ordinal number of a touch (in case of multitouch)
    private static final int ABS_MT_SLOT        = 0x2F;
    // position of a touch
    private static final int ABS_MT_POSITION_X  = 0x35;
    private static final int ABS_MT_POSITION_Y  = 0x36;
    // unique id of a touch (-1 in case of ACTION_UP)
    private static final int ABS_MT_TRACKING_ID = 0x39;

    // Constants to be put into bundle as EXTRA_KEY_ACTION
    private static final String ACTION_UP   = "ACTION_UP";
    private static final String ACTION_DOWN = "ACTION_DOWN";

    // For internal use only, it will not be provided to clients
    private static final int DEFAULT_POSITION_VALUE = -1;

    private long mCachedPosX = DEFAULT_POSITION_VALUE;
    private long mCachedPosY = DEFAULT_POSITION_VALUE;

    private final List<Bundle> mSlots = new ArrayList<>();
    private Bundle mActiveBundle = null;

    private native void initializeConnection();

    private native void terminateConnection();

    public void startMonitoring() {
        initializeConnection();
    }

    public void stopMonitoring() {
        terminateConnection();
    }

    private void processTouchUpEvent() {
        /**
         * If the active bundle still contains EXTRA_KEY_ACTION:ACTION_DOWN when
         * TRACKING_ID = -1, it means that event, which is represented by this
         * bundle, is incomplete and was not sent.
         *
         * (e.g. it happens in case of almost simultaneous touches (very quickly)
         * when either x or y coordinates data is missing)
         *
         * We should abort both ACTION_DOWN and ACTION_UP in this case (data is lost).
         */
        if (ACTION_DOWN.equals(mActiveBundle.getString(EXTRA_KEY_ACTION))) {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_TOUCH_DATA_LOSS_PREV_NOT_FINISHED);
            mActiveBundle.clear();
        } else {
            // Immediately notify ACTION_UP with the last cached X/Y coordinates.
            mActiveBundle.putString(EXTRA_KEY_ACTION, ACTION_UP);

            /**
             * If cached positions were not updated since last reset,
             * (e.g. in case of multi-touches when ABS_MT_SLOT is received and cache is reset)
             * we send ACTION_UP event with the last cached positions for this slot.
             */
            if (mCachedPosX == DEFAULT_POSITION_VALUE || mCachedPosY == DEFAULT_POSITION_VALUE) {
                mCachedPosX = mActiveBundle.getLong(EXTRA_TOUCH_X_LOCATION);
                mCachedPosY = mActiveBundle.getLong(EXTRA_TOUCH_Y_LOCATION);
            }

            mActiveBundle.putLong(EXTRA_TOUCH_X_LOCATION, mCachedPosX);
            mActiveBundle.putLong(EXTRA_TOUCH_Y_LOCATION, mCachedPosY);
            sendEvent();
        }
    }

    private void processTouchDownEvent(int eventCode, long eventValue) {
        String notifiedCoordinateExtra = null;
        String otherCoordinateExtra = null;

        switch (eventCode) {
            case ABS_MT_POSITION_X:
                // we need to cache the last coordinates to consider TOUCH_MOVE
                // events (use these coordinates when TOUCH_UP event occurs).
                mCachedPosX = eventValue;
                notifiedCoordinateExtra = EXTRA_TOUCH_X_LOCATION;
                otherCoordinateExtra = EXTRA_TOUCH_Y_LOCATION;
                break;
            case ABS_MT_POSITION_Y:
                mCachedPosY = eventValue;
                notifiedCoordinateExtra = EXTRA_TOUCH_Y_LOCATION;
                otherCoordinateExtra = EXTRA_TOUCH_X_LOCATION;
                break;
            default:
                // other cases are not allowed there
                return;
        }

        /**
         * To properly handle the TOUCH_MODE cases, the sending of the touchDown event
         * is initiated only when the first set of coordinates is received.
         * (everything that is sent after, is just being cached by the above logic)
         */
        if (ACTION_DOWN.equals(mActiveBundle.getString(EXTRA_KEY_ACTION))) {
            mActiveBundle.putLong(notifiedCoordinateExtra, eventValue);

            /**
             * If at this step both X and Y have been received, then send
             * TOUCH_DOWN event (that includes reset of the mActiveBundle).
             */
            if (mActiveBundle.containsKey(otherCoordinateExtra)) {
                sendEvent();
            }
        }
    }

    public void onTouchEvent(int[] eventCode, long[] eventValue) {
        if (mTouchEventsHandlerThreadPool != null) {
            mTouchEventsHandlerThreadPool.execute(() ->
                    onTouchEventAsync(eventCode, eventValue,
                    AospAdapter.getInstance().getTopActivityPackageName())
            );
        }
    }

    private void onTouchEventAsync(int[] eventCode, long[] eventValue, String topActivity) {
        int eventsAmount = eventCode.length;
        if (eventsAmount != eventValue.length) {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_TOUCH_DATA_LOSS_CODES_NEQ_VALUES);
            return;
        }

        for (int i = 0; i < eventsAmount; ++i) {
            processEvent(eventCode[i], eventValue[i], topActivity);
        }
    }

    private void processEvent(int eventCode, long eventValue, String topActivity) {
        switch(eventCode) {
            case ABS_MT_TRACKING_ID:
                if (eventValue < 0) {
                    processTouchUpEvent();
                } else {
                    // Detect ACTION_DOWN event and continue waiting for X/Y coordinates.
                    mActiveBundle.clear();
                    mActiveBundle.putString(EXTRA_KEY_ACTION, ACTION_DOWN);
                    // put null if received appName is empty
                    // (e.g. in case of error during top activity name obtaining)
                    mActiveBundle.putString(EXTRA_APP_NAME,
                            topActivity.isEmpty() ? null : topActivity);
                }
                break;
            case ABS_MT_POSITION_X:
            case ABS_MT_POSITION_Y:
                processTouchDownEvent(eventCode, eventValue);
                break;
            case ABS_MT_SLOT:
                /**
                 * Save currently cached positions to the active bundle as actual values.
                 * They will be used in ACTION_UP processing if multi-touch cases occur.
                 */
                if (mCachedPosX != DEFAULT_POSITION_VALUE && mCachedPosY != DEFAULT_POSITION_VALUE) {
                    mActiveBundle.putLong(EXTRA_TOUCH_X_LOCATION, mCachedPosX);
                    mActiveBundle.putLong(EXTRA_TOUCH_Y_LOCATION, mCachedPosY);
                }

                // Switch slot when a new touch is detected (multi-touch)
                int currentSlot = (int) eventValue;
                // Increase slots list to cover new notified slot and make it active
                while (mSlots.size() <= currentSlot) {
                    mSlots.add(new Bundle());
                }
                mActiveBundle = mSlots.get(currentSlot);

                // Cache is reset to avoid usage of outdated values by other slots
                mCachedPosX = DEFAULT_POSITION_VALUE;
                mCachedPosY = DEFAULT_POSITION_VALUE;
                break;
            default:
                // other codes do not expected and should not be processed in any way
                break;
        }
    }

    private void sendEvent() {
        mActiveBundle.putLong(EXTRA_TIMESTAMP,
                AospAdapter.getInstance().getTimestamp());
        Bundle bundle = new Bundle(mActiveBundle);

        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_TOUCH_EVENT_SENT,
                bundle.hashCode(), bundle.toString());

        EventsDispatcher.getInstance().sendBroadcast(
                FirmwareEventsManager.TOUCH_EVENT, bundle);

        // EXTRA_KEY_ACTION needs to be removed when event is processed
        mActiveBundle.remove(EXTRA_KEY_ACTION);
    }
}
