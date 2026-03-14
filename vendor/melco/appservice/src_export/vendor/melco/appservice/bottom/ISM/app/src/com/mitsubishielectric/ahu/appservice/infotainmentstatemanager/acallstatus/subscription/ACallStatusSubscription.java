/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.IACallStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class ACallStatusSubscription
        implements IACallStatusSubscription, IACallStatusProcessorListener {
    private RemoteCallbackList<IACallStatusListener> mCallBackList;
    private EACallStatus mLastACallStatus = EACallStatus.OFF;

    public ACallStatusSubscription(RemoteCallbackList<IACallStatusListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void onACallStatusChanged(EACallStatus eCallStatus) {
        mLastACallStatus = eCallStatus;
        notifyAllListeners(eCallStatus);
    }

    @Override
    public synchronized EACallStatus getACallStatus() {
        return mLastACallStatus;
    }

    @Override
    public synchronized void subscribeACallStatus(IACallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.register(eCallStatusListener);
            notifyListener(eCallStatusListener, mLastACallStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, ACSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeACallStatusWoNotification(
            IACallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.register(eCallStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ACSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeACallStatus(IACallStatusListener eCallStatusListener) {
        if (eCallStatusListener != null) {
            mCallBackList.unregister(eCallStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ACSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IACallStatusListener listener, EACallStatus state) {
        try {
            listener.onACallStatusChanged(state);
        } catch (RemoteException e) {
            logException(ACSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EACallStatus state) {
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
