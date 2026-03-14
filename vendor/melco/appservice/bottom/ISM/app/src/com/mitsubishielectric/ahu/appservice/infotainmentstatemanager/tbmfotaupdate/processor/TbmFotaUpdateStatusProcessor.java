/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFSU_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/**
 * This class process notifications about tbm fota update status changes and notify internal
 * listeners
 */
public final class TbmFotaUpdateStatusProcessor
        implements ITbmFotaUpdateStatusProcessor, IVehiclePowerServiceStateListener {

    private final List<ITbmFotaUpdateStatusProcessorListener> mListeners;
    private ETbmFotaUpdateStatus mTbmFotaUpdateStatus = ETbmFotaUpdateStatus.NOT_AVAILABLE;

    public TbmFotaUpdateStatusProcessor(List<ITbmFotaUpdateStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "TbmFotaUpdateStatusProcessor: " + "list of listeners contains null");
        }
    }

    /**
     * Method to be called when TbmFotaUpdate status changes
     *
     * @param status, new TbmFotaUpdate status
     */
    public synchronized void onTbmFotaUpdateStatusNotification(ETbmFotaUpdateStatus status) {
        if (status != mTbmFotaUpdateStatus) {
            mTbmFotaUpdateStatus = status;
            MLog.i(ISM_FUNCTION_ID, TFSU_NEW_STATUS, status.toString());

            for (ITbmFotaUpdateStatusProcessorListener listener : mListeners) {
                try {
                    listener.onTbmFotaUpdateStatusNotification(status);
                } catch (Exception e) {
                    logException(TFSU_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /** This method allows to set up transition parameter TBM FOTA Update status as NOT_AVAILABLE */
    @Override
    public synchronized void onAppStop() {
        final ETbmFotaUpdateStatus tbmFotaUpdateStatus = ETbmFotaUpdateStatus.NOT_AVAILABLE;
        MLog.i(ISM_FUNCTION_ID, TFSU_APP_STOP, tbmFotaUpdateStatus.toString());
        onTbmFotaUpdateStatusNotification(tbmFotaUpdateStatus);
    }

    @Override
    public void onAppResume() {}
}
