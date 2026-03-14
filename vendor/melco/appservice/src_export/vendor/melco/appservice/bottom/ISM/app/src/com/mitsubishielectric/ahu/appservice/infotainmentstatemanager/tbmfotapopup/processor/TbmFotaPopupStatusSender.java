/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPSS_SEND_NEW_STATUS;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to TBM FOTA Popup Status change and notifies the VCPU about the change sending
 * the command 0x858F the type 0x15.
 */
public final class TbmFotaPopupStatusSender implements ITbmFotaPopupStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public TbmFotaPopupStatusSender(ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ISM. TbmFotaPopupStatusSender: CpuComSender is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory, "ISM. TbmFotaPopupStatusSender: CpuComFactory is null");
    }

    @Override
    public synchronized void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status) {
        MLog.i(ISM_FUNCTION_ID, TFPSS_SEND_NEW_STATUS, status.toString());
        CpuCommand cpuCmd = mCpuComFactory.createTbmFotaPopupCommand(status);
        mCpuComSender.sendCommand(cpuCmd);
    }
}
