/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSP_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/**
 * This class process notifications about tbm fota popup display status changes and notify internal
 * listeners
 */
public final class TbmFotaPopupStatusProcessor implements ITbmFotaPopupStatusProcessor {

    private final List<ITbmFotaPopupStatusProcessorListener> mListeners;
    private ETbmFotaPopupStatus mTbmFotaPopupStatus = ETbmFotaPopupStatus.HIDE;

    public TbmFotaPopupStatusProcessor(List<ITbmFotaPopupStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. TbmFotaPopupStatusProcessor: " + "list of listeners contains null");
        }
    }

    /**
     * Method to be called when TbmFotaPopup status changes
     *
     * @param status, new TbmFotaPopup status
     */
    public void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status) {
        if (status != mTbmFotaPopupStatus) {
            mTbmFotaPopupStatus = status;
            MLog.i(ISM_FUNCTION_ID, TFPSP_NEW_STATUS, status.toString());

            for (ITbmFotaPopupStatusProcessorListener listener : mListeners) {
                try {
                    listener.onTbmFotaPopupStatusNotification(status);
                } catch (Exception e) {
                    logException(TFPSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }
}
