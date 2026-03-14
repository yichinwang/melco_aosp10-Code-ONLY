/**
 * @file        IProfileConnectionStatus.java
 * @brief       Interface used to inform various profile connection status to
 *              corresponding ConnectionManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;


/**
 * @brief This interface contains the methods to notify profile
 *        connection status to corresponding ConnectionManager class
 */
public interface IProfileConnectionStatus {
    /**
     * @brief Callback invoked when there is a change in the profile connection status
     * @param profile : Profile whose state is changed
     * @param status : Current profile connection status
     * @param deviceId : Device address.
     */
    void onProfileStatusChanged(int profile, int status, String deviceId);

}
