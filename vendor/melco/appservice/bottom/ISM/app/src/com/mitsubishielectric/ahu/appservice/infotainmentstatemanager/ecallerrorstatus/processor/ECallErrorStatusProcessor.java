/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSP_NEW_ECALLERROR_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSP_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallErrorStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** Receives new E-Call Error Status from TBM and notifies the listeners. */
public final class ECallErrorStatusProcessor
        implements IECallErrorStatusProcessor, IVehiclePowerServiceStateListener {
    private final List<IECallErrorStatusProcessorListener> mListeners;
    private EECallErrorStatus mStatus = EECallErrorStatus.OFF;

    public ECallErrorStatusProcessor(List<IECallErrorStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ECallErrorStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onECallErrorStatusNotification(EECallErrorStatus status) {
        if (status != mStatus) {
            mStatus = status;
            MLog.i(ISM_FUNCTION_ID, ECERRORSP_NEW_ECALLERROR_STATUS, status.toString());

            for (IECallErrorStatusProcessorListener listener : mListeners) {
                try {
                    listener.onECallErrorStatusChanged(status);
                } catch (Exception e) {
                    logException(ECERRORSP_NOTIFY_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    @Override
    public synchronized void onAppStop() {
        MLog.i(ISM_FUNCTION_ID, ECERRORSP_APP_STOP);
        onECallErrorStatusNotification(EECallErrorStatus.OFF);
    }

    @Override
    public void onAppResume() {}
}
