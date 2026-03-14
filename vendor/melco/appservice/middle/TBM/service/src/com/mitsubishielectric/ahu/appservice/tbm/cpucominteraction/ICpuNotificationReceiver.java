/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * Callback to be used in CpuCommandHandler for internal subscription on V-Cpu commands
 */
public interface ICpuNotificationReceiver {
    /**
     * callback which will be called when cpucommand for this receiver gets notified from
     * CpuComService
     * @param command CpuCommand command from V-Cpu
     */
    void onCpuCommand(CpuCommand command);
}
