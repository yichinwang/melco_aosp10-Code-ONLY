/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISB_LISTENER_SUB_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISB_LISTENER_UNSUB_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISB_REM_EXC_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Performs Infotainment state subscription logic. Implements IInfotainmentStateProcessorListener
 * interface.
 */
public class InfotainmentStateSubscription
        implements IInfotainmentStateProcessorListener, IInfotainmentStateSubscription {
    private final RemoteCallbackList<ISStateChangeListener> mCallbackList =
            new RemoteCallbackList<>();

    private EISState mLastState = EISState.Unknown;

    @Override
    public synchronized void onStateChanged(EISState state) {
        mLastState = state;
        notifyAllListeners(state);
    }

    @Override
    public synchronized void subscribeISState(ISStateChangeListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
            notifyListener(listener, mLastState);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISB_LISTENER_SUB_NULL);
        }
    }

    @Override
    public synchronized void subscribeISStateWoNotification(ISStateChangeListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISB_LISTENER_SUB_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeISState(ISStateChangeListener listener) {
        if (listener != null) {
            mCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISB_LISTENER_UNSUB_NULL);
        }
    }

    @Override
    public synchronized EISState getInfotainmentState() {
        return mLastState;
    }

    private void notifyListener(ISStateChangeListener listener, EISState state) {
        try {
            listener.onISStateChange(state);
        } catch (RemoteException e) {
            logException(ISB_REM_EXC_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EISState state) {
        int listenersCount = mCallbackList.beginBroadcast();
        try {
            for (int i = 0; i < listenersCount; ++i) {
                ISStateChangeListener listener = mCallbackList.getBroadcastItem(i);
                notifyListener(listener, state);
            }
        } finally {
            mCallbackList.finishBroadcast();
        }
    }
}
