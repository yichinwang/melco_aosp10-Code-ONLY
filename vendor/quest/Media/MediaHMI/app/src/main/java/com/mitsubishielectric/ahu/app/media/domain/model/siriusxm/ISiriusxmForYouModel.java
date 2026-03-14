/**
 * @file        ISiriusxmForYouModel.java
 * @brief       This file contains the siriusxm for you model methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmForYouModelImpl}.
 */
public interface ISiriusxmForYouModel extends IMediaBaseModel {

    /**
     * @brief  Method to get current playing ChannelInfo object.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief This method is called to play confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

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
     * @brief  Method to tune the channel.
     * @param  channelNumber : Channel number.
     * @return long : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief Method to get for you channel list.
     */
    void getForYouList();

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    boolean getSignalState();

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    int getSubscribeModal();

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    int getUpSellModal();

    /**
     *  @breif  Method to get channel number in Hmi Data.
     *  @return long : Current channel number.
     */
    long getChannelNumberInHmiData();

    /**
     * @brief  Method to get the tab index.
     * @return int : Tab index.
     */
    int getTabIndex();
}
