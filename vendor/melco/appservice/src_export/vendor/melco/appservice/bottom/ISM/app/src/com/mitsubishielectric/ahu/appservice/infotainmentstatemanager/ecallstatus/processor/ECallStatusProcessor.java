/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECSP_NEW_ECALL_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** Notifies listeners about E-Call status change */
public final class ECallStatusProcessor
        implements IECallStatusProcessor, IVcpuActivationTypeListener {
    private final List<IECallStatusProcessorListener> mListeners;
    private EECallStatus mStatus = EECallStatus.OFF;
    private EVcpuActivationType mVcpuType;

    public ECallStatusProcessor(List<IECallStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ECallStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onECallStatusNotification(EECallStatus status) {
        if (mVcpuType != EVcpuActivationType.PBL && status != mStatus) {
            mStatus = status;
            MLog.i(ISM_FUNCTION_ID, ECSP_NEW_ECALL_STATUS, status.toString());

            for (IECallStatusProcessorListener listener : mListeners) {
                try {
                    listener.onECallStatusChanged(status);
                } catch (Exception e) {
                    logException(ECSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onECallStatusNotification(EECallStatus.OFF);
            mVcpuType = vcpuActivationType;
        }
    }
}
