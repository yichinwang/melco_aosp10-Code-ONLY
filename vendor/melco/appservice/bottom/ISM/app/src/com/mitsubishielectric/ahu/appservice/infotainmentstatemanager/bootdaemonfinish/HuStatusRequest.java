/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonfinish;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;

/**
 * This class is responsible for sending HU status request to V-CPU after receiving 'BootDaemon
 * finished' notification
 */
public final class HuStatusRequest implements IBootDaemonStatusProcessorListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;

    public HuStatusRequest(ICpuComSender cpuComSender, ICpuCommandFactory cpuComFactory) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender, "ISM. HuStatusRequest: " + "CpuComSender parameter is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. HuStatusRequest: " + "CpuComFactory parameter is null");
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        CpuCommand cpuCmd = mCpuComFactory.createMainHuStatusRequestCommand();
        mCpuComSender.sendCommand(cpuCmd);
    }
}
