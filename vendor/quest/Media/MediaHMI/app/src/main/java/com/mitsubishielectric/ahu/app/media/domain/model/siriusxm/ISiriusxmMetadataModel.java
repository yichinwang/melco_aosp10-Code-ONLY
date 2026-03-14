/**
 * @file        ISiriusxmMetadataModel.java
 * @brief       This file contains the siriusxm metadata model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.graphics.Bitmap;
import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmMetadataModelImpl}.
 */

public interface ISiriusxmMetadataModel extends IMediaBaseModel {

    /**
     * @brief Method to get current channel info for siriusxm.
     * @return ChannelInfo : object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief Method to get current metadata info for siriusxm.
     * @return MetadataInfo : object of MetadataInfo.
     */
    MetadataInfo getCurrentMetadata();

    /**
     * @brief Method to get siriusxm current channel artist and song alert information.
     * @return ArtistSongAlertInfo : Object of ArtistSongAlertInfo class.
     */
    ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails();

    /**
     * @brief Method to get siriusxm current channel sports alert information.
     * @return int : status of get current sports alert details.
     */
    int getCurrentSportsAlertDetails();

    /**
     * @brief This method is used to get the image uri for specified channel.
     * @param type          : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief Method to tune channel in playing screen.
     * @param channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief This method is called switch broadcast between home and away team.
     * @param broadCastTeam : Which team broadcast to be tuned. Constants - BroadCast[AWAY,HOME].
     * @return int           : The status of the api call.
     */
    int tuneToTeamBroadcast(int broadCastTeam);

    /**
     * @brief This method is used to get channel name and number for now playing
     *        loading screen.
     * @return ChannelData : Pojo class which contains name and number of channel.
     */
    ChannelData getLoadingStateInfo();

    /**
     * @brief This method is called to get channel availability.
     * @param channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    boolean getChannelAvailabilability(long channelNumber);

    /**
     * @brief This method is called to set channel availability.
     * @param status : Channel availability status.
     */
    void setCurrentChannelAvailability(boolean status);

    /**
     * @brief This method is called to get signal state.
     * @return : Signal state.
     */
    boolean getSignalState();

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    int getServiceState();

    /**
     * @brief Method to get the subscription status.
     * @return int : Status of the subscription.
     */
    int getSubscriptionStatus();

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief This method is used to set a flag used to call getChannelIndex() API to change the
     *        channel before NowPlayUpdate is triggered in Linear tuner.
     *        Situation: When Next/Prev play button press before Nowplay is triggered, channel tile is focused on same
     *        channel shown previous.
     * @param nowPlayUpdateReceiveFlag  : Flag with true/false value.
     */
    void setNowPlayUpdateReceiveFlag(boolean nowPlayUpdateReceiveFlag);

    /**
     * @brief Method to set home team channel number.
     * @param homeAudioFeedChannel  : Channel number.
     */
    void setHomeTeamChannel(long homeAudioFeedChannel);

    /**
     * @brief Method to set away team channel number.
     * @param awayAudioFeedChannel  : Channel number.
     */
    void setAwayTeamChannel(long awayAudioFeedChannel);

    /**
     * @brief Method to set the preset fallback status.
     * @param presetFallbackStatus : Status of the preset fallback.
     */
    void setPresetFallbackStatus(boolean presetFallbackStatus);

    /**
     * @brief  This method is used to get the fallback status.
     * @return Array of integers : Array for storing fallback status.
     */
    int[] getFallBackStatus();

    /**
     * @brief Method to set the siriusxm channel.
     * @param direction : Next or previous channel to be loaded.
     */
    void tuneToNextOrPreviousChannel(int direction);

    /**
     * @brief Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    boolean getBlockExplicitStatus();

    /**
     * @brief Method to set channel number.
     * @param number : Channel number to be stored.
     */
    void setCurrentChannelNumber(long number);

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    void setReplayToggleState(boolean state);

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    boolean getReplayToggleState();

    /**
     * @brief Method to get the sound state of the event.
     * @return boolean : Availability of the sound.
     */
    boolean getSoundState();

    /**
     * @brief  This method is used to get signal during start up.
     * @return boolean : Start up status.
     */
    boolean getStartUpStatus();

    /**
     * @brief Method to get the channel tuned status.
     * @return boolean : True if channel tuning is done.
     */
    boolean getChannelTunedStatus();

    /**
     * @brief Method to get sxm background.
     * @param sxmBackGround : Bitmap image of sxm category background.
     */
    void setSxmBackGround(Bitmap sxmBackGround);

    /**
     * @brief  Method to set sxm background.
     * @return Bitmap : Bitmap image.
     */
    Bitmap getSxmBackGround();
}
