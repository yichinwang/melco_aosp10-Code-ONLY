/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VATUL_VCPU_ACTIVATION_TYPE_CHANGE;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class should notify listener if status is pbl */
public final class VcpuActivationTypeUpdateListener implements IVcpuActivationTypeUpdateListener {

    private final IVcpuActivationTypeNotifier mVcpuActivationTypeNotifier;

    public VcpuActivationTypeUpdateListener(
            IVcpuActivationTypeNotifier vcpuActivationTypeNotifier) {
        mVcpuActivationTypeNotifier =
                Objects.requireNonNull(
                        vcpuActivationTypeNotifier,
                        "ISM.VcpuActivationTypeUpdateListener: IVcpuActivationTypeNotifier should be not null");
    }

    @Override
    public void vcpuActivationTypeChange(EVcpuActivationType type) {
        MLog.i(ISM_FUNCTION_ID, VATUL_VCPU_ACTIVATION_TYPE_CHANGE, type.toString());

        if (type == EVcpuActivationType.PBL) {
            mVcpuActivationTypeNotifier.notifyVcpuActivationType(type);
        }
    }
}
