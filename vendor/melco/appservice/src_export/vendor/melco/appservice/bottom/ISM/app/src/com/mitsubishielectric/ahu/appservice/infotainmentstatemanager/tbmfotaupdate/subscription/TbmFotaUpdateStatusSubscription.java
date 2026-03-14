/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_SUBSCR_LISTENER_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_SUBSCR_LISTENER_SUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_SUBSCR_REMOTE_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_UNSUBSCR_LISTENER_UNSUBSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** This class is responsible for notify external listeners about tbm fota update status */
public final class TbmFotaUpdateStatusSubscription
        implements ITbmFotaUpdateStatusSubscription, ITbmFotaUpdateStatusProcessorListener {
    private RemoteCallbackList<ITbmFotaUpdateStatusListener> mListeners;
    private ETbmFotaUpdateStatus mLastTbmFotaUpdateStatus = ETbmFotaUpdateStatus.NOT_AVAILABLE;

    public TbmFotaUpdateStatusSubscription(
            RemoteCallbackList<ITbmFotaUpdateStatusListener> callbackList) {
        mListeners = callbackList;
    }

    /**
     * Returns current TbmFotaUpdate Status
     *
     * @return EACallStatus
     */
    @Override
    public synchronized ETbmFotaUpdateStatus getTbmFotaUpdateStatus() {
        return mLastTbmFotaUpdateStatus;
    }

    /**
     * Subscribes listener for TbmFotaUpdate status changes
     *
     * @param tbmFotaUpdateStatus listener
     */
    public synchronized void subscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    TFSU_SUBSCR_LISTENER_SUBSCRIBED,
                    listener.getClass().getSimpleName());
            notifyListener(listener, mLastTbmFotaUpdateStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, TFSU_SUBSCR_LISTENER_NULL);
        }
    }

    public synchronized void subscribeTbmFotaUpdateStatusWoNotification(
            ITbmFotaUpdateStatusListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    TFSU_SUBSCR_LISTENER_SUBSCRIBED,
                    listener.getClass().getSimpleName());
        } else {
            MLog.w(ISM_FUNCTION_ID, TFSU_SUBSCR_LISTENER_NULL);
        }
    }

    /**
     * Unsubscribes listener for TbmFotaUpdate status changes
     *
     * @param tbmFotaUpdateStatus listener
     */
    @Override
    public synchronized void unsubscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
            MLog.i(
                    ISM_FUNCTION_ID,
                    TFSU_UNSUBSCR_LISTENER_UNSUBSCRIBED,
                    listener.getClass().getSimpleName());
        } else {
            MLog.w(ISM_FUNCTION_ID, TFSU_UNSUBSCR_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void onTbmFotaUpdateStatusNotification(ETbmFotaUpdateStatus status) {
        mLastTbmFotaUpdateStatus = status;
        notifyAllListeners(status);
    }

    private void notifyListener(
            ITbmFotaUpdateStatusListener listener, ETbmFotaUpdateStatus status) {
        try {
            listener.onTbmFotaUpdateStatusChanged(status);
            MLog.i(
                    ISM_FUNCTION_ID,
                    TFSU_SUBSCR_LISTENER_NOTIFIED,
                    listener.getClass().getSimpleName());
        } catch (RemoteException e) {
            logException(TFSU_SUBSCR_REMOTE_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(ETbmFotaUpdateStatus status) {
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
