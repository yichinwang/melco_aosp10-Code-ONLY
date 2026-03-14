/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapowermodeservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaPowerModeServiceLog {

    public static final int FUNC_ID = 1152;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_REGISTER_POWER_STATE_CHANGE = 5;
    public static final int LOG_ID_UNREGISTER_POWER_STATE_CHANGE = 6;
    public static final int LOG_ID_ISM_DISCONNECTED = 7;
    public static final int LOG_ID_TIMER_STARTED = 8;
    public static final int LOG_ID_TIMER_CANCELED = 9;
    public static final int LOG_ID_TIMER_FINISHED = 10;
    public static final int LOG_ID_SET_SET_POPUP_STATE = 11;
    public static final int LOG_ID_SAM_ONRECEIVE = 12;
    public static final int LOG_ID_SAM_ENABLED = 13;
    public static final int LOG_ID_SAM_DISABLED = 14;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 15;
    public static final int LOG_ID_SAM_REQUEST_SENT = 16;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 17;
    public static final int LOG_ID_CONNECT_TO_ISM = 18;
    public static final int LOG_ID_ON_ISM_SERVICE_CONNECTED = 19;
    public static final int LOG_ID_ON_SYSTEM_STATE_CHANGE = 20;
    public static final int LOG_ID_SUBSCRIBE_SYSTEM_STATE = 21;
    public static final int LOG_ID_ISM_BINDER_IS_NULL = 22;
    public static final int LOG_ID_SET_POPUP_EXCEPTION = 26;
    public static final int LOG_ID_TIMER_POPUP_STARTED = 32;
    public static final int LOG_ID_TIMER_POPUP_FINISHED = 33;
    public static final int LOG_ID_TIMER_POPUP_CANCELED = 34;
    public static final int LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK = 35;
    public static final int LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK = 36;
    public static final int LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION = 37;
    public static final int LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION = 38;
    public static final int LOG_ID_ON_NOTIFY_SYSTEM_STATE_BLOCK = 39;
    public static final int LOG_ID_SET_INACTIVE_EXCEPTION = 40;
    public static final int LOG_ID_NULLED_ISM_DISCONNECTED = 41;
    public static final int LOG_ID_REGISTER_POPUP_STATE_CHANGE = 42;
    public static final int LOG_ID_UNREGISTER_POPUP_STATE_CHANGE = 43;
    public static final int LOG_ID_NOTIFY_ALL = 44;
    public static final int LOG_ID_NOTIFY_ONE = 45;
    public static final int LOG_ID_NOTIFY_EXCEPTION = 46;
    public static final int LOG_ID_SEND_ALL_APPS_SUSPENDED = 47;
    public static final int LOG_ID_SEND_ALL_APPS_SUSPENDED_TIMER_EXPIRED = 48;
    public static final int LOG_ID_CT_SEND_ALL_APPS_SUSPENDED = 49;
    public static final int LOG_ID_CT_WAITING = 50;
    public static final int LOG_ID_CT_NO_ACTIONS = 51;
    public static final int LOG_ID_NL_POWER_STATE_REMOTE_EXCEPTION = 52;
    public static final int LOG_ID_NAL_POWER_STATE_REMOTE_EXCEPTION = 53;
    public static final int LOG_ID_PPS_ENTER_SUSPEND = 54;
    public static final int LOG_ID_PPS_START_TIMER = 55;
    public static final int LOG_ID_PPS_SEND_ALL_APPS_SUSPENDED = 56;
    public static final int LOG_ID_PPS_EXIT_SUSPEND = 57;
    public static final int LOG_ID_PPS_CANCEL_TIMER = 58;
    public static final int LOG_ID_PPS_NOTIFY_RESUME = 59;
    public static final int LOG_ID_PPS_NO_ACTIONS = 60;
    public static final int LOG_ID_SUBSCRIBE_SYSTEM_STATE_EXCEPTION = 61;

    protected static final Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_REGISTER_POWER_STATE_CHANGE, "registerPowerStateChange()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_POWER_STATE_CHANGE, "unregisterPowerStateChange()\n");
        logMessageFormats.put(LOG_ID_ISM_DISCONNECTED, "ISM disconnected()\n");
        logMessageFormats.put(LOG_ID_TIMER_STARTED, "Timer started()\n");
        logMessageFormats.put(LOG_ID_TIMER_CANCELED, "Timer canceled()\n");
        logMessageFormats.put(LOG_ID_TIMER_FINISHED, "Timer finished()\n");
        logMessageFormats.put(LOG_ID_SET_SET_POPUP_STATE, "setPopupState(): %d\n");
        logMessageFormats.put(LOG_ID_CONNECT_TO_ISM, "connectToISM()\n");
        logMessageFormats.put(LOG_ID_ON_SYSTEM_STATE_CHANGE, "onSystemStateChange(): Transition from %s to %s\n");
        logMessageFormats.put(LOG_ID_SUBSCRIBE_SYSTEM_STATE, "subscribeSystemState\n");
        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
        logMessageFormats.put(LOG_ID_ISM_BINDER_IS_NULL, "binder is null\n");
        logMessageFormats.put(LOG_ID_TIMER_POPUP_STARTED, "Timer popup started()\n");
        logMessageFormats.put(LOG_ID_TIMER_POPUP_CANCELED, "Timer popup canceled()\n");
        logMessageFormats.put(LOG_ID_TIMER_POPUP_FINISHED, "Timer popup finished()\n");
        logMessageFormats.put(LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK, "subscribeSystemStateBlockTransition()\n");
        logMessageFormats.put(LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK, "unsubscribeSystemStateBlockTransition()\n");
        logMessageFormats.put(LOG_ID_SUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION, "Exception on subscribeSystemStateBlockTransition call\n");
        logMessageFormats.put(LOG_ID_UNSUBSCRIBE_SYSTEM_STATE_BLOCK_EXCEPTION, "Exception on unsubscribeSystemStateBlockTransition call\n");
        logMessageFormats.put(LOG_ID_ON_NOTIFY_SYSTEM_STATE_BLOCK, "notifyPowerButtonPressedOrDoorOpenedInTimed call\n");
        logMessageFormats.put(LOG_ID_SET_INACTIVE_EXCEPTION, "Exception on force set INACTIVE state on System State Block \n");
        logMessageFormats.put(LOG_ID_NULLED_ISM_DISCONNECTED, "Nulled ISM disconnected()\n");
        logMessageFormats.put(LOG_ID_REGISTER_POPUP_STATE_CHANGE, "registerPopupStateChange()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_POPUP_STATE_CHANGE, "unregisterPopupStateChange()\n");
        logMessageFormats.put(LOG_ID_NOTIFY_ALL, "Notify all listeners about new state: %d\n");
        logMessageFormats.put(LOG_ID_NOTIFY_ONE, "Notify one listener about new state: %d\n");
        logMessageFormats.put(LOG_ID_NOTIFY_EXCEPTION, "Exception on notify occured\n");
        logMessageFormats.put(LOG_ID_SEND_ALL_APPS_SUSPENDED, "Send AllAppsSuspended\n");
        logMessageFormats.put(LOG_ID_SEND_ALL_APPS_SUSPENDED_TIMER_EXPIRED, "Send AllAppsSuspended skipped because of expired timer\n");
        logMessageFormats.put(LOG_ID_CT_SEND_ALL_APPS_SUSPENDED, "cancelTimer(): canceling timer, sending AllAppsSuspended\n");
        logMessageFormats.put(LOG_ID_CT_WAITING, "cancelTimer(): not all apps are suspended, waiting\n");
        logMessageFormats.put(LOG_ID_CT_NO_ACTIONS, "cancelTimer(): not suspended, no actions\n");
        logMessageFormats.put(LOG_ID_NL_POWER_STATE_REMOTE_EXCEPTION, "notifyListener(powerState): RemoteException\n");
        logMessageFormats.put(LOG_ID_NAL_POWER_STATE_REMOTE_EXCEPTION, "notifyAllPowerStateListeners(): RemoteException\n");
        logMessageFormats.put(LOG_ID_PPS_ENTER_SUSPEND, "processPowerState(): entered suspend\n");
        logMessageFormats.put(LOG_ID_PPS_START_TIMER, "processPowerState(): starting timer, notifying STATE_PREPARE_SUSPEND\n");
        logMessageFormats.put(LOG_ID_PPS_SEND_ALL_APPS_SUSPENDED, "processPowerState(): sending AllAppsSuspended\n");
        logMessageFormats.put(LOG_ID_PPS_EXIT_SUSPEND, "processPowerState(): exited suspend\n");
        logMessageFormats.put(LOG_ID_PPS_CANCEL_TIMER, "processPowerState(): canceling timer, notifying STATE_SHUTDOWN_CANCELED\n");
        logMessageFormats.put(LOG_ID_PPS_NOTIFY_RESUME, "processPowerState(): notifying STATE_RESUME\n");
        logMessageFormats.put(LOG_ID_PPS_NO_ACTIONS, "processPowerState(): State transition requires no actions\n");
        logMessageFormats.put(LOG_ID_SUBSCRIBE_SYSTEM_STATE_EXCEPTION,
                "Remote exception on subscribeSystemState call\n");
    }
}
