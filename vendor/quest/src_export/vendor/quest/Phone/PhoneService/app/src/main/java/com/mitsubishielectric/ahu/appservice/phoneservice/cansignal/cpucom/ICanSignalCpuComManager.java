/**
 * @file       ICanSignalCpuComManager.java
 * @brief      Interface implementation for CANSignalCpuComManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief Interface implementation for CANSignalCpuComManager.
 */
public interface ICanSignalCpuComManager {

    /**
     * @brief Method to send command to CpuComService.
     * @param cmd : Cpu command.
     */
    void sendCommand(CpuCommand cmd);

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    void setCpuComBinder(IBinder service);

}
