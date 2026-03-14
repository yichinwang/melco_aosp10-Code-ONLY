/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSP_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IShutDownTimerRequestListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor.IShutDownTimerRequestStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** This class processes incoming notification about shutdown timer request status change */
public final class ShutDownTimerRequestStatusSubscription
        implements IShutDownTimerRequestStatusSubscription,
                IShutDownTimerRequestStatusProcessorListener {
    private RemoteCallbackList<IShutDownTimerRequestListener> mCallBackList;
    private EShutDownTimerRequest mLastShutDownTimerRequestStatus = EShutDownTimerRequest.NO_WAIT;

    public ShutDownTimerRequestStatusSubscription(
            RemoteCallbackList<IShutDownTimerRequestListener> mCallBackList) {
        this.mCallBackList = mCallBackList;
    }

    @Override
    public synchronized void onShutDownTimerRequestStatusChanged(
            EShutDownTimerRequest shutDownTimerRequestStatus) {
        mLastShutDownTimerRequestStatus = shutDownTimerRequestStatus;
        notifyAllListeners(shutDownTimerRequestStatus);
    }

    @Override
    public synchronized EShutDownTimerRequest getShutDownTimerRequestStatus() {
        return mLastShutDownTimerRequestStatus;
    }

    @Override
    public synchronized void subscribeShutDownTimerRequestStatus(
            IShutDownTimerRequestListener shutDownTimerRequestListener) {
        if (shutDownTimerRequestListener != null) {
            mCallBackList.register(shutDownTimerRequestListener);
            notifyListener(shutDownTimerRequestListener, mLastShutDownTimerRequestStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, SDTRSP_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeShutDownTimerRequestStatusWoNotification(
            IShutDownTimerRequestListener shutDownTimerRequestListener) {
        if (shutDownTimerRequestListener != null) {
            mCallBackList.register(shutDownTimerRequestListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SDTRSP_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeShutDownTimerRequestStatus(
            IShutDownTimerRequestListener shutDownTimerRequestListener) {
        if (shutDownTimerRequestListener != null) {
            mCallBackList.unregister(shutDownTimerRequestListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SDTRSP_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(
            IShutDownTimerRequestListener listener, EShutDownTimerRequest status) {
        try {
            listener.onShutDownTimerRequestChanged(status);
        } catch (RemoteException e) {
            logException(SDTRSP_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(EShutDownTimerRequest status) {
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mCallBackList.getBroadcastItem(i), status);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
