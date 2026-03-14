/**
 * @file        ISiriusxmPlayingView.java
 * @brief       This file contains the siriusxm playing view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmPlayingFragment}.
 */
public interface ISiriusxmPlayingView extends IMediaBaseView {

    /**
     * @brief Function used to add tune Control Fragment to the playing Siriusxm View.
     */
    void addSeekbarControlFragment();

    /**
     * @brief Method to remove the background color for the replay text.
     */
    void removeBackgroundColor();

    /**
     * @brief Method to show the subscribe button.
     */
    void showSubscribeButton();

    /**
     * @brief Method to hide the subscribe button.
     */
    void hideSubscribeButton();

    /**
     * @brief Method to remove progress bar fragment from Now PLaying fragment.
     */
    void removeProgressBar();

    /**
     *@brief Method to get the screen size.
     */
    int getScreenSize();

    /**
     *@brief Method to set related button visibility.
     *@param isEnabled : Status of button enabled or disabled.
     */
    void showRelatedIcon(boolean isEnabled);

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief Method to notify antenna state change.
     * @param isAntennaAvailable : Check if antenna is available.
     */
    void onNotifyAntennaStateEvent(Boolean isAntennaAvailable);

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    void onNotifySignalStateChangeEvent(boolean availability);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyDirectTuneLogoUpdateEvent();

    /**
     * @brief This method is used to notify direct tune when metadata of selected channel changes.
     * @param metaData : Metadata information.
     */
    void onNotifyDirectTuneLiveMetaData(MetaData metaData);

    /**
     * @brief Method for notify channel list change event.
     */
    void onNotifyChannelListChange();

    /**
     * @brief Method to notify related list API error.
     */
    void onNotifyRelatedListApiError();
}

