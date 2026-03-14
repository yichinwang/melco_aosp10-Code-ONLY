/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ECERRORSTATUSVCPUS_SEND_E_CALL_ERROR_STAT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about E-Call Error status */
public final class ECallErrorStatusCpuComSender implements IECallErrorStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public ECallErrorStatusCpuComSender(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "ECallErrorStatusCpuComSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ECallErrorStatusCpuComSender: cpuComSender is null");
    }

    @Override
    public void onECallErrorStatusChanged(EECallErrorStatus status) {
        MLog.i(ISM_FUNCTION_ID, ECERRORSTATUSVCPUS_SEND_E_CALL_ERROR_STAT, status.toString());
        mCpuComSender.sendCommand(mCpuCommandFactory.createECallErrorStatusCommand(status));
    }
}
