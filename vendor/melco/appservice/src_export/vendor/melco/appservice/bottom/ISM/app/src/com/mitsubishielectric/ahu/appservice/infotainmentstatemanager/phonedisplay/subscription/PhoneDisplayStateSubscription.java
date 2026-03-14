/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PDS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PDS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PDS_REM_CB_CALL_FAIL;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor.IPhoneDisplayStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class PhoneDisplayStateSubscription
        implements IPhoneDisplayStateProcessorListener, IPhoneDisplayStateSubscription {

    private RemoteCallbackList<IPhoneDisplayStateListener> mCallbackList;
    private EPhoneDisplayState mPhoneDisplayState = EPhoneDisplayState.UNKNOWN;

    public PhoneDisplayStateSubscription(
            RemoteCallbackList<IPhoneDisplayStateListener> callbackList) {
        mCallbackList = callbackList;
    }

    @Override
    public synchronized void onPhoneDisplayStateChanged(EPhoneDisplayState state) {
        if (state != mPhoneDisplayState) {
            mPhoneDisplayState = state;
            notifyAllListeners(state);
        }
    }

    @Override
    public synchronized EPhoneDisplayState getPhoneDisplayState() {
        return mPhoneDisplayState;
    }

    @Override
    public synchronized void subscribePhoneDisplayState(IPhoneDisplayStateListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
            notifyListener(listener, mPhoneDisplayState);
        } else {
            MLog.w(ISM_FUNCTION_ID, PDS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribePhoneDisplayStateWoNotification(
            IPhoneDisplayStateListener listener) {
        if (listener != null) {
            mCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, PDS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribePhoneDisplayState(IPhoneDisplayStateListener listener) {
        if (listener != null) {
            mCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, PDS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IPhoneDisplayStateListener listener, EPhoneDisplayState state) {
        try {
            listener.onPhoneDisplayStateChanged(state);
        } catch (RemoteException e) {
            MLog.w(ISM_FUNCTION_ID, PDS_REM_CB_CALL_FAIL);
        }
    }

    private void notifyAllListeners(EPhoneDisplayState state) {
        try {
            int count = mCallbackList.beginBroadcast();
            for (int i = 0; i < count; i++) {
                IPhoneDisplayStateListener listener = mCallbackList.getBroadcastItem(i);
                notifyListener(listener, state);
            }
        } finally {
            mCallbackList.finishBroadcast();
        }
    }
}
