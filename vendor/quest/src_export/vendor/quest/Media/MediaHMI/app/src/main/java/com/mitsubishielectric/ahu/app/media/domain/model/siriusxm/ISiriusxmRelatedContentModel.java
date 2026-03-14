/**
 * @file      ISiriusxmRelatedContentModel.java
 * @brief     Interface model class for updating related content list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 * {@link SiriusxmRelatedContentModelImpl}
 */
public interface ISiriusxmRelatedContentModel extends IMediaBaseModel {

    /**
     * @brief  This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    int getRelatedChannelList();

    /**
     *  @breif Method to get signal state.
     */
    boolean getSignalState();

    /**
     * @breif Method to get status of subscription.
     * @return status of subscription.
     */
    int getSubscribeModal();

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return status of subscription.
     */
    int getUpSellModal();

    /**
     * @brief  Method to get current playing ChannelInfo object.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  Method to tune the channel.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief Method to get channel number in Hmi data.
     * @return channelNumber:  Channel number is returned
     */
    long getChannelNumberInHmiData();
}
