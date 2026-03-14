/**
 * @file      ISiriusxmBrowseView.java
 * @brief     Interface between SiriusxmBrowseFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseFragment}.
 */
public interface ISiriusxmBrowseView extends IMediaBaseView {

    /**
     * @brief To notify the super category list to the view
     * @param categoryInfo : Object of category info class
     */
    void onNotifyBrowseSuperCategoryList(List<CategoryInfo> categoryInfo);

    /**
     * @brief To notify service ready.
     * @param serviceStatus : Service state.
     */
    void onNotifyServiceReady(int serviceStatus);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();
}
