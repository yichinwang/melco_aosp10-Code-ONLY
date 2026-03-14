/**
 * @file       IEtServiceManager.java
 * @brief      IEtServiceManager is the interface implementation of EtServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceListener;

/**
 * @brief IEtServiceManager is the interface implementation of EtServiceManager.
 */
public interface IEtServiceManager {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

    /**
     * @brief  This interface provides value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @return int : Value of the kind.
     */
    int getStatus(int kind);

    /**
     * @brief  This interface subscribes the listener of IEtServiceListener.
     * @param  listener : Instance of IEtServiceListener.
     */
    void subscribeEtServiceListener(IEtServiceListener listener);

    /**
     * @brief  This interface unsubscribes the listener of IEtServiceListener.
     * @param  listener : Instance of IEtServiceListener.
     */
    void unsubscribeEtServiceListener(IEtServiceListener listener);
}
