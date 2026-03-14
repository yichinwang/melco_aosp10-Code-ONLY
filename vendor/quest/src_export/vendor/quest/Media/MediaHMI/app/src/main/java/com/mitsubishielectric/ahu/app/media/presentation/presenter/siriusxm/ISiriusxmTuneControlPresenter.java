/**
 * @file        ISiriusxmMetadataPresenter.java
 * @brief       This file contains the tune control presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmTuneControlPresenterImpl}.
 */
public interface ISiriusxmTuneControlPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get current station info for siriusxm.
     * @return ChannelInfo : Return the object of ChannelInfo.
     */
    ChannelInfo getCurrentChannelInfo();

    /**
     * @brief Default function to notify siriusxm channel change.
     * @param channelInfo : Object of ChannelInfo.
     */
    void onNotifyCurrentChannelChange(ChannelInfo channelInfo);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief This method is called to notify channel index change if channel index = -1
     *        in Linear Tuner.-1 Occurs in case if channel list is null and not updated.
     * @return int : Return Channel index value.
     */
    int getCurrentUpdatedChannelIndex();

    /**
     * @brief This method is used to get the flag value which is used to check if
     *        NowPlayUpdateEvent is triggered.
     * @return boolean : Returns flag value
     */
    boolean getNowPlayUpdateReceiveFlag();

    /**
     * @brief This method is to set current playing channel index to HmiData.
     * @param channelIndex : Current channel index.
     */
    void setCurrentChannelIndexToHmi(int channelIndex);

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     */
    int nearChannelFinder(int seekDirection);

}
