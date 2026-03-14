/**
 * @file       IVehicleCpuComServiceListener.java
 * @brief      IVehicleCpuComServiceListener notifies the values received from CpuComService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom;

public interface IVehicleCpuComServiceListener {

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, boolean value);

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, int value);

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, String[] value);

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, byte[] value);
}
