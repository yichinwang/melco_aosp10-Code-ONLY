/**
 * @file        ISiriusxmLinearTunerModel.java.
 * @brief       This file contains the Siriusxm Linear Tuner Model methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;

/**
 * @brief This interface is for SiriusxmLinearTunerModelImpl class.
 */
public interface ISiriusxmLinearTunerModel extends IMediaBaseModel {


    /**
     * @brief Method to be get channel list of Channel Info object.
     * @param isChannelListChange : Channel change event flag
     */
    void getChannelList(boolean isChannelListChange);

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief  Method to tune channel on Tap in Focus Item.
     * @param  channelNumber : Channel Number.
     */
    void tuneChannel(long channelNumber);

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
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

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
     * @brief  Method to get MetadataInfo.
     * @param  channelNumber : Channel number.
     * @return MetaData : Meta data information.
     */
    MetaData getMetaDataByChannelNumber(long channelNumber);
}
