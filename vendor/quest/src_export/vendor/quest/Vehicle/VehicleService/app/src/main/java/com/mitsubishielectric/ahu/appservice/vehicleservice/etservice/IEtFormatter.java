/**
 * @file       IEtFormatter.java
 * @brief      IEtFormatter is the interface implementation of EtFormatter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import android.content.Context;

/**
 * @brief IEtFormatter is the interface implementation of EtFormatter.
 */
public interface IEtFormatter {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

    /**
     * @brief Interface to subscribe for VehiclePwrManager notification.
     */
    void subscribeVehiclePwrListener();

    /**
     * @brief Interface to subscribe for VehicleCfgManager notification.
     */
    void subscribeVehicleCfgListener();

    /**
     * @brief This method subscribe to the listeners of CpuComService.
     */
    void subscribeCpuComListener();

    /**
     * @brief This method subscribe to the listeners of IpcInterfaceManager.
     */
    void subscribeIpcInterfaceListener();

    /**
     * @brief  This interface subscribes the listener of IEtFormatDataChangeNotify.
     * @param  listener : Instance of IEtFormatDataChangeNotify.
     */
    void subscribeEtFormatListener(IEtFormatDataChangeNotify listener);

    /**
     * @brief  This interface unsubscribes the listener of IEtServiceListener.
     * @param  listener : Instance of IEtFormatDataChangeNotify.
     */
    void unsubscribeEtFormatListener(IEtFormatDataChangeNotify listener);

    /**
     * @brief This interface notifies the change in value.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     */
    void notifyStatus(int kind, int value);

    /**
     * @brief This interface notifies config value.
     * @param kind : Proxi kind.
     * @param value : Proxi value.
     */
    void notifyConfigValue(String kind, int value);

}
