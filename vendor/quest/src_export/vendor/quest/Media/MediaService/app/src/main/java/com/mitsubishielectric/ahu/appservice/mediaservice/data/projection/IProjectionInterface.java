/**
 * @file        IProjectionInterface.java
 * @brief       This is an interface that contains general functionality of Projection Manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;

/**
 * @brief IProjectionInterface is an interface for general functionality of Projection Manager
 */
public interface IProjectionInterface extends ISourceBase {

    /**
     * @brief Method to show projection for device mirroring screen.
     */
    void showProjection();

    /**
     * @brief Method that invoked if the projection type is not car Play.
     */
    void hidPlay();

    /**
     * @brief Method to change source to projection device is not connected.
     */
    void changeAudioSource();

}
