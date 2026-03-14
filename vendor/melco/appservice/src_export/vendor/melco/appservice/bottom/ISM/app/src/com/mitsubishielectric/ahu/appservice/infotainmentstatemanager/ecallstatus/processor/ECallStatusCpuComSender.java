/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECVCPUS_SEND_E_CALL_VCPU_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about E-Call status change */
public final class ECallStatusCpuComSender implements IECallStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public ECallStatusCpuComSender(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "ECallStatusCpuComSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ECallStatusCpuComSender: cpuComSender is null");
    }

    @Override
    public void onECallStatusChanged(EECallStatus status) {
        MLog.i(ISM_FUNCTION_ID, ECVCPUS_SEND_E_CALL_VCPU_COMMAND, status.toString());
        mCpuComSender.sendCommand(mCpuCommandFactory.createECallStatusCommand(status));
    }
}
