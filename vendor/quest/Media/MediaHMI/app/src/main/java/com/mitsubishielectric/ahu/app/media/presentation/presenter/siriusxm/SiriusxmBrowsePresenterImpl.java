/**
 * @file        SiriusxmBrowsePresenterImpl.java
 * @brief       Presenter class which contains sxm browse information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmBrowseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmBrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusBrowseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of SiriusxmBrowsePresenterImpl class.
 *        This class contain implementation for siriusxm browse presenter class.
 */
public class SiriusxmBrowsePresenterImpl extends MediaBasePresenterImpl
                implements ISiriusxmBrowsePresenter {

    /**
     * Variable store object of ISiriusBrowseView.
     */
    private ISiriusBrowseView mSiriusBrowseView;

    /**
     * Variable store object of ISiriusxmBrowseModel.
     */
    private ISiriusxmBrowseModel mSiriusxmBrowseModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmBrowsePresenterImpl constructor.
     * @param siriusBrowseView : Object of ISiriusxmBrowseView.
     */
    public SiriusxmBrowsePresenterImpl(ISiriusBrowseView siriusBrowseView) {
        mSiriusBrowseView = siriusBrowseView;
        mSiriusxmBrowseModel = new SiriusxmBrowseModelImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBasePresenter(mSiriusBrowseView, mSiriusxmBrowseModel);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mSiriusBrowseView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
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
        mSiriusBrowseView.onNotifyBrowseSuperCategoryList(superCategoryInfo);
    }

    /**
     * @brief  Method to notify service status ready.
     * @param data : Status of the service.
     */
    @Override
    public void onNotifyServiceReady(int data) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_PRESENTER_ON_NOTIFY_SERVICE_STATE, data);
        mSiriusBrowseView.onNotifyServiceReady(data);
    }

    /**
     * @brief  Method to get Super category name.
     * @return string : Super category name.
     */
    @Override
    public String getSuperCategoryName() {
        return mSiriusxmBrowseModel.getSuperCategoryName();
    }

    /**
     * @brief Method to set Super category name.
     * @param superCategoryName : Super category name.
     */
    @Override
    public void setSuperCategoryName(String superCategoryName) {
        mSiriusxmBrowseModel.setSuperCategoryName(superCategoryName);
    }

    /**
     * @brief  Method to get value for is channel change event received.
     * @return boolean : Boolean value for channelUpdated.
     */
    @Override
    public boolean getIsChannelUpdated() {
        return mSiriusxmBrowseModel.getIsChannelUpdated();
    }
}
