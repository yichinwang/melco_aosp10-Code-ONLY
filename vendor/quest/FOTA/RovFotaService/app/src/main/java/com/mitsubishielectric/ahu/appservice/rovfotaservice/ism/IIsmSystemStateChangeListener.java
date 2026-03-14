/**
 * @file IIsmSystemStateChangeListener.java
 * @brief IIsmSystemStateChangeListener notifies the values received from
 * ISM System State Change.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.ism;

/**
 * @brief Interface implementation for IsmSystemStateChanged.
 */
public interface IIsmSystemStateChangeListener {

    /**
     * @brief Method to send timed state status to Rov fota service.
     */
    void onIsmSystemStateChanged();

    /**
     * @brief Method to send ISM Service connection status to Tbm fota service.
     */
    void onIsmServiceConnected();
}
