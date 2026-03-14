/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.IECallStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class ECallStatusSubscription
        implements IECallStatusSubscription, IECallStatusProcessorListener {
    private RemoteCallbackList<IECallStatusListener> mCallBackList;
    private EECallStatus mLastECallStatus = EECallStatus.OFF;

    public ECallStatusSubscription(RemoteCallbackList<IECallStatusListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void onECallStatusChanged(EECallStatus eCallStatus) {
        mLastECallStatus = eCallStatus;
        notifyAllListeners(eCallStatus);
    }

    @Override
    public synchronized EECallStatus getECallStatus() {
        return mLastECallStatus;
    }

    @Override
    public synchronized void subscribeECallStatus(IECallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.register(eCallStatusListener);
            notifyListener(eCallStatusListener, mLastECallStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, ECSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeECallStatusWoNotification(
            IECallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.register(eCallStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ECSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeECallStatus(IECallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.unregister(eCallStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ECSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IECallStatusListener listener, EECallStatus state) {
        try {
            listener.onECallStatusChanged(state);
        } catch (RemoteException e) {
            logException(ECSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EECallStatus state) {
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
