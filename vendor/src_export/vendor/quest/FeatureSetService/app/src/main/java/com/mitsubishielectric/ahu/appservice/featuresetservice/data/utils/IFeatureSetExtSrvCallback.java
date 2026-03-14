/**
 * @file      IFeatureSetExtSrvCallback.java
 * @brief     This is the interface which contains all the notifications which is
 *            passing by extended service manager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

/**
 * @brief Interfaces for the extended service notifications to feature set service.
 */
public interface IFeatureSetExtSrvCallback {

    /**
     * @brief This method will notify when the extended service connected.
     */
    void onExtServiceConnected();

    /**
     * @brief This method will notify when the extended service disconnected.
     */
    void onExtServiceDisconnected();
}
