/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SCCVL_CMD_SENT;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and sends the command "Shutdown
 * cancel completion notification" (710Dh) to VCPU.
 */
public final class ShutdownCancelCompletionVpsListener
        implements IVehiclePowerServiceStateListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public ShutdownCancelCompletionVpsListener(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender,
                        "ISM. ShutdownCancelCompletionVpsListener: CpuComSender pointer is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. ShutdownCancelCompletionVpsListener: CpuComFactory pointer is null");
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {
        CpuCommand cpuCmd = mCpuComFactory.createShutdownCancelCompletionCommand();
        mCpuComSender.sendCommand(cpuCmd);
        MLog.i(ISM_FUNCTION_ID, SCCVL_CMD_SENT);
    }

    @Override
    public void onAppStop() {}

    @Override
    public void onAppResume() {}
}
