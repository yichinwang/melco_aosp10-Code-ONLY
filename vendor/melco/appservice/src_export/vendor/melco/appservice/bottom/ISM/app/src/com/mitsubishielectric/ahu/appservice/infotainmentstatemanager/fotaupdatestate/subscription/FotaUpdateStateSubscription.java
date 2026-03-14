/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FUSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FUSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FUSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor.IFotaUpdateStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class FotaUpdateStateSubscription
        implements IFotaUpdateStateAccess, IFotaUpdateStateProcessorListener {
    private RemoteCallbackList<IFotaUpdateStateListener> mCallBackList;
    private EFotaUpdateState mLastFotaUpdateState = EFotaUpdateState.UNKNOWN;

    public FotaUpdateStateSubscription(RemoteCallbackList<IFotaUpdateStateListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized void onFotaUpdateStateChanged(EFotaUpdateState fotaUpdateState) {
        mLastFotaUpdateState = fotaUpdateState;
        notifyAllListeners(fotaUpdateState);
    }

    @Override
    public synchronized EFotaUpdateState getFotaUpdateState() {
        return mLastFotaUpdateState;
    }

    @Override
    public synchronized void subscribeFotaUpdateState(
            IFotaUpdateStateListener fotaUpdateStateListener) {
        if (fotaUpdateStateListener != null) {
            mCallBackList.register(fotaUpdateStateListener);
            notifyListener(fotaUpdateStateListener, mLastFotaUpdateState);
        } else {
            MLog.w(ISM_FUNCTION_ID, FUSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeFotaUpdateStateWoNotification(
            IFotaUpdateStateListener fotaUpdateStateListener) {
        if (fotaUpdateStateListener != null) {
            mCallBackList.register(fotaUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, FUSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeFotaUpdateState(
            IFotaUpdateStateListener fotaUpdateStateListener) {
        if (fotaUpdateStateListener != null) {
            mCallBackList.unregister(fotaUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, FUSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IFotaUpdateStateListener listener, EFotaUpdateState state) {
        try {
            listener.onFotaUpdateStateChanged(state);
        } catch (RemoteException e) {
            logException(FUSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EFotaUpdateState state) {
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
