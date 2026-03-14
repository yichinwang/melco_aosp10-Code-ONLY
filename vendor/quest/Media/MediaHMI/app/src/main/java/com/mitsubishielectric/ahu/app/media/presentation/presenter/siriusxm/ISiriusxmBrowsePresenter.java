/**
 * @file        ISiriusxmBrowsePresenter.java
 * @brief       This file contains the sxm browse presenter interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowsePresenterImpl}.
 */
public interface ISiriusxmBrowsePresenter extends IMediaBasePresenter {

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief  Method to get SuperCategoryInfo list.
     * @param serviceStatus : Status of the service.
     * @return List<CategoryInfo/> : List of Super category.
     */
    List<CategoryInfo> getSuperCategoryList(int serviceStatus);

    /**
     * @brief Default function to notify siriusxm super category list.
     * @param data : Object of CategoryInfoList.
     */
    void onNotifyBrowseSuperCategoryList(List<CategoryInfo> data);

    /**
     * @brief To notify service ready.
     * @param serviceStatus : Service state.
     */
    void onNotifyServiceReady(int serviceStatus);

    /**
     * @brief  Method to get Super category name.
     * @return string : Super category name.
     */
    String getSuperCategoryName();

    /**
     * @brief Method to set Super category name.
     * @param superCategoryName : Super category name.
     */
    void setSuperCategoryName(String superCategoryName);

    /**
     * @brief  Method to get value for is channel change event received.
     * @return boolean : Boolean value for channelUpdated.
     */
    boolean getIsChannelUpdated();
}
