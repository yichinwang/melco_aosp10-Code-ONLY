/**
 * @file IRovFotaCpuComManager.java
 * @brief Interface implementation for RovFotaCpuComManager class.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief Interface implementation for FotaCpuComManager.
 */
public interface IRovFotaCpuComManager {

    /**
     * @param cmd : Cpu command.
     * @brief Method to send command to CpuComService.
     */
    void sendCommand(CpuCommand cmd);

    /**
     * @param service : Binder instance of CpuComService.
     * @brief Method to set binder of CpuComService.
     */
    void setCpuComBinder(IBinder service);

}
