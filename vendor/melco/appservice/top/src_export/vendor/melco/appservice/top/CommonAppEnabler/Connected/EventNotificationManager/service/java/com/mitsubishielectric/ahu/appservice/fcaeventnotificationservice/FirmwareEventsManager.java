/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class FirmwareEventsManager {

    /**
     * Constants for storing events' names. These names is the same as listed in
     * 2ndPartyApps' manifests.
     */
    public static final String TUTORIAL_REQUEST   = "TUTORIAL_REQUEST";
    public static final String CPA_NEW_LOGIN      = "CPA_NEW_LOGIN";
    public static final String CPA_EDIT_LOGIN     = "CPA_EDIT_LOGIN";
    public static final String TOUCH_EVENT        = "TOUCH_EVENT";
    public static final String KEY_EVENT          = "KEY_EVENT";
    public static final String SCREEN_EVENT       = "SCREEN_EVENT";

    // Early Loading Singletone
    private final static FirmwareEventsManager INSTANCE =
            new FirmwareEventsManager();

    public static FirmwareEventsManager getInstance() {
        return INSTANCE;
    }

    private FirmwareEventsManager() {
        // TOUCH/KEY/SCREEN events are disabled by default (on ColdBoot)
        mEventActivationStatus.put(TOUCH_EVENT, new AtomicBoolean(false));
        mEventActivationStatus.put(KEY_EVENT, new AtomicBoolean(false));
        mEventActivationStatus.put(SCREEN_EVENT, new AtomicBoolean(false));

        // TUTORIAL_REQUEST/CPA_NEW_LOGIN/CPA_EDIT_LOGIN are always enabled
        mEventActivationStatus.put(TUTORIAL_REQUEST, new AtomicBoolean(true));
        mEventActivationStatus.put(CPA_NEW_LOGIN, new AtomicBoolean(true));
        mEventActivationStatus.put(CPA_EDIT_LOGIN, new AtomicBoolean(true));
    }

    // this variable is needed only to store the previously notified value
    // in order to ignore cases when the duplicate values are notified.
    private final AtomicBoolean mIsIgnitionStatusOn = new AtomicBoolean(false);

    // stores activation statuses of firmware events
    private Map<String,AtomicBoolean> mEventActivationStatus = new HashMap<>();

    // process update of ignition status (IGN_OFF or IGN_ON)
    public synchronized void updateIgnitionStatusProperty(boolean isOn) {
        if (mIsIgnitionStatusOn.compareAndSet(!isOn, isOn)) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_IGNITION_STATUS_CHANGED,
                    isOn ? "ON" : "OFF");

            // according to the specifications, activations statuses (that are received from
            // 2ndPartyApps) are reset to "false" when ignitions status is changed to IGN_OFF.
            // IGN_ON status is ignored.
            if (!isOn) {
                updateActivationStatusPropertyPriv(TOUCH_EVENT, false);
                updateActivationStatusPropertyPriv(KEY_EVENT, false);
                updateActivationStatusPropertyPriv(SCREEN_EVENT, false);
            }
        }
    }

    // process an intent-based request from a 2ndPartyApp to activate/deactivate firmware event.
    public synchronized void updateActivationStatusProperty(@NonNull String eventType,
            boolean isActive) {
        // consider changes in activation statuses notified by 2ndPartyApps only during IGN_ON
        if (mIsIgnitionStatusOn.get()) {
            updateActivationStatusPropertyPriv(eventType, isActive);
        }
    }

    // updates activation statuses either as a result of a 2ndPartyApp request or IgnStatus switch
    private void updateActivationStatusPropertyPriv(@NonNull String eventType, boolean isActive) {
        if (getEventActivationVariableByType(eventType).compareAndSet(!isActive, isActive)) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ACTIVATION_STATUS_CHANGED,
                    eventType + "/" + (isActive ? "Activated" : "Deactivated"));

            updateSystemStateMonitoringStatus();

            if (!isActive) {
                EventsDispatcher.getInstance().clearPendingEventCommands(eventType);
            }
        }
    }

    // decides whether to start/stop monitoring the CPU load
    private void updateSystemStateMonitoringStatus() {
        /*
         * Start monitoring if at least one type of firmware event is activated.
         * Stop monitoring if no firmware events are activated.
         */
        if (isEventActive(TOUCH_EVENT) || isEventActive(KEY_EVENT) || isEventActive(SCREEN_EVENT)) {
            SystemLoadMonitor.getInstance().startMonitoringSystemState();
        } else {
            SystemLoadMonitor.getInstance().cancelMonitoringSystemState();
        }
    }

    @NonNull
    private AtomicBoolean getEventActivationVariableByType(@NonNull String eventType) {
        return mEventActivationStatus.getOrDefault(eventType, new AtomicBoolean(false));
    }

    public boolean isEventActive(@NonNull String eventName) {
        return mEventActivationStatus.getOrDefault(eventName, new AtomicBoolean(false)).get();
    }
}
