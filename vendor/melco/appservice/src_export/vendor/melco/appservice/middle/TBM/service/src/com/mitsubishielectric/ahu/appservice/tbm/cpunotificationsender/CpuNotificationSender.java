/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;

/**
 * This class creates CpuNotificationSender unit and exposes it's interfaces
 */
public final class CpuNotificationSender {

    private final ICallRequestSender mCallRequestSender;

    public CpuNotificationSender(EArchitectureType architectureType,
            EACallButtonConfig aCallButtonConfig, ICpuComSender cpuComSender) {
        switch (architectureType) {
            case ATL_MI:
                mCallRequestSender = new AtlMiCallRequestSender(
                        cpuComSender, new AtlMiCallCommandFactory());
                break;
            case PNET:
                mCallRequestSender = new PNetCallRequestSender(cpuComSender, aCallButtonConfig);
                break;
            default:
                mCallRequestSender = null;
                break;
        }
    }

    public ICallRequestSender getCallRequestSender() {
        return mCallRequestSender;
    }
}
