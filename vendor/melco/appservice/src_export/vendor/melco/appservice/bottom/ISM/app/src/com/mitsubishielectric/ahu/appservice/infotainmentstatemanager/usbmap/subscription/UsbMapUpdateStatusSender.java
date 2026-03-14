/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMUS_SS_NEW_STATUS_SENT;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor.IUsbMapRequestStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to USB Map Update Status change and notifies the VCPU about the change sending
 * the command 0x858F the type 0x13.
 */
public final class UsbMapUpdateStatusSender implements IUsbMapRequestStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public UsbMapUpdateStatusSender(ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender,
                        "ISM. UsbMapUpdateStatusSender: CpuComSender pointer is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. UsbMapUpdateStatusSender: CpuComFactory pointer is null");
    }

    @Override
    public synchronized void onUsbMapRequestStatusChanged(EUsbMapUpdate status) {
        CpuCommand cpuCmd = mCpuComFactory.createUsbMapUpdateCommand(status);
        mCpuComSender.sendCommand(cpuCmd);
        MLog.i(ISM_FUNCTION_ID, UMUS_SS_NEW_STATUS_SENT, status.toString());
    }
}
