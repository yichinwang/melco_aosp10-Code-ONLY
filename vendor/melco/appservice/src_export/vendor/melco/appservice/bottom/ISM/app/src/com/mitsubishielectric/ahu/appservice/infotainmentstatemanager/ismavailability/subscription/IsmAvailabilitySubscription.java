/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_LISTENER_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_LISTENER_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_LISTENER_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_SUBSCR_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_AVAIL_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IIsmServiceAvailabilityListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class provides subscription for external listeners to be notified when ISM Service API
 * availability status changes
 */
public final class IsmAvailabilitySubscription
        implements IIsmAvailabilitySubscription, IIsmLockListener {
    private RemoteCallbackList<IIsmServiceAvailabilityListener> mListeners;
    private boolean mIsIsmAvailable = true;

    public IsmAvailabilitySubscription(
            RemoteCallbackList<IIsmServiceAvailabilityListener> listeners) {
        mListeners = listeners;
    }

    @Override
    public synchronized void onIsmAvailabilityChanged(boolean isAvailable) {
        MLog.i(ISM_FUNCTION_ID, ISM_AVAIL_SUBSCR_NEW_STATUS, Boolean.toString(isAvailable));
        mIsIsmAvailable = isAvailable;
        notifyAllListeners(mIsIsmAvailable);
    }

    @Override
    public synchronized void subscribeIsmServiceAvailability(
            IIsmServiceAvailabilityListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(ISM_FUNCTION_ID, ISM_AVAIL_SUBSCR_LISTENER_SUBSCRIBED);
            notifyListener(listener, mIsIsmAvailable);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISM_AVAIL_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeIsmServiceAvailability(
            IIsmServiceAvailabilityListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
            MLog.i(ISM_FUNCTION_ID, ISM_AVAIL_SUBSCR_LISTENER_UNSUBSCRIBED);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISM_AVAIL_UNSUBSCR_LISTENER_NULL);
        }
    }

    private void notifyListener(IIsmServiceAvailabilityListener listener, boolean isIsmAvailable) {
        try {
            listener.onIsmServiceAvailabilityChanged(isIsmAvailable);
            MLog.i(ISM_FUNCTION_ID, ISM_AVAIL_SUBSCR_LISTENER_NOTIFIED);
        } catch (RemoteException e) {
            logException(ISM_AVAIL_SUBSCR_NOTIFY_LISTENER_FAIL, e);
        }
    }

    private void notifyAllListeners(boolean isIsmAvailable) {
        int callbackCount = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mListeners.getBroadcastItem(i), isIsmAvailable);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
