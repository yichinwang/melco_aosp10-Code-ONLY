/**
 * @file        ICpuCommunicationManager.java
 * @brief       This ICpuCommunicationManager class is defines communication between vcpu and mcpu.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public interface ICpuCommunicationManager {

    /**
     * @param cpuComManagerBinder : cpuComManagerBinder used
     */
    void startSubcription(IBinder cpuComManagerBinder);

    /**
     * @param cmd : Cpu command.
     * @brief Method to send command to CpuComService.
     */
    void sendCommand(CpuCommand cmd);

    /**
     * @param cpuComServiceListener : Instance of ICpuComServiceListener.
     * @brief Interface to subscribe for VehicleCpuComService Notification
     */
    void subscribeVehicleCpuComListener(IPersonalAccountCpuComServiceListener cpuComServiceListener);

    /**
     * @brief Interface to get Notification related to Memory seat from CpuComService.
     */
    void getMemorySeatNotification();

    /**
     * @brief Interface to send Memory seat activation request to CpuComService.
     * @param seatPosData : seat position
     */
    void sendMemorySeatActivationRequest(int seatPosData);

    /**
     * @brief Interface to send clear personal data request to CpuComService.
     */
    void sendClearPersonalDataReq();

    /**
     * @brief Interface to send reset data request for Clear and Restore to CpuComService.
     */
    void sendResetForClearRestore();

    /**
     * @brief Interface to send clear personal data request to CpuComService.
     */
    void sendRestoreSettingstoDefaultReq();

    /**
     * @brief Interface to send battery reset request to CpuComService.
     */
    void sendBatteryResetReq();

    /**
     * @brief Interface to send PA Profile Management Request to CpuComService.
     */
    void sendPersonalAccountProfileManagementReq(int operation, int value);

    /**
     * @brief Interface to clear listners.
     */
    void clearVehicleCpuComListener();
}
