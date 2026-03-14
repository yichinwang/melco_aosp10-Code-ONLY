/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ACVCPUS_SEND_A_CALL_VCPU_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about A-Call status change */
public final class ACallStatusCpuComSender implements IACallStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public ACallStatusCpuComSender(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "ACallStatusCpuComSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ACallStatusCpuComSender: cpuComSender is null");
    }

    @Override
    public void onACallStatusChanged(EACallStatus status) {
        MLog.i(ISM_FUNCTION_ID, ACVCPUS_SEND_A_CALL_VCPU_COMMAND, status.toString());
        mCpuComSender.sendCommand(mCpuCommandFactory.createACallStatusCommand(status));
    }
}
