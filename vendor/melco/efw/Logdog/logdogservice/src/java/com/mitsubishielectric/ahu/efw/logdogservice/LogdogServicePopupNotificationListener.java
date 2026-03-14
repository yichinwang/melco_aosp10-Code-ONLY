/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

public class LogdogServicePopupNotificationListener implements ExtPopupNotificationListener {

    @Override
    public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ON_SEEK_BAR_PROGRESS_CHANGED)
                .put(progress)
                .put(receiptNumber)
                .put(resourceId)
                .make(), LogConstants.LOG_LEVEL_INFO);
    }

    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ON_STATE_CHANGED)
                .put(displayStatus)
                .put(extInfo)
                .put(receiptNumber)
                .make(), LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            if (!mStateChanged) { // catch first call onStateChanged, or better solution check displayStatus
                mReceiptNumber = receiptNumber;
                mStateChanged = true;
                tryCancelPopup();
            }
        }
    }

    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ON_LIST_VIE_GET_VIEW)
                .put(position)
                .put(receiptNumber)
                .put(resourceId)
                .make(), LogConstants.LOG_LEVEL_INFO);
        return null;
    }

    private Object mLock = new Object();
    private int mReceiptNumber = -1;
    private boolean mStateChanged = false;
    private boolean mNeedCancel = false;

    public void needCancel() {
        synchronized (mLock) {
            mNeedCancel = true;
            tryCancelPopup();
        }
    }

    private void tryCancelPopup() {
        if (mNeedCancel && mStateChanged) {
            try {
                PopupManager.getInstance().cancel(mReceiptNumber, false);
                mReceiptNumber = -1;
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGDID_LSVPP_CANCEL_POPUP_REMOTE_EXCEPTION)
                                .make(), LogConstants.LOG_LEVEL_WARN);
            }
        }
    }

};
