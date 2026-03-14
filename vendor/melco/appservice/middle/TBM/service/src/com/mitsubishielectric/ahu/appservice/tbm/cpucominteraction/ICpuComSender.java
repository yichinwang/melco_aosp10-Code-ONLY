/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * ICpuComSender interface serve to sending CpuCommands for CpuComService.
 */
public interface ICpuComSender {

    /**
     * @param cpuCommand a cpu command
     */
    void sendCommand(CpuCommand cpuCommand);
}
