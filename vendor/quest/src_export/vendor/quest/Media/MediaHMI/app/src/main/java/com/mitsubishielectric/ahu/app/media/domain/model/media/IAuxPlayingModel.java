/**
 * @file        IAuxPlayingModel.java
 * @brief       This file contains the Aux playing model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana VG
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;

/**
 * @brief   This interface is for
 *          {@link AuxPlayingModelImpl}
 */
public interface IAuxPlayingModel extends IMediaBaseModel {
    /**
     * Method to get current device name
     */
    String getDeviceName(int sourceType);
}
