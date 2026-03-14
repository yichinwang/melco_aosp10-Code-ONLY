/**
 * @file        IPlaybackControlPresenter.java
 * @brief       This file contains the playback control presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;

/**
 * @brief   This interface is for
 *      {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl}
 */
public interface IPlaybackControlPresenter extends IMediaBasePresenter {
    /**
     * Method to get current media progress
     */
    MediaProgress getCurrentMediaProgress();

    /**
     * Method to request play
     */
    void play();

    /**
     * @breif Method to request play with touch action.
     * @param pressAction : touch action.
     */
    void playPressAction(int pressAction);

    /**
     * Method to request pause
     */
    void pause();

    /**
     * @breif Method to request pause with touch action.
     * @param pressAction : touch action.
     */
    void pausePressAction(int pressAction);

    /**
     * Method to request skip
     */
    void skip(int direction, int skipCount);

    /**
     * Method to request forwardRewindSkip
     */
    void forwardRewindSkip(int direction);

    /**
     * Method to request next/fastforward with touch action.
     */
    void nextPressAction(int pressAction);

    /**
     * Method to request previous/fastrewind with touch action.
     */
    void previousPressAction(int pressAction);

    /**
     * Method to request jump position
     */
    void jumpToPosition(int seekTime);

    /**
    * Method to fast forward/rewind
    */
    void seekMedia(SeekInfo seekInfo);

    /**
     * Method to set shuffle status
     */
    void setShuffleStatus(int shuffleStatus);

    /**
     * @breif Method to set shuffle status with touch action.
     * @param shuffleStatus : shuffle status.
     * @param pressAction : touch action.
     */
    void setShuffleStatusPressAction(int shuffleStatus, int pressAction);

    /**
     * Method to set repeat status
     */
    void setRepeatStatus(int repeatStatus);

    /**
     * @breif Method to set repeat status with touch action.
     * @param repeatStatus : repeat status.
     * @param pressAction : touch action.
     */
    void setRepeatStatusPressAction(int repeatStatus, int pressAction);

    /**
     * Method to get shuffle status
     */
    int getShuffleStatus();

    /**
     * Method to get repeat status
     */
    int getRepeatStatus();

    /**
     * @brief method is used to notify controller list information.
     * @param controllerList : controller list information.
     */
    void onNotifyControllerChanged(ControllerList controllerList);

    /**
     * Method to get file error status
     */
    int getErrorStatus();

    /**
     * Method to get indexing status
     */
    MediaIndexingStatus getIndexingStatus();

    /**
     * Method to get current track information.
     */
    TrackInfo getCurrentTrackInfo();

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    void showKeySenseEntertainmentMutePopup();

    /**
     * @brief Method to set thumb up state
     */
    void setThumbUpState(boolean thumbUpState);

    /**
     * @brief Method to set thumb down state
     */
    void setThumbDownState(boolean thumbDownState);

    /**
     * Method to get thumbUpState
     */
    boolean getThumbUpState();

    /**
     * Method to get thumbDownState
     */
    boolean getThumbDownState();

    /**
     * Method to get controller list
     */
    ControllerList getControllerList();

    /**
     * Method to get controller list
     */
    void alexaButtonActivated();
}
