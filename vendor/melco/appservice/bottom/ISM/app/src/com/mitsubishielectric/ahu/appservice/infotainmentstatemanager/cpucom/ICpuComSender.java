package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/** This interface should be use in case if unit needs to send CpuCommand to V-Cpu using CpuCom */
public interface ICpuComSender {
    /**
     * Sends CpuCommand provided to V-Cpu
     *
     * @param cpuCommand CpuCommand with custom data
     */
    void sendCommand(CpuCommand cpuCommand);
}
