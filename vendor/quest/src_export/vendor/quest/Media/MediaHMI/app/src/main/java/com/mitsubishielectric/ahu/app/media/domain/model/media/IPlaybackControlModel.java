/**
 * @file        IPlaybackControlModel.java
 * @brief       This file contains the playback control model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.media.PlaybackControlModelImpl}
 */
public interface IPlaybackControlModel extends IMediaBaseModel {

    /**
     * Method to get current progress info
     */
    MediaProgress getCurrentMediaProgress();

    /**
     * Method to get shuffle status
     */
    @Override
    int getShuffleStatus();

    /**
     * Method to get repeat status
     */
    @Override
    int getRepeatStatus();

    /**
     * Method to get error status
     */
    @Override
    int getErrorStatus();

    /**
     * Method to get indexing status
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * @brief Method to get thumb up state
     */
    boolean getThumbUpState();

    /**
     * @brief Method to get thumb Down state
     */
    boolean getThumbDownState();

    /**
     * @brief Method to get controller list
     */
    ControllerList getControllerList();
}
