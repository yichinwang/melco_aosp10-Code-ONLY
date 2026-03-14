/**
 * @file      SiriusxmBrowseSuperCategoryPresenterImpl.java
 * @brief     Presenter class which passes Sirius browse super category list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmBrowseSuperCategoryModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmBrowseSuperCategoryModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmBrowseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSuperCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of siriusxmBrowsePresenter class.
 *        This class contain implementation for siriusxmBrowsePresenter class.
 */
public class SiriusxmBrowseSuperCategoryPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmBrowseSuperCategoryPresenter {

    /**
     * Variable to store the object of ISiriusxmBrowseView.
     */
    private ISiriusxmBrowseView mSiriusxmBrowseView;

    /**
     * Variable to store the object of ISiriusxmBrowseSuperCategoryModel.
     */
    private ISiriusxmBrowseSuperCategoryModel mSiriusxmBrowseModel;

    /**
     * SuperCategoryInfo array to store items of super category list.
     */
    private List<CategoryInfo> mSuperCategoryAdapterList;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmBrowseSuperCategoryPresenterImpl constructor.
     * @param siriusxmBrowseView : object of ISiriusxmBrowseView.
     */
    public SiriusxmBrowseSuperCategoryPresenterImpl(ISiriusxmBrowseView
                                                      siriusxmBrowseView) {
        mSiriusxmBrowseView = siriusxmBrowseView;
        mSiriusxmBrowseModel = new
                SiriusxmBrowseSuperCategoryModelImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        // Initialize media base presenter class.
        initBasePresenter(mSiriusxmBrowseView, mSiriusxmBrowseModel);
        mSuperCategoryAdapterList = new ArrayList<>();
    }

    /**
     * @brief  Method to get siriusxm superCategory list.
     * @return List<CategoryInfo/> : List of siriusXm super category list.
     * @param serviceStatus : Status of the service.
     */
    @Override
    public List<CategoryInfo> getSuperCategoryList(int serviceStatus) {
        return mSiriusxmBrowseModel.getSuperCategoryList(serviceStatus);
    }

    /**
     * @brief  Method to notify siriusxm super category list.
     * @param superCategoryInfo : Object of Super category list.
     */
    @Override
    public void onNotifyBrowseSuperCategoryList(List<CategoryInfo> superCategoryInfo) {
        mSiriusxmBrowseView.onNotifyBrowseSuperCategoryList(superCategoryInfo);
    }

    /**
     * @brief  Method to notify service status ready.
     * @param data : Status of the service.
     */
    @Override
    public void onNotifyServiceReady(int data) {
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_BROWSE_SUPER_CATEGORY_PRESENTER_ON_NOTIFY_SERVICE_STATE, data);
        mSiriusxmBrowseView.onNotifyServiceReady(data);
    }

    /**
     * @brief  Method to get Sirius service status.
     * @return int : Service state status.
     */
    @Override
    public int getServiceStatusState() {
        return mSiriusxmBrowseModel.getServiceStatusState();
    }

    /**
     * @brief  Method to get Recycler row count.
     */
    @Override
    public int getRowCount() {
        return mSuperCategoryAdapterList.size();
    }

    /**
     * @bried Method for setting the superCategory list.
     * @param superCategoryList : Super Category list.
     */
    @Override
    public void setSuperCategoryList(List<CategoryInfo> superCategoryList) {
        TraceLog.entryLog();
        mSuperCategoryAdapterList = new ArrayList<>();
        mSuperCategoryAdapterList = ((List) ((ArrayList) superCategoryList).clone());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the onBindView logic to the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    @Override
    public void onBindRepositoryRowViewAtPosition(SiriusxmSuperCategoryFragment.SuperCategoryListAdapter
                                                              .SuperCategoryListViewHolder holder,
                                                  int position, int selectedItemPosition, boolean isTuneKnobEnabled) {
        CategoryInfo categoryInfo = mSuperCategoryAdapterList.get(position);
        if (categoryInfo != null) {
            holder.setTitle(categoryInfo.getName());
            holder.setIconVisibility(View.VISIBLE);
            holder.updateTuneKnobForGridLayout(position, selectedItemPosition, isTuneKnobEnabled);
            if (position == SiriusXmConstants.INDEX_ZERO) {
                holder.setForYouIcon();
            } else if (categoryInfo.getIconUri() != null
                    && !categoryInfo.getIconUri().equalsIgnoreCase(MediaConstants.EMPTY_STRING)) {
                holder.setIcon(categoryInfo.getIconUri());
            } else {
                holder.setIconVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        mSiriusxmBrowseView.onNotifyLogoUpdateEvent();
    }
}
