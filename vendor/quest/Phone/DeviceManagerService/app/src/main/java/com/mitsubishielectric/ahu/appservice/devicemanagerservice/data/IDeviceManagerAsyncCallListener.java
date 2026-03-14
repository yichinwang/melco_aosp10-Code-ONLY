
/**
 * @file        IDeviceManagerAsyncCallListener.java
 * @brief       This file handles the callback from connection policy manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

/**
 * @brief This file handles the callback from connection policy manager.
 */
public interface IDeviceManagerAsyncCallListener {

    /**
     *  @brief Method to change the profile enable/disable status on the basis of deviceId
     *  @param deviceId : Device address from DeviceData
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    void changeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus, boolean isFromSettings);

    /**
     * @brief Method to set MultiPhoneSupport option
     * @param status : True if MultiPhone support enable otherwise false
     */
    void setMultiPhoneSupport(boolean status);

    /**
     * @brief Add projection start event to Handler
     * @param connectionManagerId : Connection Manager Id.
     * @param profileType : profile type.
     */
    void startProjectionWithId(int connectionManagerId, int profileType);

    /**
     * @brief Function to disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    void disconnectDevice(String deviceId, int profile);
}


