/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ADTPS_DISPLAY_ABNORMAL_STATUS_CHANGING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ADTPS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ADTPS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ADTPS_REM_CB_SHOW_ABNORMAL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class provides possibility to get current Abnormal Display Temperature popup status,
 * subscribe/unsubscribe to the status updates. It holds the status and notifies it to listeners
 * upon subscription and each time the status is changed
 */
public final class AbnormalDisplayTempPopupSubscription
        implements IAbnormalDisplayTempPopupSubscription, IAbnormalStatusPopupProcessor {
    private RemoteCallbackList<IAbnormalDisplayTempPopupStatusListener> mCallBackList;
    private EDisplayTempPopupStatus mDisplayAbnormalStatus = EDisplayTempPopupStatus.HIDE;

    public AbnormalDisplayTempPopupSubscription(
            RemoteCallbackList<IAbnormalDisplayTempPopupStatusListener> callbackList) {
        mCallBackList = callbackList;
    }

    @Override
    public synchronized EDisplayTempPopupStatus getAbnormalDisplayTempPopupStatus() {
        return mDisplayAbnormalStatus;
    }

    @Override
    public synchronized void displayAbnormalTempPopupStatusChanged(EDisplayTempPopupStatus status) {
        if (mDisplayAbnormalStatus != status) {
            mDisplayAbnormalStatus = status;
            notifyAllListenersAbnormalDisplayStatus(status);
        }
    }

    @Override
    public synchronized void subscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
            notifyListenerAbnormalDisplayStatus(listener, mDisplayAbnormalStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, ADTPS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void subscribeAbnormalDisplayTempPopupStatusWoNotification(
            IAbnormalDisplayTempPopupStatusListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ADTPS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public synchronized void unsubscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ADTPS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListenerAbnormalDisplayStatus(
            IAbnormalDisplayTempPopupStatusListener listener, EDisplayTempPopupStatus status) {
        try {
            listener.abnormalDisplayTemperaturePopupStatusChanged(status);
        } catch (RemoteException e) {
            logException(ADTPS_REM_CB_SHOW_ABNORMAL_FAIL, e);
        }
    }

    private void notifyAllListenersAbnormalDisplayStatus(EDisplayTempPopupStatus status) {
        MLog.i(ISM_FUNCTION_ID, ADTPS_DISPLAY_ABNORMAL_STATUS_CHANGING, status.toString());
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListenerAbnormalDisplayStatus(mCallBackList.getBroadcastItem(i), status);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
