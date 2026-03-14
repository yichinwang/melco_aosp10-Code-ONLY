/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSP_NEW_MOTA_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** This class processes incoming notification about MOTA status change */
public final class MotaStatusProcessor
        implements IMotaStatusProcessor, IVehiclePowerServiceStateListener {
    private final List<IMotaStatusProcessorListener> mListeners;
    private EMotaUpdateStatus mMotaUpdateStatus = EMotaUpdateStatus.NOT_AVAILABLE;

    public MotaStatusProcessor(List<IMotaStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "MotaStatusProcessor: list of listeners contains " + "null");
        }
    }

    @Override
    public synchronized void onMotaStatusNotification(EMotaUpdateStatus status) {
        if (mMotaUpdateStatus != status) {
            mMotaUpdateStatus = status;
            MLog.i(ISM_FUNCTION_ID, MSP_NEW_MOTA_STATUS, status.toString());
            for (IMotaStatusProcessorListener listener : mListeners) {
                try {
                    listener.onMotaStatusChanged(status);
                } catch (Exception e) {
                    logException(MSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /** This method allows to set up transition parameter MOTA Update status as NOT_AVAILABLE */
    @Override
    public synchronized void onAppStop() {
        final EMotaUpdateStatus motaUpdateStatus = EMotaUpdateStatus.NOT_AVAILABLE;
        MLog.i(ISM_FUNCTION_ID, MSP_APP_STOP, motaUpdateStatus.toString());
        onMotaStatusNotification(motaUpdateStatus);
    }

    @Override
    public void onAppResume() {}
}
