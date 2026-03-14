/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IOtaLockStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.IOtaLockStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class OtaLockStateSubscription
        implements IOtaLockStateSubscription, IOtaLockStateProcessorListener {
    private RemoteCallbackList<IOtaLockStateListener> mCallBackList;
    private EOtaLockState mLastOtaLockState = EOtaLockState.OFF;

    public OtaLockStateSubscription(RemoteCallbackList<IOtaLockStateListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void onOtaLockStateChanged(EOtaLockState otaLockState) {
        mLastOtaLockState = otaLockState;
        notifyAllListeners(otaLockState);
    }

    @Override
    public synchronized EOtaLockState getOtaLockState() {
        return mLastOtaLockState;
    }

    @Override
    public synchronized void subscribeOtaLockState(IOtaLockStateListener otaLockStateListener) {
        if (otaLockStateListener != null) {
            mCallBackList.register(otaLockStateListener);
            notifyListener(otaLockStateListener, mLastOtaLockState);
        } else {
            MLog.w(ISM_FUNCTION_ID, OLSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeOtaLockStateWoNotification(
            IOtaLockStateListener otaLockStateListener) {
        if (otaLockStateListener != null) {
            mCallBackList.register(otaLockStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, OLSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeOtaLockState(IOtaLockStateListener otaLockStateListener) {
        if (otaLockStateListener != null) {
            mCallBackList.unregister(otaLockStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, OLSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IOtaLockStateListener listener, EOtaLockState state) {
        try {
            listener.onOtaLockStateChanged(state);
        } catch (RemoteException e) {
            logException(OLSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EOtaLockState state) {
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mCallBackList.getBroadcastItem(i), state);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
