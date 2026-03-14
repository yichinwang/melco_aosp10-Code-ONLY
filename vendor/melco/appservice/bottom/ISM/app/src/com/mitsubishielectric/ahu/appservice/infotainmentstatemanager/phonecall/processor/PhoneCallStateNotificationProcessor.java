/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PCSNP_NOTIF_STATE_OK;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class processes 'phone call state changed' notification from V-CPU. Notifies listeners about
 * new phone call state
 */
public final class PhoneCallStateNotificationProcessor
        implements IPhoneCallStateNotificationProcessor, IVcpuActivationTypeListener {
    private List<IPhoneCallStateProcessorListener> mCallStateListeners = new ArrayList<>();
    private EVcpuActivationType mVcpuType;

    public void addListener(IPhoneCallStateProcessorListener listener) {
        mCallStateListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "PhoneCallStateNotificationProcessor(): "
                                + "IPhoneCallStateProcessorListener is NULL."));
    }

    @Override
    public synchronized void onPhoneCallStateNotification(EPhoneCallState callState) {
        if (mVcpuType != EVcpuActivationType.PBL) {
            for (IPhoneCallStateProcessorListener listener : mCallStateListeners) {
                listener.onPhoneCallStateChanged(callState);
            }
            MLog.i(ISM_FUNCTION_ID, PCSNP_NOTIF_STATE_OK, callState.toString());
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onPhoneCallStateNotification(EPhoneCallState.NOT_ACTIVE);
            mVcpuType = vcpuActivationType;
        }
    }
}
