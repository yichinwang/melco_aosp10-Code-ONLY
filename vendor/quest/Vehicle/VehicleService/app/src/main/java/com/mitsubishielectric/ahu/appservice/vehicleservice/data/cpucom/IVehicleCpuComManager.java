/**
 * @file       IVehicleCpuComManager.java
 * @brief      Interface implementation for VehicleCpuComManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * @brief Interface implementation for VehicleCpuComManager.
 */
public interface IVehicleCpuComManager {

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

    /**
     * @brief Interface to subscribe for VehicleCpuComService Notification
     * @param vehicleCpuComServiceListener : Instance of IVehicleCpuComServiceListener.
     */
    void subscribeVehicleCpuComListener(IVehicleCpuComServiceListener vehicleCpuComServiceListener);

    /**
     * @brief Interface to get Notification related to EtService from CpuComService.
     */
    void getEtNotification();

    /**
     * @brief Interface to get Notification related to TripService from CpuComService.
     */
    void getTripNotification();

    /**
     * @brief Interface to get Notification related to VsmService from CpuComService.
     */
    void getVsmNotification();
}
