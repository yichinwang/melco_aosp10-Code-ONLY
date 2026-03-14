/**
 * @file IRearOffModelNotifier.java
 * @brief IRearOffModelNotifier class provides notify interface definitions
 *        of ClimateRearOffModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

/**
 * @brief IClimateFrontModelNotify class provides notify interface definitions
 *        of ClimateFrontModel class.
 */
public interface IRearOffModelNotifier {

    /**
     * @brief Interface to notify change in max defrost status.
     * @param maxDefrostStatus : Changed max defrost status.
     */
    void onMaxDefrostChanged(int maxDefrostStatus);

    /**
     * @brief Interface to notify change in rear defrost status.
     * @param rearDefrostStatus : Changed rear defrost status.
     */
    void onRearDefrostChanged(int rearDefrostStatus);

    /**
     * @brief method to notify change in lock status.
     * @param lockStatus : Changed rear defrost status.
     */
    void onRearLockStateChanged(int lockStatus);
}
