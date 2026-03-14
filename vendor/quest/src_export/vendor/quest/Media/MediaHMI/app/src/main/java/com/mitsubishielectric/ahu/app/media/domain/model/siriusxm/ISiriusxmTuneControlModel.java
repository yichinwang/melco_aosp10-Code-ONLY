/**
 * @file        ISiriusxmMetadataModel.java
 * @brief       This file contains the siriusxm metadata model methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmTuneControlModelImpl}.
 */
public interface ISiriusxmTuneControlModel extends IMediaBaseModel {

    /**
     * @brief  Method to get current channel info for siriusxm.
     * @return ChannelInfo : Object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner. -1 Occurs in case if channel list is null and not updated.
     * @return int : Current channel index.
     */
    int getCurrentChannelIndex();

    /**
     * @brief This method is used to set a flag used to call getChannelIndex() API to change the
     *        channel before NowPlayUpdate is triggered in Linear tuner.
     *        Situation: When Next/Prev play button press before Nowplay is triggered, channel tile is focused on same
     *        channel shown previous.
     * @param nowPlayUpdateReceiveFlag  : Flag with true/false value.
     */
    void setNowPlayUpdateReceiveFlag(boolean nowPlayUpdateReceiveFlag);

    /**
     * @brief Method to get flag to identify whether NowPlayUpdateEvent is received from service.
     *        This flag is used to call getChannelIndex() API to change the channel before NowPlayUpdate is
     *        triggered in Linear tuner.
     * @return  boolean  : Returns Flag with true/false value.
     */
    boolean getNowPlayUpdateReceiveFlag();

    /**
     * @brief This method is to store current playing channel index to HmiData.
     * @param channelIndex : Current playing channel index.
     */
    void setCurrentChannelIndexToHmi(int channelIndex);


    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     */
    int nearChannelFinder(int seekDirection);

}
