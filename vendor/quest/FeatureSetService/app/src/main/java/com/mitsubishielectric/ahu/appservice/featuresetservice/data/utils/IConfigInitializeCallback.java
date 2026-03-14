/**
 * @file      IConfigInitializeCallback.java
 * @brief     This is the interface which contains methods to return the status
 *            regarding vehicle configuration initialization
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

/**
 * @brief Interfaces for the configuration fetch status
 */
public interface IConfigInitializeCallback {

    /**
     * @brief This method will notify when the vehicle configuration is initialized.
     */
    void onConfigInitialized();

    /**
     * @brief This method will notify when the initialization is failed.
     */
    void onConfigfailed();
}
