/**
 * @file        ISiriusxmBrowseSuperCategoryPresenter.java
 * @brief       This file contains the Siriusxm super category interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSuperCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseSuperCategoryPresenterImpl}.
 */
public interface ISiriusxmBrowseSuperCategoryPresenter extends IMediaBasePresenter {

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
     * @brief Default function to notify siriusxm super category list.
     * @param data : Status of the service.
     */
    void onNotifyServiceReady(int data);

    /**
     * @brief  Method to get Sirius service status.
     * @return int : Service state status.
     */
    int getServiceStatusState();

    /**
     * @brief  Method to get Recycler row count.
     */
    int getRowCount();

    /**
     * @bried Method for setting the superCategory list.
     * @param superCategoryList : Super Category list.
     */
    void setSuperCategoryList(List<CategoryInfo> superCategoryList);

    /**
     * @brief Method to set the onBindView logic o the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    void onBindRepositoryRowViewAtPosition(SiriusxmSuperCategoryFragment.SuperCategoryListAdapter
                                                   .SuperCategoryListViewHolder holder, int position,
                                           int selectedItemPosition, boolean isTuneKnobEnabled);

    /**
     * @brief This method is called to notify Logo update event.
     */
    void onNotifyLogoUpdateEvent();
}
