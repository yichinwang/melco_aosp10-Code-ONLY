/**
 * @file        ISiriusxmForYouPresenter.java
 * @brief       This file contains the for you interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmForYouPresenterImpl}.
 */
public interface ISiriusxmForYouPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get ChannelInfo in the direct tune screen.
     * @return ChannelInfo : Channel information.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief  Method to tune channel.
     * @param  channelNumber : Channel number.
     * @return int : Tune status.
     */
    int tuneChannel(long channelNumber);

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief  This method is used to get the image uri for specified channel.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  channelNumber : The channel number.
     * @return Uri: Image Uri of the specified channel.
     */
    Uri getImageUriString(int type, long channelNumber);

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    void playSoundEffect(int toneType);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    void playAlert(int toneType);

    /**
     * @breif Method to get status of subscription.
     * @return int : Status of subscription.
     */
    int getSubscribeModal();

    /**
     * @breif Method to get status of upgrade to listen method.
     * @return int: Status of subscription.
     */
    int getUpSellModal();

    /**
     * @brief  Method to get for you channel list.
     */
    void getForYouList();

    /**
     * @brief Default function to notify adapter change.
     */
    void onNotifyAdapter();

    /**
     * @brief  Method to notify for you channel list.
     * @param forYouChannelList : For you channel list.
     */
    void onNotifyForYouList(List<ForYouInfo> forYouChannelList);

    /**
     * @breif Method to get signal state
     * @return boolean :  State of the signal strength
     */
    boolean getSignalState();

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


