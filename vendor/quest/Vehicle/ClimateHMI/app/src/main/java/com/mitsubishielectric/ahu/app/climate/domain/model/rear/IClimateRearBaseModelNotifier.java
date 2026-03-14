/**
 * @file        IClimateRearBaseModelNotifier.java
 * @brief       IClimateRearBaseModelNotifier notifier class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

/**
 * @brief Interface class for the base model notifier.*/
public interface IClimateRearBaseModelNotifier {

    /**
     * @breif Method to update the rear power status change.
     * @param status current status.
     */
    void onRearPowerStatusChanged(int status);

    /**
     * @brief Method to update rear blower status.
     * @param status : current status.
     */
    void onClimateRearBlowerStatusChange(int status);
}
