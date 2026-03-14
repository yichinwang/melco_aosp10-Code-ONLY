/**
 * @file      ISiriusxmSubCategoryView.java
 * @brief     Interface between SiriusxmSubCategoryFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

import java.util.List;

/**
 * @brief This interface is for
 * {@link SiriusxmSubCategoryFragment}
 */
public interface ISiriusxmSubCategoryView extends IMediaBaseView {

    /**
     * @brief To notify the channel list to the view.
     * @param channelInfoList : List of Channel info.
     */
    default void onNotifyChannelInfoList(List<ChannelInfo> channelInfoList){
    }

    /**
     * @brief To notify the channel tune change to view.
     */
    void onNotifyChannelChange();

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    String getResourceString(int resourceName);

    /**
     * @brief To notify the click event to the view.
     */
    void updateOnItemClick();

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();
}
