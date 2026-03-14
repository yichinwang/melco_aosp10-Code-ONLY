/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFUS_SS_NEW_STATUS_SENT;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to TBM FOTA Update Status change and notifies the VCPU about the change
 * sending the command 0x858F the type 0x14.
 */
public final class TbmFotaUpdateStatusSender implements ITbmFotaUpdateStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public TbmFotaUpdateStatusSender(ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender,
                        "ISM. TbmFotaUpdateStatusSender: CpuComSender pointer is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. TbmFotaUpdateStatusSender: CpuComFactory pointer is null");
    }

    @Override
    public synchronized void onTbmFotaUpdateStatusNotification(ETbmFotaUpdateStatus status) {
        CpuCommand cpuCmd = mCpuComFactory.createTbmFotaUpdateCommand(status);
        mCpuComSender.sendCommand(cpuCmd);
        MLog.i(ISM_FUNCTION_ID, TFUS_SS_NEW_STATUS_SENT, status.toString());
    }
}
