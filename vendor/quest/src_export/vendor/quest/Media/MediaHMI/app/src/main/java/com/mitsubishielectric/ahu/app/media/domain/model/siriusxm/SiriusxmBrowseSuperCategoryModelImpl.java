/**
 * @file      SiriusxmBrowseSuperCategoryModelImpl.java
 * @brief     Model class for Sirius Browse list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowseSuperCategoryPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmBrowseSuperCategoryModelImpl class.
 *        This class contains the implementation for SiriusxmBrowseSuperCategoryModelImpl class.
 */
public class SiriusxmBrowseSuperCategoryModelImpl extends MediaBaseModelImpl implements
        ISiriusxmBrowseSuperCategoryModel {

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
     */
    private ISiriusxmBrowseSuperCategoryPresenter mSiriusxmBrowsePresenter;

    /**
     * @brief Siriusxm browse super category modelImpl constructor.
     * @param siriusxmBrowseSuperCategoryPresenter : Object of ISiriusxmBrowseSuperCategoryPresenter.
     */
    public SiriusxmBrowseSuperCategoryModelImpl(ISiriusxmBrowseSuperCategoryPresenter
                                                  siriusxmBrowseSuperCategoryPresenter) {
        mSiriusxmBrowsePresenter = siriusxmBrowseSuperCategoryPresenter;
        initBaseModel(mSiriusxmBrowsePresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : This event is triggered when the super category
     *              and category list is obtained .
     * @param data : The super category and category list is returned as data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST:
                CategoryInfoList categoryInfo = (CategoryInfoList) data;
                if (categoryInfo != null && categoryInfo.getSuperCategoryList() != null) {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "AIDL_NOTIFY_SUPER_CATEGORY_LIST : size"
                            + categoryInfo.getSuperCategoryList().size());
                    getSiriusxmHmiData().setSuperCategoryInfoList(categoryInfo.getSuperCategoryList());
                    mSiriusxmBrowsePresenter.onNotifyBrowseSuperCategoryList(categoryInfo.getSuperCategoryList());
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY:
                if ((int) data == MediaConstants.SERVICE_STATUS) {
                    mSiriusxmBrowsePresenter.onNotifyServiceReady((int) data);
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Change list event : " + event);
                getSiriusxmHmiData().getSuperCategoryInfoList().clear();
                getSiriusxmHmiData().getCategoryHashMap().clear();

                //API call to server to get updated superCategory list.
                getSiriusxmHmiServiceInterface().initializeSuperCategoryInfoList();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.SUPER_CATEGORY) {
                    mSiriusxmBrowsePresenter.onNotifyLogoUpdateEvent();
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
     * @brief  Method to get siriusxm Browse superCategory list.
     * @return List<CategoryInfo/> : Returns list of super category list.
     * @param serviceStatus : Status of the service.
     */
    @Override
    public List<CategoryInfo> getSuperCategoryList(int serviceStatus) {

        ArrayList<CategoryInfo> categoryInfoArrayList = new ArrayList<>();
        if (getSiriusxmHmiServiceInterface().getSuperCategoryList() == null
                || getSiriusxmHmiServiceInterface().getSuperCategoryList().isEmpty()) {
            if (serviceStatus == 1) {
                TraceLog.log("category ", "Calling super category API");
                getSiriusxmHmiServiceInterface().initializeSuperCategoryInfoList();
            } else {
                TraceLog.log("category ", "Service not ready");
            }
        } else {
            TraceLog.log("category", "Adding Super category to array list");
            categoryInfoArrayList.addAll(getSiriusxmHmiServiceInterface().getSuperCategoryList());
        }
        TraceLog.log("category", "category list size--->" + categoryInfoArrayList.size());
        return categoryInfoArrayList;
    }

    /**
     * @brief  Method to get Sirius service status.
     * @return int : Service state status.
     */
    @Override
    public int getServiceStatusState() {
        return getSiriusxmHmiServiceInterface().getServiceState();
    }
}
