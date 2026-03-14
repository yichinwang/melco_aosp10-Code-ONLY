/**
 * @file      ISiriusxmDirectTuneModel.java
 * @brief     Interface model class for Siriusxm Direct Tune.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import java.util.List;

/**
 * @brief This interface is for
 *         {@link SiriusxmDirectTuneModelImpl}
 */
public interface ISiriusxmDirectTuneModel extends IMediaBaseModel {

    /**
     * @brief  Method to get Now playing ChannelInfo object.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  Method to get Now playing MetadataInfo object.
     * @return MetadataInfo : Object of MetadataInfo.
     */
    MetadataInfo getCurrentMetaData();

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  Method to get MetadataInfo.
     * @param  channelNumber : Channel number.
     * @return MetaData : Meta data information.
     */
    MetaData getMetaDataByChannelNumber(long channelNumber);

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief  Method to get next/previous ChannelInfo in the directtune screen.
     * @param  channelIndex : Index of channel.
     * @param  mode : Different types of mode(next, previous, current).
     * @return ChannelInfo : Channel information.
     */
    ChannelInfo getChannelInfo(int channelIndex, int mode);

    /**
     * @brief Method to initialize ChannelInfo list.
     */
    void initializeChannelList();

    /**
     * @brief  Method to tune the channel.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief  Method to check whether channel is available or not.
     * @param  channelNumber : Channel number.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo checkChannelAvailability(long channelNumber);

    /**
     * @brief Method to get active keypad list.
     * @param channelNumber : Channel number.
     * @return List : List of active keypad numbers.
     */
    List<Integer> predictiveKeypad(String channelNumber);

    /**
     * @brief  Method to find nearest available channel index, in case of invalid channel number.
     * @param  channelNumber : Channel number.
     * @param  seekDirection : Seek direction (next/previous).
     * @return int : Channel index.
     */
    int nearChannelFinder(String channelNumber, int seekDirection);

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    int showSubscriptionModal();

    /**
     * @brief  This method is used to show the upsell modal popup.
     * @return int : Status of the api call.
     */
    int showUpsellModal();

    /**
     * @brief  Method to get signal status.
     * @return boolean : Signal status-ie:true or false.
     */
    boolean getSignalState();

    /**
     * @brief Method to set the lowest preset index status.
     * @param touchStatus : Variable to set preset browse list press status.
     */
    void setFindLowestHighlightIndexStatus(boolean touchStatus);

    /**
     * @brief  Method to get block explicit status.
     * @return boolean : Return block explicit status.
     */
    boolean getBlockExplicitStatus();

    /**
     * @brief This method to stop listening metadata change in direct tune.
     */
    void stopDirectTuneLiveUpdate();

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    boolean getBlockExplicitPopupStatus();

    /**
     * @brief  Method to get stored current channel info.
     * @return ChannelInfo : Return current channel info.
     */
    ChannelInfo  getStoredCurrentChannelInfo();

    /**
     * @brief  Method to get siriusxm now playing channel info.
     *         This is to get channel info from all channel list.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getChannelInfoForDirectTune();

    /**
     * @brief  Method to get currently playing channel availability.
     * @return boolean : Channel availability status.
     */
    boolean getCurrentChannelAvailability();
}
