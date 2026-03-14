/**
 * @file      SiriusxmCategoryModelImpl.java
 * @brief     Model class for SiriusxmCategoryModelImpl list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmCategoryPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @brief Implementation of SiriusxmCategoryModelImpl class.
 *        This class contains the implementation for SiriusxmCategoryModelImpl class.
 */
public class SiriusxmCategoryModelImpl extends MediaBaseModelImpl implements
        ISiriusxmCategoryModel {

    /**
     * Variable to store object of ISiriusxmCategoryPresenter.
     */
    private ISiriusxmCategoryPresenter mSiriusxmCategoryPresenter;

    /**
     * @brief SiriusxmCategoryModelImpl constructor.
     * @param siriusxmCategoryPresenter : Object of ISiriusxmCategoryPresenter.
     */
    public SiriusxmCategoryModelImpl(ISiriusxmCategoryPresenter
                                                        siriusxmCategoryPresenter) {
        mSiriusxmCategoryPresenter = siriusxmCategoryPresenter;
        initBaseModel(mSiriusxmCategoryPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : This event is triggered when the live sports list is obtained .
     * @param data : The live sports list is returned as data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST");
                getSiriusxmHmiData().setSportsLiveCategoryInfoList((List<MetadataInfo>) data);
                mSiriusxmCategoryPresenter.onNotifyBrowseLiveSportsList((List<MetadataInfo>) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_CATEGORY_LIST");
                CategoryInfoList categoryInfo = (CategoryInfoList) data;
                Map<String, List<CategoryInfo>> hashMap = getSiriusxmHmiData().getCategoryHashMap();
                hashMap.put(categoryInfo.getSuperCategoryName(),  categoryInfo.getCategoryList());
                getSiriusxmHmiData().setCategoryList(hashMap);
                mSiriusxmCategoryPresenter.onNotifyBrowseCategoryList(categoryInfo.getCategoryList());
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "getFilteredCategoryListSize"
                        + " :" + categoryInfo.getCategoryList().size());
                mSiriusxmCategoryPresenter.updateList();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
                getSiriusxmHmiData().getSuperCategoryInfoList().clear();
                getSiriusxmHmiData().getCategoryHashMap().clear();

                //API call to get category list.
                mSiriusxmCategoryPresenter.getFilteredCategoryList(getSiriusxmHmiData()
                        .getSuperCategoryName());
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm  AIDL_NOTIFY_LIVE_SPORTS_CHANGE");
                setLiveSportsAvailable(false);
                getSiriusxmHmiData().clearSportsLiveCategoryInfoList();
                //API call to get live sports list.
                getLiveSportsChannelList();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.CATEGORY) {
                    mSiriusxmCategoryPresenter.onNotifyLogoUpdateEvent();
                }
                break;

            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get live sports channel list size.
     * @return int : live sports list size
     */
    @Override
    public int getLiveSportsChannelListSize() {
        return getSiriusxmHmiData().getSportsLiveCategoryInfoList();
    }

    /**
     * @breif Method to check live sports game availability.
     * @return boolean : Status of live sports availability.
     */
    @Override
    public boolean isLiveSportsAvailable() {
        return getSiriusxmHmiData().getIsLiveSportsAvailable();
    }

    /**
     * @breif Method to set live sports game availability.
     */
    @Override
    public void setLiveSportsAvailable(boolean isAvailable) {
        getSiriusxmHmiData().setIsLiveSportsAvailable(isAvailable);
    }

    /**
     * @brief  Method to get siriusxm Browse filtered category list.
     * @param superCategoryName : Super category name to be passed to get the category list
     * @return List<CategoryInfo/> : Returns list of category.
     */
    @Override
    public List<CategoryInfo> getFilteredCategoryHashList(String superCategoryName) {
        return getSiriusxmHmiData().getCategoryList(superCategoryName);
    }

    /**
     * @brief  Method to get siriusxm Browse filtered category list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     * @return List<CategoryInfo/> : List of CategoryInfo.
     */
    @Override
    public List<CategoryInfo> getFilteredCategoryList(String superCategoryName) {
        TraceLog.entryLog();
        List<CategoryInfo> mCategoryList = new ArrayList<>();
        getSiriusxmHmiData().setSuperCategoryName(superCategoryName);
        if (getFilteredCategoryHashList(superCategoryName) == null
                || getFilteredCategoryHashList(superCategoryName).isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "API call to SXM service interface in HMI");
            // API call to service.
            getSiriusxmHmiServiceInterface().getFilteredCategoryList(superCategoryName);
        } else {
            mCategoryList = getFilteredCategoryHashList(superCategoryName);  // Get data from SiriusHmiData.
            TraceLog.log(Log.INFO, TAG, "get list from HMI data in HMI");

        }
        TraceLog.exitLog();
        return mCategoryList;
    }

    /**
     * @brief  This method is used to get the image uri for specified category.
     * @param  type : The type of image to be displayed (SiriusxmConstants.ImageType).
     * @param  superCategoryName : The super category name to be passed.
     * @return Uri: Image Uri of the specified category.
     */
    @Override
    public Uri getImageUriString(int type, String superCategoryName) {
        return getSiriusxmHmiServiceInterface().getImageUriCategoryString(type, superCategoryName);
    }

    /**
     * @brief To get the sports live channel list.
     */
    @Override
    public void getLiveSportsChannelList() {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().initializeLiveSportsInfoList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     * @return Last state of recycler view.
     */
    @Override
    public Parcelable getCategoryRecyclerState(String type) {
        return getSiriusxmHmiData().getRecyclerState(type);
    }

    /**
     * @brief Method to set category recycler view state.
     * @param type : Constant value to distinguish different recycler view state.
     */
    @Override
    public void setCategoryRecyclerState(String type, Parcelable categoryRecyclerState) {
        getSiriusxmHmiData().setRecyclerState(type, categoryRecyclerState);
    }
}
