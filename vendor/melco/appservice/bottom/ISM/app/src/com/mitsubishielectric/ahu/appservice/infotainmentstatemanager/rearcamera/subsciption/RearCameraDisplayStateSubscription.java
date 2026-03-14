/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDSS_NOTIF_REMOTE_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDSS_NOTIF_SUBS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RCDSS_NOTIF_UNSUBS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor.IRearCameraDisplayStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/* This class handles the notification process for RearCameraDisplay subscriptions */
public class RearCameraDisplayStateSubscription
        implements IRearCameraDisplayStateProcessorListener, IRearCameraDisplayStateSubscription {

    private ERearCameraDisplayState mRearCameraDisplayState = ERearCameraDisplayState.UNKNOWN;
    private final RemoteCallbackList<IRearCameraDisplayStateListener> mRemoteCallbackList;

    public RearCameraDisplayStateSubscription(
            RemoteCallbackList<IRearCameraDisplayStateListener> mRemoteCallbackList) {
        this.mRemoteCallbackList = mRemoteCallbackList;
    }

    @Override
    public synchronized void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState) {
        if (mRearCameraDisplayState != callState) {
            mRearCameraDisplayState = callState;
            notifyAllListeners(callState);
        }
    }

    @Override
    public synchronized ERearCameraDisplayState getRearCameraDisplayState() {
        return mRearCameraDisplayState;
    }

    @Override
    public synchronized void subscribeRearCameraDisplayState(
            IRearCameraDisplayStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.register(listener);
            notifyListener(listener, mRearCameraDisplayState);
        } else {
            MLog.w(ISM_FUNCTION_ID, RCDSS_NOTIF_SUBS_NULL);
        }
    }

    @Override
    public synchronized void subscribeRearCameraDisplayStateWoNotification(
            IRearCameraDisplayStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, RCDSS_NOTIF_SUBS_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeRearCameraDisplayState(
            IRearCameraDisplayStateListener listener) {
        if (listener != null) {
            mRemoteCallbackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, RCDSS_NOTIF_UNSUBS_NULL);
        }
    }

    private void notifyListener(
            IRearCameraDisplayStateListener listener, ERearCameraDisplayState state) {
        try {
            listener.onRearCameraDisplayStateChanged(state);
        } catch (RemoteException e) {
            logException(RCDSS_NOTIF_REMOTE_FAIL, e);
        }
    }

    private void notifyAllListeners(ERearCameraDisplayState callState) {
        int listenersCount = mRemoteCallbackList.beginBroadcast();
        try {
            for (int i = 0; i < listenersCount; i++) {
                IRearCameraDisplayStateListener listener = mRemoteCallbackList.getBroadcastItem(i);
                notifyListener(listener, callState);
            }
        } finally {
            mRemoteCallbackList.finishBroadcast();
        }
    }
}
