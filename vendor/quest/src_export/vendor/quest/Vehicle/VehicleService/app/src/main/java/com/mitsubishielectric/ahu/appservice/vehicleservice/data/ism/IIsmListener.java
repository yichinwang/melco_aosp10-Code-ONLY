/**
 * @file       IIsmListener.java
 * @brief      IIsmListener notifies the values received from ISState.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism;

/**
 * @brief IIsmListener notifies the values received from ISState
 */
public interface IIsmListener {

    /**
     * @brief Interface to notify the received config value.
     * @param kind : setting kind.
     * @param state : kind state value.
     */
    void onIsStateChange(int kind, int state);
}
