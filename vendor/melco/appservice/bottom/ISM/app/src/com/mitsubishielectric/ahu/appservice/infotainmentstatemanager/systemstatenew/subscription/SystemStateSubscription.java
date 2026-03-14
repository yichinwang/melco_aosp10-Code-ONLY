/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class SystemStateSubscription
        implements ISystemStateProcessorListener, ISystemStateSubscription {
    private final RemoteCallbackList<ISystemStateListener> mCallbackList =
            new RemoteCallbackList<>();

    private ESystemState mLastSystemState = ESystemState.UNKNOWN;

    @Override
    public synchronized void onStateChanged(ESystemState systemState) {
        mLastSystemState = systemState;
        notifyAllListeners(systemState);
    }

    @Override
    public synchronized void subscribeSystemState(ISystemStateListener listener) {
        if (null != listener) {
            mCallbackList.register(listener);
            notifyListener(listener, mLastSystemState);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeSystemStateWoNotification(ISystemStateListener listener) {
        if (null != listener) {
            mCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeSystemState(ISystemStateListener listener) {
        if (null != listener) {
            mCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    @Override
    public synchronized ESystemState getSystemState() {
        return mLastSystemState;
    }

    private void notifyListener(ISystemStateListener listener, ESystemState systemState) {
        try {
            listener.onSystemStateChange(systemState);
        } catch (RemoteException e) {
            logException(SSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(ESystemState systemState) {
        int listenersCount = mCallbackList.beginBroadcast();
        try {
            for (int index = 0; index < listenersCount; index++) {
                ISystemStateListener listener = mCallbackList.getBroadcastItem(index);
                notifyListener(listener, systemState);
            }
        } finally {
            mCallbackList.finishBroadcast();
        }
    }
}
