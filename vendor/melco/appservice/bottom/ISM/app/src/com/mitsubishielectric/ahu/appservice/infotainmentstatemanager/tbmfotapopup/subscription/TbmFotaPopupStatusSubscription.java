/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_SUBSCR_LISTENER_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_SUBSCR_LISTENER_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_SUBSCR_REMOTE_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_UNSUBSCR_LISTENER_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaPopupDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** This class is responsible for notify external listeners about tbm fota popup display status */
public final class TbmFotaPopupStatusSubscription
        implements ITbmFotaPopupStatusSubscription, ITbmFotaPopupStatusProcessorListener {
    private RemoteCallbackList<ITbmFotaPopupDisplayStatusListener> mListeners;
    private ETbmFotaPopupStatus mLastTbmFotaPopupStatus = ETbmFotaPopupStatus.HIDE;

    public TbmFotaPopupStatusSubscription(
            RemoteCallbackList<ITbmFotaPopupDisplayStatusListener> callbackList) {
        mListeners = callbackList;
    }

    @Override
    public synchronized ETbmFotaPopupStatus getTbmFotaPopupStatus() {
        return mLastTbmFotaPopupStatus;
    }

    @Override
    public synchronized void subscribeTbmFotaPopupStatus(
            ITbmFotaPopupDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(ISM_FUNCTION_ID, TFPSS_SUBSCR_LISTENER_SUBSCRIBED);
            notifyListener(listener, mLastTbmFotaPopupStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, TFPSS_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void subscribeTbmFotaPopupStatusWoNotification(
            ITbmFotaPopupDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(ISM_FUNCTION_ID, TFPSS_SUBSCR_LISTENER_SUBSCRIBED);
        } else {
            MLog.w(ISM_FUNCTION_ID, TFPSS_SUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribeTbmFotaPopupStatus(
            ITbmFotaPopupDisplayStatusListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
            MLog.i(ISM_FUNCTION_ID, TFPSS_UNSUBSCR_LISTENER_UNSUBSCRIBED);
        } else {
            MLog.w(ISM_FUNCTION_ID, TFPSS_UNSUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status) {
        if (mLastTbmFotaPopupStatus != status) {
            mLastTbmFotaPopupStatus = status;
            notifyAllListeners(status);
        }
    }

    private void notifyListener(
            ITbmFotaPopupDisplayStatusListener listener, ETbmFotaPopupStatus status) {
        try {
            listener.onTbmFotaPopupStatusChanged(status);
            MLog.i(ISM_FUNCTION_ID, TFPSS_SUBSCR_LISTENER_NOTIFIED);
        } catch (RemoteException e) {
            logException(TFPSS_SUBSCR_REMOTE_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(ETbmFotaPopupStatus status) {
        int callbackCount = mListeners.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mListeners.getBroadcastItem(i), status);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
