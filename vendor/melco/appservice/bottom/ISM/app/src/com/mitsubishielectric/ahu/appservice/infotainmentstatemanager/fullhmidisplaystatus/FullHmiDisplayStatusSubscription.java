/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_SUBSCR_LISTENER_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_SUBSCR_LISTENER_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_SUBSCR_LISTENER_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_SUBSCR_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FULL_HMI_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class provides subscription for notification external listeners when full HMI display status
 * changed
 */
public final class FullHmiDisplayStatusSubscription
        implements IFullHmiDisplayStatusSubscription, IFullHmiDisplayStatusMode {
    private RemoteCallbackList<IFullHmiDisplayStatusListener> mListeners;
    private boolean mIsFullHmiDisplayed = false;

    public FullHmiDisplayStatusSubscription(
            RemoteCallbackList<IFullHmiDisplayStatusListener> listeners) {
        mListeners = listeners;
    }

    @Override
    public synchronized void subscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_SUBSCRIBED);
            notifyListener(listener, mIsFullHmiDisplayed);
        } else {
            MLog.w(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void subscribeFullHmiDisplayStatusWoNotification(
            IFullHmiDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_SUBSCRIBED);
        } else {
            MLog.w(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeFullHmiDisplayStatus(
            IFullHmiDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_UNSUBSCRIBED);
        } else {
            MLog.w(ISM_FUNCTION_ID, FULL_HMI_UNSUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void fullHmiDisplayStatusChanged(boolean status) {
        mIsFullHmiDisplayed = status;
        notifyAllListeners(mIsFullHmiDisplayed);
    }

    @Override
    public synchronized boolean getFullHmiDisplayStatus() {
        return mIsFullHmiDisplayed;
    }

    private void notifyListener(
            IFullHmiDisplayStatusListener listener, boolean isFullHmiDisplayed) {
        try {
            listener.fullHmiDisplayed(isFullHmiDisplayed);
            MLog.i(ISM_FUNCTION_ID, FULL_HMI_SUBSCR_LISTENER_NOTIFIED);
        } catch (RemoteException e) {
            logException(FULL_HMI_SUBSCR_NOTIFY_LISTENER_FAIL, e);
        }
    }

    private void notifyAllListeners(boolean isFullHmiDisplayed) {
        int callbackCount = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mListeners.getBroadcastItem(i), isFullHmiDisplayed);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
