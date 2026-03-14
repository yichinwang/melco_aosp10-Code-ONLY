/**
 * @file IInfotainmentStateManager.java
 * @brief IInfotainmentStateManager is the interface to notify the changes in TLM Status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment;

/**
 * @brief IInfotainmentStateManager is the interface to notify the changes in TLM Status.
 */
public interface IInfotainmentStateManager {

    /**
     * @brief Method to get the TLM status.
     * @return int : system current state.
     */
    boolean getTlmStatus();

    /**
     * @brief Method to get the TLM status.
     */
    void subscribe();

    /**
     * @brief Method to get the TLM status.
     */
    void unsubscribe();
}
