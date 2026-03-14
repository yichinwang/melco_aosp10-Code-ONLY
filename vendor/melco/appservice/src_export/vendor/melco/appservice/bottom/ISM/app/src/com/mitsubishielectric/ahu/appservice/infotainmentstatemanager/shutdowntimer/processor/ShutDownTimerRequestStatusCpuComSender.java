/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SDTRSCPUS_SEND_E_CALL_VCPU_COMMAND;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about shutdown timer request status change */
public final class ShutDownTimerRequestStatusCpuComSender
        implements IShutDownTimerRequestStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public ShutDownTimerRequestStatusCpuComSender(
            ICpuComSender mCpuComSender, ICpuCommandFactory mCpuCommandFactory) {
        this.mCpuComSender =
                Objects.requireNonNull(
                        mCpuComSender,
                        "ShutDownTimerRequestStatusCpuComSender: cpuComSender is null");
        this.mCpuCommandFactory =
                Objects.requireNonNull(
                        mCpuCommandFactory,
                        "ShutDownTimerRequestStatusCpuComSender: cpuComFactory is null");
    }

    @Override
    public void onShutDownTimerRequestStatusChanged(
            EShutDownTimerRequest shutDownTimerRequestStatus) {
        MLog.i(
                ISM_FUNCTION_ID,
                SDTRSCPUS_SEND_E_CALL_VCPU_COMMAND,
                shutDownTimerRequestStatus.toString());
        mCpuComSender.sendCommand(
                mCpuCommandFactory.createShutDownTimerRequestStatusCommand(
                        shutDownTimerRequestStatus));
    }
}
