/**
 * @file       IUtil.java
 * @brief      IUtil interface class to provide the Util class structure.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.os.Message;

/**
 * @breif Class to provide the structure.
 */
interface IUtil {

    /**
     * @breif Method to get the next level for the level 3 and level 1.
     *        Level three case we need to show Off-High-Mid-Low
     *        for level one case Off-On
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    int getNextMode(int currentMode, int maxLevel);

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    int getLevelTwoNextMode(int currentMode);

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    int getLevelOneNextMode(int currentMode);

    /**
     * @breif Method to provide the value details according to different working condition.
     * @param isAvailable Feature is available or not.
     * @param isEnable Feature is enable or not.
     * @param status Current feature status.
     * @return Evaluated status value.
     */
    int reEvaluateStatus(boolean isAvailable, boolean isEnable, int status);

    /**
     * @breif Method to prepare the message body with the given input.
     * @param controlItemId Control item id.
     * @param controlLevel Control max level.
     * @param currentStatus Current status.
     * @param seatPosition Driver seat position.
     */
    Message createMessageBody(int controlItemId, int controlLevel,
                                      int currentStatus, int seatPosition);

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    boolean controlAvailability();

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    boolean controlWorkingStatus();

    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    boolean checkHeatedSeatEnableStatus(int zone);

    /**
     * @brief Method to  check the feature is enable or not.
     * @param zone Current zone.
     * @return True or false.
     */
    boolean checkVentedSeatEnableStatus(int zone);

    /**
     * @brief Method to  check the feature is enable or not.
     * @return True or false.
     */
    boolean checkStaringEnableStatus();

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    boolean checkComfortAvailability(int featureId);

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    boolean isValidSeatImageStatus(int status, int maxLevel);

    /**
     * @breif Method to check the comfort feature availability.
     * @return Available or not.
     */
    boolean isValidSteeringImageStatus(int status, int maxLevel);
}
