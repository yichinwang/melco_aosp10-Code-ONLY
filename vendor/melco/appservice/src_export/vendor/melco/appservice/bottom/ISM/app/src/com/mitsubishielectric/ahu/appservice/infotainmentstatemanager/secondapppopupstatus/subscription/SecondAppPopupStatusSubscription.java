/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISecondAppPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor.ISecondAppPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** Class to notify external subscribers on SecondAppPopupStatus */
public final class SecondAppPopupStatusSubscription
        implements ISecondAppPopupStatusSubscription, ISecondAppPopupStatusProcessorListener {
    private RemoteCallbackList<ISecondAppPopupStatusListener> mCallBackList;
    private ESecondAppPopupStatus mLastSecondAppPopupStatus = ESecondAppPopupStatus.INACTIVE;

    public SecondAppPopupStatusSubscription(
            RemoteCallbackList<ISecondAppPopupStatusListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized ESecondAppPopupStatus getSecondAppPopupStatus() {
        return mLastSecondAppPopupStatus;
    }

    @Override
    public synchronized void subscribeSecondAppPopupStatus(
            ISecondAppPopupStatusListener secondAppPopupStatusListener) {
        if (secondAppPopupStatusListener != null) {
            mCallBackList.register(secondAppPopupStatusListener);
            notifyListener(secondAppPopupStatusListener, mLastSecondAppPopupStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, SAPSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeSecondAppPopupStatusWoNotification(
            ISecondAppPopupStatusListener secondAppPopupStatusListener) {
        if (secondAppPopupStatusListener != null) {
            mCallBackList.register(secondAppPopupStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SAPSS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeSecondAppPopupStatus(
            ISecondAppPopupStatusListener secondAppPopupStatusListener) {
        if (secondAppPopupStatusListener != null) {
            mCallBackList.unregister(secondAppPopupStatusListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, SAPSS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    @Override
    public synchronized void onSecondAppPopupStatusChanged(
            ESecondAppPopupStatus secondAppPopupStatus) {
        mLastSecondAppPopupStatus = secondAppPopupStatus;
        notifyAllListeners(secondAppPopupStatus);
    }

    private void notifyListener(
            ISecondAppPopupStatusListener listener, ESecondAppPopupStatus status) {
        try {
            listener.onSecondAppPopupStatusChanged(status);
        } catch (RemoteException e) {
            logException(SAPSS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(ESecondAppPopupStatus status) {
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
