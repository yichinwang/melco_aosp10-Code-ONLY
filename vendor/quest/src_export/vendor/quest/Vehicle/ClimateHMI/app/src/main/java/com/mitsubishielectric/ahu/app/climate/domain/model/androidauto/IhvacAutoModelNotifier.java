/**
 * @file       IhvacAutoModelNotifier.java
 * @brief      IhvacAutoModelNotifier model class to provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

/**
 * @breif Interface class to provide the structure.
 */
public interface IhvacAutoModelNotifier {

    /**
     * @brief Method to gets notified on service connected.
     */
    void onAvailibilityUpdate(int status);

    /**
     * @brief Method to gets notified on availibility check completed.
     */
    void onAvailibilityCompleted();

    /**
     * @breif Method to update the power status.
     * @param status Current power status.
     */
    void onHvacPowerStatusUpdate(int status);

    /**
     * @brief Method to gets notified on service dis-connected.
     */
    void onServiceDisConnected();
}
