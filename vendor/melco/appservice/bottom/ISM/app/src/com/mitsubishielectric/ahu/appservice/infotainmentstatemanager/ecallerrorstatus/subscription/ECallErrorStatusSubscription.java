/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_LISTENER_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_REMOTE_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_SUBSCR_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSSUBSCR_UNSUBSCR_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallErrorStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.IECallErrorStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Keeps subscribed listeners to E-Call Error Status and notifies subscribed listeners when E-Call
 * Error Status changed.
 */
public final class ECallErrorStatusSubscription
        implements IECallErrorStatusSubscription, IECallErrorStatusProcessorListener {
    private RemoteCallbackList<IECallErrorStatusListener> mListeners;
    private EECallErrorStatus mStatus = EECallErrorStatus.OFF;

    public ECallErrorStatusSubscription(
            RemoteCallbackList<IECallErrorStatusListener> callbackList) {
        mListeners = callbackList;
    }

    @Override
    public synchronized void onECallErrorStatusChanged(EECallErrorStatus eCallErrorStatus) {
        mStatus = eCallErrorStatus;
        notifyAllListeners(eCallErrorStatus);
    }

    @Override
    public synchronized EECallErrorStatus getECallErrorStatus() {
        return mStatus;
    }

    @Override
    public synchronized void subscribeECallErrorStatus(IECallErrorStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    ECERRORSTATUSSUBSCR_SUBSCR_SUBSCRIBED,
                    listener.getClass().getSimpleName());
            notifyListener(listener, mStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, ECERRORSTATUSSUBSCR_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void subscribeECallErrorStatusWoNotification(
            IECallErrorStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    ECERRORSTATUSSUBSCR_SUBSCR_SUBSCRIBED,
                    listener.getClass().getSimpleName());
        } else {
            MLog.w(ISM_FUNCTION_ID, ECERRORSTATUSSUBSCR_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeECallErrorStatus(IECallErrorStatusListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    ECERRORSTATUSSUBSCR_UNSUBSCR_UNSUBSCRIBED,
                    listener.getClass().getSimpleName());
        } else {
            MLog.w(ISM_FUNCTION_ID, ECERRORSTATUSSUBSCR_UNSUBSCR_LISTENER_NULL);
        }
    }

    private void notifyListener(IECallErrorStatusListener listener, EECallErrorStatus status) {
        try {
            listener.onECallErrorStatusChanged(status);
            MLog.i(
                    ISM_FUNCTION_ID,
                    ECERRORSTATUSSUBSCR_LISTENER_NOTIFIED,
                    listener.getClass().getSimpleName());
        } catch (RemoteException e) {
            logException(ECERRORSTATUSSUBSCR_REMOTE_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EECallErrorStatus status) {
        int callbackCount = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mListeners.getBroadcastItem(i), status);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
