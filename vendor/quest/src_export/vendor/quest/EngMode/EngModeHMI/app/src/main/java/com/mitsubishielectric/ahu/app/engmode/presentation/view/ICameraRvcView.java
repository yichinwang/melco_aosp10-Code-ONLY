/**
 * @file        ICameraRvcView.java
 * @brief       This file contains the camera rvc view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

public interface ICameraRvcView {
    /**
     * @brief method to get bind status from service.
     * @param bindStatus : bind status
     */
    void updateBindStatus(int bindStatus);

    /**
     * @brief Method to notify camera status.
     * @param status : status of camera.
     */
    void notifyCameraStatus(int status);
}
