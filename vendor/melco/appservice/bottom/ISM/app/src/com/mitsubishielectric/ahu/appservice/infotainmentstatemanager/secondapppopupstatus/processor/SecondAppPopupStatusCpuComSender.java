/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAPSCPUS_SEND_E_CALL_VCPU_COMMAND;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about second app popup status change */
public final class SecondAppPopupStatusCpuComSender
        implements ISecondAppPopupStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public SecondAppPopupStatusCpuComSender(
            ICpuComSender mCpuComSender, ICpuCommandFactory mCpuCommandFactory) {
        this.mCpuComSender =
                Objects.requireNonNull(
                        mCpuComSender, "SecondAppPopupStatusCpuComSender: cpuComSender is null");
        this.mCpuCommandFactory =
                Objects.requireNonNull(
                        mCpuCommandFactory,
                        "SecondAppPopupStatusCpuComSender: cpuComFactory is null");
    }

    @Override
    public void onSecondAppPopupStatusChanged(ESecondAppPopupStatus secondAppPopupStatus) {
        MLog.i(ISM_FUNCTION_ID, SAPSCPUS_SEND_E_CALL_VCPU_COMMAND, secondAppPopupStatus.toString());
        mCpuComSender.sendCommand(
                mCpuCommandFactory.createSecondAppPopupStatusCommand(secondAppPopupStatus));
    }
}
