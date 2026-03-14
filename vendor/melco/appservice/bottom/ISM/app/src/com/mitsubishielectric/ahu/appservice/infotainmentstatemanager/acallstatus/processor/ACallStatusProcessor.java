/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACSP_NEW_ACALL_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACSP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IACallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** Notifies listeners about A-Call status change */
public final class ACallStatusProcessor
        implements IACallStatusProcessor, IVcpuActivationTypeListener {
    private final List<IACallStatusProcessorListener> mListeners;
    private EACallStatus mStatus = EACallStatus.OFF;
    private EVcpuActivationType mVcpuType;

    public ACallStatusProcessor(List<IACallStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ACallStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onACallStatusNotification(EACallStatus status) {
        if (mVcpuType != EVcpuActivationType.PBL && status != mStatus) {
            mStatus = status;
            MLog.i(ISM_FUNCTION_ID, ACSP_NEW_ACALL_STATUS, status.toString());

            for (IACallStatusProcessorListener listener : mListeners) {
                try {
                    listener.onACallStatusChanged(status);
                } catch (Exception e) {
                    logException(ACSP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onACallStatusNotification(EACallStatus.OFF);
            mVcpuType = vcpuActivationType;
        }
    }
}
