/**
 * @file        SiriusxmBrowseModelImpl.java
 * @brief       This file contains the sxm browse model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowsePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmBrowseModelImpl class.
 *        SiriusxmBrowseModelImpl contains the implementations required sxm browse Model.
 */
public class SiriusxmBrowseModelImpl extends MediaBaseModelImpl implements ISiriusxmBrowseModel {

    /**
     * Variable to store object of ISiriusxmBrowsePresenter.
     */
    private ISiriusxmBrowsePresenter mSiriusxmBrowsePresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmBrowseModelImpl constructor.
     * @param siriusxmBrowsePresenter : Object of ISiriusxmBrowsePresenter.
     */
    public SiriusxmBrowseModelImpl(ISiriusxmBrowsePresenter siriusxmBrowsePresenter) {
        mSiriusxmBrowsePresenter = siriusxmBrowsePresenter;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseModel(mSiriusxmBrowsePresenter);
        // Register hmi events here.
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : Hmi event id.
     * @param data : Hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        super.notifyEvent(event, data);
        if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT) {
            TraceLog.log(Log.INFO, XM_TAG,
                    "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside Browse model");
            Bundle bundle = ((Bundle) data);
            if (bundle != null) {
                String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                mSiriusxmBrowsePresenter.sxmScreenNavigationEvent(screen);
            }
        } else if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST) {
            CategoryInfoList categoryInfo = (CategoryInfoList) data;
            if (categoryInfo != null && categoryInfo.getSuperCategoryList() != null) {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "AIDL_NOTIFY_SUPER_CATEGORY_LIST : size"
                        + categoryInfo.getSuperCategoryList().size());
                getSiriusxmHmiData().setSuperCategoryInfoList(categoryInfo.getSuperCategoryList());
                mSiriusxmBrowsePresenter.onNotifyBrowseSuperCategoryList(categoryInfo.getSuperCategoryList());
            }
        } else if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
            getSiriusxmHmiData().setIsChannelUpdated(true);
            getSiriusxmHmiData().getSuperCategoryInfoList().clear();
            getSiriusxmHmiData().getCategoryHashMap().clear();

            //API call to server to get updated superCategory list.
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME, "Channel List");
            getSuperCategory();
        } else if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY) {
            if ((int) data == MediaConstants.SERVICE_STATUS) {
                mSiriusxmBrowsePresenter.onNotifyServiceReady((int) data);
            }
        } else {
            TraceLog.log(Log.INFO, XM_TAG, "Event not handled:" + event);
            super.notifyEvent(event, data);
        }
    }

    /**
     * @brief  Method to get siriusxm Browse superCategory list.
     * @param serviceStatus : Status of the service.
     * @return List<CategoryInfo/> : Returns list of super category list.
     */
    @Override
    public List<CategoryInfo> getSuperCategoryList(int serviceStatus) {
        ArrayList<CategoryInfo> categoryInfoArrayList = new ArrayList<>();
        if (getSiriusxmHmiServiceInterface().getSuperCategoryList() == null
                || getSiriusxmHmiServiceInterface().getSuperCategoryList().isEmpty()) {
            if (serviceStatus == MediaConstants.DIGIT_ONE) {
                TraceLog.log("category ", "Calling super category API");
                mLogUtility.info(SiriusxmHmiLogIds
                        .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME, "Get super category");
                getSuperCategory();
            } else {
                TraceLog.log("category ", "Service not ready");
            }
        } else {
            TraceLog.log("category", "Adding Super category to array list");
            categoryInfoArrayList.addAll(getSiriusxmHmiServiceInterface().getSuperCategoryList());
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME, "Received in HMIData");
        }
        TraceLog.log("category", "category list size--->" + categoryInfoArrayList.size());
        return categoryInfoArrayList;
    }

    /**
     * @brief This method is used to get the super category list from EMMA.
     */
    private void getSuperCategory() {
        final Handler handler = new Handler();
        handler.post(() -> new Thread(() -> {
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_BROWSE_CATEGORY_PRESENTER_GET_FILTERED_CATEGORY_LIST_CATEGORY_NAME, "supercategory thread");
            getSiriusxmHmiServiceInterface().initializeSuperCategoryInfoList();
        }).start());
    }

    /**
     * @brief Method to set Super category name.
     * @param superCategoryName  : Super category name.
     */
    @Override
    public void setSuperCategoryName(String superCategoryName) {
        getSiriusxmHmiData().setSuperCategoryName(superCategoryName);
    }

    /**
     * @brief  Method to get Super category name.
     * @return string : Super category name.
     */
    @Override
    public String getSuperCategoryName() {
        return getSiriusxmHmiData().getSuperCategoryName();
    }

    /**
     * @brief  Method to get value for is channel change event received.
     * @return boolean : Boolean value for channelUpdated.
     */
    @Override
    public boolean getIsChannelUpdated() {
        return getSiriusxmHmiData().getIsChannelUpdated();
    }
}
