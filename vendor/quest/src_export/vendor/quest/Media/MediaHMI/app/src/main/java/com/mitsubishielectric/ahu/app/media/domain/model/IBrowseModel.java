/**
 * @file        IBrowseModel.java
 * @brief       This file contains the browse model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.BrowseModelImpl}
 */
public interface IBrowseModel extends IMediaBaseModel {

    /**
     * Method to get indexing status
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * @param toneType : Type of tone to be played.
     * @brief This method is called to play confirmation tone.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     *  @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();
}
