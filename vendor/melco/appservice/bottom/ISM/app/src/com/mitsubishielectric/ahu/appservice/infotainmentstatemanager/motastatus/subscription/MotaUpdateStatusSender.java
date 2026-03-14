/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.MOTAUS_SS_NEW_STATUS_SENT;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to MOTA Update Status change and notifies the VCPU about the change sending
 * the command 0x858F the type 0x12.
 */
public final class MotaUpdateStatusSender implements IMotaStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public MotaUpdateStatusSender(ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ISM. MotaUpdateStatusSender: CpuComSender pointer is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. MotaUpdateStatusSender: CpuComFactory pointer is null");
    }

    @Override
    public synchronized void onMotaStatusChanged(EMotaUpdateStatus motaUpdateStatus) {
        CpuCommand cpuCmd = mCpuComFactory.createMotaUpdateCommand(motaUpdateStatus);
        mCpuComSender.sendCommand(cpuCmd);
        MLog.i(ISM_FUNCTION_ID, MOTAUS_SS_NEW_STATUS_SENT, motaUpdateStatus.toString());
    }
}
