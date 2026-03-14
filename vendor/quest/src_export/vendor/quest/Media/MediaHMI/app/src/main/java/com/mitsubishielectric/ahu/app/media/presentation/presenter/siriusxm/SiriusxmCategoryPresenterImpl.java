/**
 * @file      SiriusxmCategoryPresenterImpl.java
 * @brief     Presenter class which passes Sirius browse category list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmCategoryModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmCategoryModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmCategoryView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmCategoryPresenterImpl class.
 *        This class contain implementation for SiriusxmCategoryPresenterImpl class.
 */
public class SiriusxmCategoryPresenterImpl extends MediaBasePresenterImpl implements
        ISiriusxmCategoryPresenter {

    /**
     * Variable to store the value for one second.
     */
    private static final long CLICK_TIME_INTERVAL = SiriusXmConstants.SIRIUSXM_LOADING_TIMER;

    /**
     * Variable to store the object of ISiriusxmCategoryView.
     */
    private ISiriusxmCategoryView mSiriusxmCategoryView;

    /**
     * Variable to store the object of ISiriusxmCategoryModel.
     */
    private ISiriusxmCategoryModel mSiriusxmCategoryModel;

    /**
     * Variable to store lastly click item time.
     */
    private long mLastClickTime = SiriusXmConstants.CONST_ZERO;

    /**
     * Variable to store the object of SiriusxmSubCategoryViewHolder.
     */
    private SiriusxmCategoryFragment.CategoryAdapter
            .CategoryViewHolder mSiriusxmCategoryViewHolder;
    /**
     * CategoryInfo array to store items of category list.
     */
    private List<CategoryInfo> mCategoryAdapterList;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * @brief SiriusxmCategoryPresenterImpl constructor.
     * @param siriusxmCategoryView : Object of ISiriusxmBrowseView.
     */
    public SiriusxmCategoryPresenterImpl(ISiriusxmCategoryView
                                                 siriusxmCategoryView) {
        mSiriusxmCategoryView = siriusxmCategoryView;
        mSiriusxmCategoryModel = new
                SiriusxmCategoryModelImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBasePresenter(mSiriusxmCategoryView, mSiriusxmCategoryModel);
        mCategoryAdapterList = new ArrayList<>();
    }

    /**
     * @brief  Method to get siriusxm filtered Category list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     * @return List<CategoryInfo/> : List of siriusXm filtered category list.
     */
    @Override
    public List<CategoryInfo> getFilteredCategoryHashList(String superCategoryName) {
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_BROWSE_CATEGORY_PRESENTER_HASH_LIST_SUPER_CATEGORY_NAME, superCategoryName);
        return mSiriusxmCategoryModel.getFilteredCategoryHashList(superCategoryName);
    }

    /**
     * @brief  Method to get siriusxm filtered Category list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     */
    @Override
    public List<CategoryInfo> getFilteredCategoryList(String superCategoryName) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME, superCategoryName);
        return mSiriusxmCategoryModel.getFilteredCategoryList(superCategoryName);
    }

    /**
     * @brief  Method to get live sports channel list.
     */
    @Override
    public void getLiveSportsChannelList() {
        mSiriusxmCategoryModel.getLiveSportsChannelList();
    }

    /**
     * @brief  Method to get live sports channel list size.
     * @return int : live sports list size
     */
    @Override
    public int getLiveSportsChannelListSize() {
        return mSiriusxmCategoryModel.getLiveSportsChannelListSize();
    }

    /**
     * @brief  This method is used to get the image uri for specified category.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  superCategoryName : SuperCategoryName to be passed.
     * @return Uri : Image Uri of the specified category.
     */
    @Override
    public Uri getImageUriString(int type, String superCategoryName) {
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_BROWSE_CATEGORY_PRESENTER_GET_IMAGE_URI_STRING, type);
        return mSiriusxmCategoryModel.getImageUriString(type, superCategoryName);
    }

    /**
     * @brief Default function to notify siriusxm sports live channel data change.
     * @param channelInfoList : List of sports channel.
     */
    @Override
    public void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList) {
        TraceLog.entryLog();
        mSiriusxmCategoryView.onNotifyBrowseLiveSportsList(channelInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify siriusxm category list data change.
     * @param categoryInfoList : List of category List.
     */
    @Override
    public void onNotifyBrowseCategoryList(List<CategoryInfo> categoryInfoList) {
        TraceLog.entryLog();
        mSiriusxmCategoryView.onNotifyCategoryInfoList(categoryInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call the Category api.
     */
    @Override
    public void callCategoryApi() {
        TraceLog.entryLog();
        mSiriusxmCategoryView.callCategoryApi();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to call the updated list.
     */
    @Override
    public void updateList() {
        TraceLog.entryLog();
        mSiriusxmCategoryView.updateList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @return Parcelable : Last state of recycler view.
     */
    @Override
    public Parcelable getCategoryRecyclerState(String type) {
        return mSiriusxmCategoryModel.getCategoryRecyclerState(type);
    }

    /**
     * @brief Method to set category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @param categoryRecyclerState : Current state of recycler view.
     */
    @Override
    public void setCategoryRecyclerState(String type, Parcelable categoryRecyclerState) {
        mSiriusxmCategoryModel.setCategoryRecyclerState(type, categoryRecyclerState);
    }

    /**
     * @bried Method for setting the Category list.
     * @param categoryList :Category list.
     */
    @Override
    public void setCategoryList(List<CategoryInfo> categoryList) {
        TraceLog.entryLog();
        mCategoryAdapterList = new ArrayList<>();
        mCategoryAdapterList = ((List) ((ArrayList) categoryList).clone());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get Recycler row count.
     */
    @Override
    public int getRowCount() {
        return mCategoryAdapterList.size();
    }

    /**
     * @breif Method to check live sports game availability.
     * @return boolean : Status of live sports availability.
     */
    @Override
    public boolean isLiveSportsAvailable() {
        return mSiriusxmCategoryModel.isLiveSportsAvailable();
    }

    /**
     * @breif Method to set live sports game availability.
     * @param isAvailable : Status of live sports availability.
     */
    @Override
    public void setLiveSportsAvailable(boolean isAvailable) {
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_BROWSE_CATEGORY_PRESENTER_SET_LIVE_SPORTS_AVAILABILITY, isAvailable);
        mSiriusxmCategoryModel.setLiveSportsAvailable(isAvailable);
    }

    /**
     * @brief Method to set the onBindView logic to the presenter.
     * @param holder : View holder object of the adapter class.
     * @param position : Position of the list.
     * @param superCategoryName : Super Category name.
     * @param sportsLiveCount : Live sports count.
     * @param selectedPosition : Highlighted item position.
     */
    @Override
    public void onBindRepositoryRowViewAtPosition(SiriusxmCategoryFragment.CategoryAdapter
                                                              .CategoryViewHolder holder,
                                                  int position, String superCategoryName, int sportsLiveCount,
                                                  int selectedPosition) {
        CategoryInfo category = mCategoryAdapterList.get(position);
        mSiriusxmCategoryViewHolder = holder;
        TraceLog.log(Log.INFO, TAG, "CategoryList size" + mCategoryAdapterList.size());
        if (category != null) {
            TraceLog.log(Log.INFO, TAG, "CategoryList info" + category.toString());
            holder.setTitle(category.getName(), category.getShortName(), position);
            holder.setIconVisibility(View.VISIBLE);
            if (superCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS) && position == 0) {
                holder.setLiveSportsIcon();
                if (sportsLiveCount == 0) {
                    holder.setLiveTileInactive();
                } else {
                    holder.setLiveTileActive();
                }
            } else if (category.getIconUri() != null && !category.getIconUri()
                    .equalsIgnoreCase(MediaConstants.EMPTY_STRING)) {
                holder.setLiveTileActive();
                holder.setIcon(category.getIconUri());
            } else {
                holder.setIconVisibility(View.INVISIBLE);
            }
            // Checking selected item for highlighting items - TuneKnob
            holder.updateTuneKnobForGridLayout(position, selectedPosition, mIsTuneKnobEnabled);
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        mSiriusxmCategoryView.onNotifyLogoUpdateEvent();
    }

    /**
     * @brief Method to set the on click logic of the adapter.
     * @param adapterPosition : Position of the adapter.
     */
    @Override
    public void onItemClick(int adapterPosition, String superCategoryName, int mSportsLiveCount) {
        if (System.currentTimeMillis() - mLastClickTime <= CLICK_TIME_INTERVAL) {
            return;
        }
        mLastClickTime = System.currentTimeMillis();
        CategoryInfo categoryInfo = mCategoryAdapterList.get(adapterPosition);
        if (superCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)
                && adapterPosition == SiriusXmConstants.CHANNAL_NUMBER_ZERO_CASE) {
            if (mSportsLiveCount != 0) {
                mSiriusxmCategoryViewHolder.loadLiveSportsFragment();
            } else {
                mSiriusxmCategoryViewHolder.playErrorTone();
            }
        } else {
            mSiriusxmCategoryViewHolder.loadChannelFragment(categoryInfo.getName(), superCategoryName);
        }
    }

    /**
     * @brief Method to update selected item position via Tune Knob.
     * @param selectedItemPosition : Selected item position.
     * @param isTuneKnobEnabled : Boolean value to enable/disable item selection.
     */
    @Override
    public void updateTuneKnobDetails(int selectedItemPosition, boolean isTuneKnobEnabled) {
        mIsTuneKnobEnabled = isTuneKnobEnabled;
    }
}
