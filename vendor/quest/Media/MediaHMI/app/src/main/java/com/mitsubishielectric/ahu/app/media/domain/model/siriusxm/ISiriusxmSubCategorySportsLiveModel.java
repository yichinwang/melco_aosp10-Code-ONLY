/**
 * @file        ISiriusxmSubCategorySportsLiveModel.java
 * @brief       This file contains the siriusxm Sub Category sports live model methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmSubCategorySportsLiveModelImpl}.
 */
public interface ISiriusxmSubCategorySportsLiveModel extends IMediaBaseModel {

    /**
     * @brief  Method to get Now playing ChannelInfo object.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  Method to tune the channel.
     * @param  channelNumber : Channel number.
     * @return long : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @param toneType : Type of tone to be played.
     * @brief This method is called to play confirmation tone.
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
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief  Method to get sports live Channel list.
     */
    void getLiveSportsChannelList();

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    boolean getSignalState();

    /**
     * @brief  Method to get sports live Channel list.
     * @return int : Returns live sports list size.
     */
    int getLiveSportChannelListSize();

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
}
