/**
 * @file IRovHmiNotifier.java
 * @brief Interface implementation for hmi broadcast.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

/**
 * @brief Interface implementation for hmi broadcast.
 */
public interface IRovHmiNotifier {
    /**
     * @param code - variable holds the error type.
     * @brief Method for send error message to hmi.
     */
    void errorMessageToHmi(int code);

    /**
     * @param progress      - variable holds the progress value.
     * @param remainingTime - variable holds the progress value.
     * @param estimatedTime - variable holds the progress value.
     * @brief Method for send progress message to hmi.
     */
    void progressMessageToHmi(int progress, int remainingTime, int estimatedTime);

    /**
     * @param text - variable holds the update information.
     * @brief Method for send update complete message to hmi.
     */
    void updateCompleteToHmi(String text);

    /**
     * @brief Method for send reboot request to hmi.
     */
    void updateRebootToHmi();

    /**
     * @param delayProhibited         - variable holds the value forced update data.
     * @param mVehicleLineConfigValue Vehicle line configuration value.
     * @brief Method for send update request events to hmi.
     */
    void updateRequestToHmi(int delayProhibited, int mVehicleLineConfigValue);

    /**
     * @brief Method for send close status to hmi.
     */
    void sendCloseStatusToHmi();

    /**
     * @param connectionStatus - variable holds the connection information.
     * @brief Method for send tbm connection status to hmi.
     */
    void sendConnectionStatusToHmi(boolean connectionStatus);

    /**
     * @param estTime -> Int Estimated Time
     * @brief Method for sending estimated time to HMI
     */
    void estimatedTimeToHmi(int estTime);

    /**
     * @brief Method for send vehicle model value to hmi.
     */
    void updateVehicleModelValueToHmi(int vehicleModelConfigValue);
}
