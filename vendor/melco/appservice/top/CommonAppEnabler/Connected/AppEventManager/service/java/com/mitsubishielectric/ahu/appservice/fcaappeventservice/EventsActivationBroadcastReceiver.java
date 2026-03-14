/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import android.annotation.NonNull;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;

import com.fca.uconnect.managers.IAppEventManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;

public class EventsActivationBroadcastReceiver extends BroadcastReceiver {
    private static final String EMPTY_STRING = "";

    private HandlerThread mEventsActivationThread = null;

    private static final IntentFilter sIntentFilters = new IntentFilter();
    static {
        sIntentFilters.addAction(IAppEventManager.ACTION_ACTIVATE_TOUCH_EVENTS);
        sIntentFilters.addAction(IAppEventManager.ACTION_DEACTIVATE_TOUCH_EVENTS);
        sIntentFilters.addAction(IAppEventManager.ACTION_ACTIVATE_KEY_EVENTS);
        sIntentFilters.addAction(IAppEventManager.ACTION_DEACTIVATE_KEY_EVENTS);
        sIntentFilters.addAction(IAppEventManager.ACTION_ACTIVATE_SCREEN_EVENTS);
        sIntentFilters.addAction(IAppEventManager.ACTION_DEACTIVATE_SCREEN_EVENTS);
    }

    public void registerReceiver(Context context) {
        // a separate background thread is used to receive event in broadcast receiver
        // instead of the main gui-thread. Because of that, there is no limitation
        // regarding the execution time of onReceive() method.
        // Also, thread-safety is guaranteed.
        mEventsActivationThread = new HandlerThread("EVENTS_ACTIVATION_THREAD");
        mEventsActivationThread.start();
        Handler eventsActivationHandler = new Handler(mEventsActivationThread.getLooper());

        // register EventsActivationBroadcasetReceiver
        // WARNING: no permission is required as of now according to the customers request
        context.registerReceiver(this, sIntentFilters, null, eventsActivationHandler);
    }

    public void unregisterReceiver(Context context) {
        context.unregisterReceiver(this);
        mEventsActivationThread.quit();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) {
            MLog.w(FcaAppEventServiceLog.FUNC_ID,
                    FcaAppEventServiceLog.LOG_ID_NULL_INTENT_ACTION);
        } else {
            processAction(intent.getAction());
        }
    }

    private void processAction(@NonNull String action) {
        switch (action) {
            case IAppEventManager.ACTION_ACTIVATE_TOUCH_EVENTS:
            case IAppEventManager.ACTION_ACTIVATE_KEY_EVENTS:
            case IAppEventManager.ACTION_ACTIVATE_SCREEN_EVENTS:
                FirmwareEventsManager.getInstance()
                        .updateActivationStatusProperty(
                                convertValidActionToEventName(action),
                                true);
                break;
            case IAppEventManager.ACTION_DEACTIVATE_TOUCH_EVENTS:
            case IAppEventManager.ACTION_DEACTIVATE_KEY_EVENTS:
            case IAppEventManager.ACTION_DEACTIVATE_SCREEN_EVENTS:
                FirmwareEventsManager.getInstance()
                        .updateActivationStatusProperty(
                                convertValidActionToEventName(action),
                                false);
                break;
            default:
                MLog.w(FcaAppEventServiceLog.FUNC_ID,
                        FcaAppEventServiceLog.LOG_ID_UNKNOWN_INTENT_ACTION, action);
        }
    }

    private String convertValidActionToEventName(@NonNull String action) {
        String eventName = EMPTY_STRING;

        switch (action) {
            case IAppEventManager.ACTION_ACTIVATE_TOUCH_EVENTS:
            case IAppEventManager.ACTION_DEACTIVATE_TOUCH_EVENTS:
                eventName = FirmwareEventsManager.TOUCH_EVENT;
                break;
            case IAppEventManager.ACTION_ACTIVATE_KEY_EVENTS:
            case IAppEventManager.ACTION_DEACTIVATE_KEY_EVENTS:
                eventName = FirmwareEventsManager.KEY_EVENT;
                break;
            case IAppEventManager.ACTION_ACTIVATE_SCREEN_EVENTS:
            case IAppEventManager.ACTION_DEACTIVATE_SCREEN_EVENTS:
                eventName = FirmwareEventsManager.SCREEN_EVENT;
                break;
            default:
                // it is considered that the provided "action" is always valid
                break;
        }

        return eventName;
    }
}
