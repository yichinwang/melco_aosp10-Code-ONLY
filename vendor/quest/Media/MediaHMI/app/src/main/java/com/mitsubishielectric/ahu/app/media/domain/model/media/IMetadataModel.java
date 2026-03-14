/**
 * @file        IMetadataModel.java
 * @brief       This file contains the metadata model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.MetadataModelImpl}
 */
public interface IMetadataModel extends IMediaBaseModel {
    /**
     * Method to get indexing status
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * Method to get current device name
     */
    String getDeviceName(int sourceType);

    /**
     * @brief Method to get currentMspLogo path
     */
    String getCurrentMspLogoPath();
}
