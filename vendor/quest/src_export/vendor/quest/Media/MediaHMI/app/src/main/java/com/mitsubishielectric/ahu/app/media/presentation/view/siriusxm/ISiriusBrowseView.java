/**
 * @file        ISiriusBrowseView.java
 * @brief       This file contains the siriusxm browse view interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IBrowseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseFragment}.
 */
public interface ISiriusBrowseView extends IBrowseView {

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief Default function to notify siriusxm super category list.
     * @param data : Object of CategoryInfoList.
     */
    default void onNotifyBrowseSuperCategoryList(List<CategoryInfo> data) {

    }

    /**
     * @brief To notify service ready.
     * @param serviceStatus : Service state.
     */
    default void onNotifyServiceReady(int serviceStatus) {

    }
}
