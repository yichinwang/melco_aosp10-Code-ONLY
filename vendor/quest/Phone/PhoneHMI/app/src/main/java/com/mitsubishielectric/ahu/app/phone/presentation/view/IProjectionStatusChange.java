/**
 * @file      IProjectionStatusChange.java
 * @brief     Interface to transfer projection status
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abins Shaji
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface to transfer projection status
 */
public interface IProjectionStatusChange {

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType);
}
