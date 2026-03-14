/**
 * @file        IStatusMessageModel.java
 * @brief       This file contains the status message model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.StatusMessageModelImpl}
 */
public interface IStatusMessageModel extends IMediaBaseModel {

    /**
     * Method to get current device name
     */
    String getDeviceName(int sourceType);
}
