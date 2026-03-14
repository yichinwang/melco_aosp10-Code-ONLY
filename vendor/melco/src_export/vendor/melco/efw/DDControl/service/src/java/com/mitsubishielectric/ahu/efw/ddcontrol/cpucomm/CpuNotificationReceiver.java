/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public interface CpuNotificationReceiver {
    void notify(CpuCommand command);
}
