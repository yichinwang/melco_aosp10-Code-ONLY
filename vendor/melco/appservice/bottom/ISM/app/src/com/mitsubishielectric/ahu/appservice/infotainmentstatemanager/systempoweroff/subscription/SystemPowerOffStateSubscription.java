package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPOSS_NOTIFYING_ERROR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPOSS_STATE_BLOCKED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPOSS_SUBSCRIBING_NULL_LISTENER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPOSS_UNSUBSCRIBING_NULL_LISTENER;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.ISystemStateTransitionBlockProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * Receives notification "Transition to new system state is blocked", decides if "SystemPowerOff" is
 * blocked or not depending on blocked state and notifies about this change all subscribers from
 * callback list
 */
public final class SystemPowerOffStateSubscription
        implements ISystemStateTransitionBlockProcessorListener, ISystemPowerOffStateSubscription {

    private RemoteCallbackList<ISystemPowerOffStateListener> mCallbackList;

    public SystemPowerOffStateSubscription(
            RemoteCallbackList<ISystemPowerOffStateListener> callbackList) {
        mCallbackList = Objects.requireNonNull(callbackList, "Remote callback list is null");
    }

    @Override
    public synchronized void subscribeSystemPowerOffState(ISystemPowerOffStateListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SPOSS_SUBSCRIBING_NULL_LISTENER);
        }
    }

    @Override
    public synchronized void subscribeSystemPowerOffStateWoNotification(
            ISystemPowerOffStateListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SPOSS_SUBSCRIBING_NULL_LISTENER);
        }
    }

    @Override
    public synchronized void unsubscribeSystemPowerOffState(ISystemPowerOffStateListener listener) {
        if (listener != null) {
            mCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SPOSS_UNSUBSCRIBING_NULL_LISTENER);
        }
    }

    @Override
    public synchronized void onSystemStateTransitionBlocked(ESystemState state) {
        MLog.i(ISM_FUNCTION_ID, SPOSS_STATE_BLOCKED, state.toString());
        notifyAllListeners(state);
    }

    private void notifyListener(ISystemPowerOffStateListener listener, ESystemState state) {
        ESystemPowerOffState systemPowerOffState;

        switch (state) {
            case TIMED:
                systemPowerOffState = ESystemPowerOffState.NOT_BLOCKED;
                break;
            case FULL:
                systemPowerOffState = ESystemPowerOffState.BLOCKED;
                break;
            default:
                return;
        }

        try {
            listener.onSystemPowerOffStateChange(systemPowerOffState);
        } catch (RemoteException e) {
            MLog.w(ISM_FUNCTION_ID, SPOSS_NOTIFYING_ERROR);
        }
    }

    private void notifyAllListeners(ESystemState state) {
        int callbackCount = mCallbackList.beginBroadcast();

        try {
            for (int i = 0; i < callbackCount; i++) {
                ISystemPowerOffStateListener listener = mCallbackList.getBroadcastItem(i);
                notifyListener(listener, state);
            }
        } finally {
            mCallbackList.finishBroadcast();
        }
    }
}
