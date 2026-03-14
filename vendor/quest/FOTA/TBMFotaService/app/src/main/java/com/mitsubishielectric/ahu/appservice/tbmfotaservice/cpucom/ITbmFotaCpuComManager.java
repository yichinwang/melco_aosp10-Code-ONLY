/**
 * @file       ITbmFotaCpuComManager.java
 * @brief      Interface implementation for TbmFotaCpuComManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief Interface implementation for FotaCpuComManager.
 */
public interface ITbmFotaCpuComManager {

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
