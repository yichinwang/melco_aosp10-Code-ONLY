/**
 * @file        IMetadataPresenter.java
 * @brief       This file contains the metadata presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;

/**
 * @brief   This interface is for
 *          {@link
 *          com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MetadataPresenterImpl}
 */
public interface IMetadataPresenter extends IMediaBasePresenter {
    /**
     * Method to get current album art
     */
    String getCurrentAlbumArt();

    /**
     * Method to get current track information.
     */
    TrackInfo getCurrentTrackInfo();

    /**
     * Method to get get file error status
     */
    int getErrorStatus();

    /**
     * Method to get current device name
     */
    String getDeviceName(int sourceType);

    /**
     * Method to get current Msp Logo
     */
    String getCurrentMspLogo();

}
