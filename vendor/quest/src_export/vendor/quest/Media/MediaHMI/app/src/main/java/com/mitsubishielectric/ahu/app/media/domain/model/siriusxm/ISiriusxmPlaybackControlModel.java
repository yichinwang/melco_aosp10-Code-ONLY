/**
 * @file        ISiriusxmPlaybackControlModel.java
 * @brief       Interface for radio playback control model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmPlaybackControlModelImpl}.
 */
public interface ISiriusxmPlaybackControlModel extends IMediaBaseModel {

    /**
     * @brief Method for seeking.
     * @param direction : seek direction NEXT/PREV.
     * @param mode : seek frequency mode.
     */
    void seek(int direction, int mode);

    /**
     * @brief  This method is called for request play state change.
     * @param  playState : Integer which should be PlayState.PLAY, PlayState.PAUSE.
     */
    int requestPlayState(int playState);

    /**
     * @brief This method is called to play confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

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
     * @brief Method to set the playback controls pressed status to true or false.
     * @param pressedStatus : True or false.
     */
    void setPlaybackPressed(boolean pressedStatus);

    /**
     * @brief  Method to get the current metadatainfo object.
     * @return MetadataInfo : Object of MetadataInfo class.
     */
    MetadataInfo getCurrentMetadataInfo();

    /**
     * @brief This method is used to get the flag value which is used to check if
     *        NowPlayUpdateEvent is triggered.
     * @return boolean : Returns flag value
     */
    boolean getNowPlayUpdateReceiveFlag();

    /**
     * @brief This method is to get current channel index from HmiData.
     * @return int : Returns channel index.
     */
    int getCurrentChannelIndex();

    /**
     * @brief This method is to get channel index for LinearTuner from EMMA.
     * @return int : Returns channel index.
     */
    int getCurrentChannelIndexFromEmma();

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
