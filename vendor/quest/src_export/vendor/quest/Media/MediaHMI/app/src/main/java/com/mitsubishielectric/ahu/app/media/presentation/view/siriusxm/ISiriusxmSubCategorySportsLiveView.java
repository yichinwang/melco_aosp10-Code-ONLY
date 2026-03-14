/**
 * @file      ISiriusxmSubCategorySportsLiveView.java
 * @brief     Interface between SiriusxmSubCategorySportsLiveFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import java.util.List;

/**
 * @brief This interface is for
 * {@link SiriusxmSportsSubCategoryLiveSportsFragment}
 */
public interface ISiriusxmSubCategorySportsLiveView extends IMediaBaseView {

    /**
     * @brief To notify the sports live channel list of sports live to the view
     * @param channelInfoList : List of sports live channel info.
     */
    void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList);

    /**
     * @brief To notify channel tune after click.
     */
    void onUpdateClick();

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    String getResourceString(int resourceName);

    /**
     * @brief To notify adapter change.
     */
    void onNotifyAdapterChange();
}
