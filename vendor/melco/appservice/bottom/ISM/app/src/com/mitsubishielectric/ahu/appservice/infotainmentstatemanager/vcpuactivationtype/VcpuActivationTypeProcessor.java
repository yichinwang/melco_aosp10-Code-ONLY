/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VATP_VCPU_ACTIVATION_TYPE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VATP_VCPU_ACTIVATION_TYPE_IGNORED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class is responsible for process notification from V-Cpu about V-Cpu activation type.
 * Notification will be processed only after call {@link this#allowVcpuActivationTypeNotification}
 * method.
 */
public final class VcpuActivationTypeProcessor implements IVcpuActivationTypeProcessor {

    private List<IVcpuActivationTypeUpdateListener> mListeners;
    private EVcpuActivationType mActivationType = null;
    private boolean isNotificationAllowed;

    public VcpuActivationTypeProcessor(List<IVcpuActivationTypeUpdateListener> listeners) {
        mListeners =
                new ArrayList<>(
                        Objects.requireNonNull(
                                listeners,
                                "ISM.VcpuActivationTypeProcessor: IVcpuActivationTypeUpdateListeners should"
                                        + "be not null"));
    }

    @Override
    public synchronized void onVcpuActivationTypeNotification(EVcpuActivationType type) {
        if (!isNotificationAllowed) {
            MLog.i(ISM_FUNCTION_ID, VATP_VCPU_ACTIVATION_TYPE_IGNORED, type.toString());
        } else if (mActivationType != type) {
            MLog.i(ISM_FUNCTION_ID, VATP_VCPU_ACTIVATION_TYPE, type.toString());
            mActivationType = type;

            for (IVcpuActivationTypeUpdateListener listener : mListeners) {
                listener.vcpuActivationTypeChange(type);
            }
        }
    }

    @Override
    public synchronized void allowVcpuActivationTypeNotification() {
        isNotificationAllowed = true;
    }
}
