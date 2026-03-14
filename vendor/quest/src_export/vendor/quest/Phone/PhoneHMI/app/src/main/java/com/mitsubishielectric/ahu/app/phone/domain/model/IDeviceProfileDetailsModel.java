
/**
 * @file       IProfileDetailsModel.java
 * @brief      Interface class used to get profile status change.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief Interface class used to get profile status change.
 */
public interface IDeviceProfileDetailsModel {

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    void onHfpStatusChanged(String deviceId, int status);

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    void onA2dpStatusChanged(String deviceId, int status);

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : AVRCP status.
     * @param deviceId : Paired device details.
     */
    void onAvrcpStatusChanged(String deviceId, int status);

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param status : Projection status.
     * @param deviceId : Paired device details.
     * @param projectionType : Type of Projection.
     */
    void onProjectionStatusChanged(String deviceId, int status, int projectionType);

}


