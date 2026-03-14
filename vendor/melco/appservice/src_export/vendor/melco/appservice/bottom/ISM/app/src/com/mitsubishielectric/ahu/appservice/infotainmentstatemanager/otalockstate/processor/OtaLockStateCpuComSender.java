/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLVCPUS_SEND_OTA_LOCK_VCPU_COMMAND;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Sends command to V-CPU about OTA lock state change */
public class OtaLockStateCpuComSender implements IOtaLockStateProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public OtaLockStateCpuComSender(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "OtaLockStateCpuComSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "OtaLockStateCpuComSender: cpuComSender is null");
    }

    @Override
    public void onOtaLockStateChanged(EOtaLockState state) {
        MLog.i(ISM_FUNCTION_ID, OLVCPUS_SEND_OTA_LOCK_VCPU_COMMAND, state.toString());
        mCpuComSender.sendCommand(mCpuCommandFactory.createOtaLockStateCommand(state));
    }
}
