/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRL_HMI_LAST_MODE_READY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRL_NOTIFY_LISTENER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRL_SUBSCRIPTION_FAILED_LISTENER_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRL_UNSUBSCRIPTION_FAILED_LISTENER_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor.IHmiLastModeReadyProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** {@link IHmiLastModeReadySubscription} implementation */
public final class HmiLastModeReadySubscription
        implements IHmiLastModeReadyProcessorListener, IHmiLastModeReadySubscription {

    private final RemoteCallbackList<IHmiLastModeReadyListener> mListeners;
    private boolean mHmiLastModeReady = false;

    public HmiLastModeReadySubscription(RemoteCallbackList<IHmiLastModeReadyListener> listeners) {
        mListeners =
                Objects.requireNonNull(
                        listeners,
                        "ISM.HmiLastModeReadySubscription: "
                                + "HmiLastModeReadyListeners must be not null");
    }

    @Override
    public synchronized void subscribeHmiLastModeReadyStatus(IHmiLastModeReadyListener listener) {
        if (listener == null) {
            MLog.w(ISM_FUNCTION_ID, HLMRL_SUBSCRIPTION_FAILED_LISTENER_IS_NULL);
        } else {
            mListeners.register(listener);
            notifyListener(listener);
        }
    }

    @Override
    public synchronized void subscribeHmiLastModeReadyStatusWoNotification(
            IHmiLastModeReadyListener listener) {
        if (listener == null) {
            MLog.w(ISM_FUNCTION_ID, HLMRL_SUBSCRIPTION_FAILED_LISTENER_IS_NULL);
        } else {
            mListeners.register(listener);
        }
    }

    @Override
    public synchronized void unsubscribeHmiLastModeReadyStatus(IHmiLastModeReadyListener listener) {
        if (listener == null) {
            MLog.w(ISM_FUNCTION_ID, HLMRL_UNSUBSCRIPTION_FAILED_LISTENER_IS_NULL);
        } else {
            mListeners.unregister(listener);
        }
    }

    @Override
    public synchronized void onHmiLastModeReady() {
        MLog.i(ISM_FUNCTION_ID, HLMRL_HMI_LAST_MODE_READY);
        mHmiLastModeReady = true;
        notifyAllListeners();
    }

    private void notifyListener(IHmiLastModeReadyListener listener) {
        if (mHmiLastModeReady) {
            try {
                listener.notifyLastModeReady();
            } catch (RemoteException e) {
                logException(HLMRL_NOTIFY_LISTENER_EXCEPTION, e);
            }
        }
    }

    private void notifyAllListeners() {
        int listenersCount = mListeners.beginBroadcast();

        try {
            for (int i = 0; i < listenersCount; ++i) {
                notifyListener(mListeners.getBroadcastItem(i));
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
