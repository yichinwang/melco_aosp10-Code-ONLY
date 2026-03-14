/**
 * @file       IEngModeServiceManager.java
 * @brief      IEngModeServiceManager is the interface implementation of EtServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceListener;

/**
 * @brief IEngModeServiceManager is the interface implementation of EtServiceManager.
 */
public interface IEngModeServiceManager {

    /**
     * @brief This method should be called when CpuComService binder is received.
     */
    void onCpuComBinderReceived();

    /**
     * @param kind : Kind constant of EtService.
     * @return String : Value of the kind.
     * @brief This interface provides value of the particular kind.
     */
    String getStatus(int kind);

    /**
     * @brief  This interface sets value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @param  value : value of EtService Kind
     */
    void setStatus(int kind, int value);

    /**
     * @brief This interface subscribes the listener of IEngModeServiceListener.
     * @param listener : Instance of IEngModeServiceListener.
     */
    void subscribe(IEngModeServiceListener listener);

    /**
     * @param listener : Instance of IEngModeServiceListener.
     * @brief This interface subscribes the listener of IEngModeServiceListener.
     */
    void unsubscribe(IEngModeServiceListener listener);

    /**
     * @param kind  : Kind constant of EtService.
     * @param value : Change kind value.
     * @brief This interface notifies the change in kind value.
     */
    void notifyStatus(int kind, String value);

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    void onVehicleConfigServiceBinderReceived();

    /**
     * @brief  This interface set context Value.
     * @param  context : Context value
     */
    void setContext(Context context);
}
