/**
 * @file       IVehicleCpuComManager.java
 * @brief      Interface implementation for VehicleCpuComManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.List;

/**
 * @brief Interface implementation for VehicleCpuComManager.
 */
public interface IVehicleCpuComManager {

    /**
     * @brief This interface is used to notify listeners that CpuComService Binder is received.
     * @param cpuComBinderReceiver : Instance of ICpuComBinderReceiver.
     */
    void registerCpuComBinderListener(ICpuComBinderReceiver cpuComBinderReceiver);

    /**
     * @brief Method to send command to CpuComService.
     * @param cmd : Cpu command.
     */
    void sendCommand(CpuCommand cmd);

    /**
     * @brief Method to subscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    void subscribe(CpuCommand cmd, ICpuComServiceListener callback);

    /**
     * @brief Method to subscribe list of command for CpuComService.
     * @param cmdList : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    void subscribeList(List<CpuCommand> cmdList, ICpuComServiceListener callback);

    /**
     * @brief Method to subscribe error listener for CpuComService.
     * @param callback : Instance of Cpu com service error listener.
     */
    void subscribeError(ICpuComServiceErrorListener callback);

    /**
     * @brief Method to unsubscribe command for CpuComService.
     * @param cmd : Cpu command.
     * @param callback : Instance of Cpu com service listener.
     */
    void unsubscribe(CpuCommand cmd, ICpuComServiceListener callback);

    /**
     * @brief Method to set binder of CpuComService.
     * @param service : Binder instance of CpuComService.
     */
    void setCpuComBinder(IBinder service);
}
