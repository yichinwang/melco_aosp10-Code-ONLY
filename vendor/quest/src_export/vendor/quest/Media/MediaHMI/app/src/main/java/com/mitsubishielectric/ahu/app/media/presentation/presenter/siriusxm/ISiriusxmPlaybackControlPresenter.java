/**
 * @file        ISiriusxmPlaybackControlPresenter.java
 * @brief       This file contains the playback control radio presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;

/**
 * @brief This interface is for
 *        {@link SiriusxmPlaybackControlPresenterImpl}.
 */
public interface ISiriusxmPlaybackControlPresenter extends IMediaBasePresenter {

    /**
     * @brief Method to request radio seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode.
     */
    void seek(int direction, int mode);

    /**
     * @brief Service callback method to notify the playing state.
     * @param playState : Playing state.
     */
    void onNotifyPlayState(int playState);

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  This method is called for request play state change.
     * @param  playState : Integer which should be PlayState.PLAY, PlayState.PAUSE.
     */
    int requestPlayState(int playState);

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    void playSoundEffect(int toneType);

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    void playAlert(int toneType);

    /**
     * @brief  This method is called to get current play state saved in common info.
     * @return PlayState : The current play state integer.
     */
    int getCurrentPlayState();

    /**
     * @brief Default function to notify siriusxm metadata change.
     * @param metadataInfo : Object of MetadataInfo.
     */
    void onNotifyMetaDataChange(MetadataInfo metadataInfo);

    /**
     * @brief Method to get the forward button status.
     */
    void getForwardButtonStatus();

    /**
     * @brief Method to get flag to identify whether NowPlayUpdateEvent is received from service.
     *        This flag is used to call getChannelIndex() API to change the channel before NowPlayUpdate is
     *        triggered in Linear tuner.
     * @return  boolean  : Returns Flag with true/false value.
     */
    boolean getNowPlayUpdateReceiveFlag();

    /**
     * @brief This method is to get current playing channel index from HmiData.
     * @return int : Returns current channel index.
     */
    int getCurrentChannelIndex();

    /**
     * @brief This method is to get current channel index for LinearTuner from EMMA.
     * @return int : Channel index to show LinearTuner.
     */
    int getCurrentChannelIndexFromEmma();

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    void notifyPlayHeadControl(PlayHeadControl playHeadControl);

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     */
    int nearChannelFinder(int seekDirection);

    /**
     * @brief  Method for get current channel Information for siriusxm.
     * @return ChannelInfo : Currently playing channel info.
     */
    ChannelInfo getCurrentChannelInfo();
}
