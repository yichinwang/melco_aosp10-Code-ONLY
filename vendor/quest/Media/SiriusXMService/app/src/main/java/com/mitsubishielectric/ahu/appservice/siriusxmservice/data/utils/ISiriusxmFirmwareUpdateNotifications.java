/*
 * @file      ISiriusxmFirmwareUpdateNotifications.java
 * @brief     Callback to be defined for firmware update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

/**
 * @brief Callback to be defined for firmware update.
 */
interface ISiriusxmFirmwareUpdateNotifications {

    /**
     * @brief This callback is defined to get the progress of firmware update.
     * @param progress : Progress int value (range 0 - 100).
     */
    void onProgressUpdate(int progress);

    /**
     * @brief This callback is defined to get the status of firmware update.
     * @param status : Status int value (defined under SiriusxmConstants.FirmwareUpdateStatus).
     */
    void onStatusUpdate(int status);

}