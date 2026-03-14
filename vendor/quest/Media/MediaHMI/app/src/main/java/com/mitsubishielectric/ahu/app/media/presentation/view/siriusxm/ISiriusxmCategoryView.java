/**
 * @file      ISiriusxmCategoryView.java
 * @brief     Interface between SiriusxmSuperCategoryFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmCategoryFragment}.
 */
public interface ISiriusxmCategoryView extends IMediaBaseView {

    /**
     * @brief To notify the sports live channel list of sports live to the view.
     * @param channelInfoList : List of sports live channel info.
     */
    default void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList) {
    }

    /**
     * @brief To notify the category list to the view.
     * @param categoryInfoList : List view of CategoryInfo.
     */
    default void onNotifyCategoryInfoList(List<CategoryInfo> categoryInfoList){
    }

    /**
     * @brief Method to call the Category api.
     */
    default void callCategoryApi() {
    }

    /**
     * @brief Method to call the updated list.
     */
    void updateList();

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();
}
