/**
 * @file        ISiriusxmPlaybackControlView.java
 * @brief       This file contains the siriusxm playback control view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;

/**
 * @brief This interface is for
 *        {@link SiriusxmPlaybackControlFragment}.
 */
public interface ISiriusxmPlaybackControlView extends IMediaBaseView {
    /**
     * @brief Service callback method to notify the playing state.
     * @param playState : Playing state.
     */
    default void onNotifyPlayState(int playState) {

    }

    /**
     * @brief Method to show the play icon.
     */
    default void showPlayIcon() {

    }

    /**
     * @brief Method to show the pause icon.
     */
    default void showPauseIcon() {

    }

    /**
     * @brief Method to set the skip forward to live.
     */
    default void showLiveIcon() {

    }

    /**
     * @brief Method to set the backward button disabled.
     */
    default void disableSkipBackward() {

    }

    /**
     * @brief Method to show the skip forward icon.
     */
    default void showSkipForward() {

    }

    /**
     * @brief Method to disable the skip back icon.
     */
    default void disableSkipBackIcon() {

    }

    /**
     * @brief Method to disable the skip forward icon.
     */
    default void disableSkipForwardIcon() {

    }

    /**
     * @brief Method to disable the play icon.
     */
    default void disablePlayIcon() {

    }

    /**
     * @brief Method to disable pause icon.
     */
    default void disablePauseIcon() {

    }

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    default void notifyPlayHeadControl(PlayHeadControl playHeadControl) {

    }
}
