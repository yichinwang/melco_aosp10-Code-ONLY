/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PCSS_NOTIF_REMOTE_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PCSS_NOTIF_SUBS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PCSS_NOTIF_UNSUBS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.IPhoneCallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/* This class handles the notification process for PhoneCallState subscriptions */
public class PhoneCallStateSubscription
        implements IPhoneCallStateProcessorListener, IPhoneCallStateSubscription {

    private EPhoneCallState mPhoneCallState = EPhoneCallState.UNKNOWN;
    private final RemoteCallbackList<IPhoneCallStateListener> mRemoteCallbackList;

    public PhoneCallStateSubscription(
            RemoteCallbackList<IPhoneCallStateListener> mRemoteCallbackList) {
        this.mRemoteCallbackList = mRemoteCallbackList;
    }

    @Override
    public synchronized void onPhoneCallStateChanged(EPhoneCallState callState) {
        if (mPhoneCallState != callState) {
            mPhoneCallState = callState;
            notifyAllListeners(callState);
        }
    }

    @Override
    public synchronized EPhoneCallState getPhoneCallState() {
        return mPhoneCallState;
    }

    @Override
    public synchronized void subscribePhoneCallState(IPhoneCallStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.register(listener);
            notifyListener(listener, mPhoneCallState);
        } else {
            MLog.w(ISM_FUNCTION_ID, PCSS_NOTIF_SUBS_NULL);
        }
    }

    @Override
    public synchronized void subscribePhoneCallStateWoNotification(
            IPhoneCallStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, PCSS_NOTIF_SUBS_NULL);
        }
    }

    @Override
    public synchronized void unsubscribePhoneCallState(IPhoneCallStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, PCSS_NOTIF_UNSUBS_NULL);
        }
    }

    private void notifyListener(IPhoneCallStateListener listener, EPhoneCallState state) {
        try {
            listener.onPhoneCallStateChanged(state);
        } catch (RemoteException e) {
            logException(PCSS_NOTIF_REMOTE_FAIL, e);
        }
    }

    private void notifyAllListeners(EPhoneCallState callState) {
        int listenersCount = mRemoteCallbackList.beginBroadcast();
        try {
            for (int i = 0; i < listenersCount; i++) {
                IPhoneCallStateListener listener = mRemoteCallbackList.getBroadcastItem(i);
                notifyListener(listener, callState);
            }
        } finally {
            mRemoteCallbackList.finishBroadcast();
        }
    }
}
