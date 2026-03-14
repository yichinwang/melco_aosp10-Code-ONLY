/**
 * @file        StatusMessagePresenterImpl.java
 * @brief       This file contains the status message presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.IStatusMessageModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.StatusMessageModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IStatusMessageView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation of StatusMessage Presenter class.
 *        StatusMessagePresenterImpl class contain implementation for StatusMessage presenter class.
 */
public class StatusMessagePresenterImpl extends MediaBasePresenterImpl
        implements IStatusMessagePresenter {

    /**
     * variable to store object of IStatusMessageView
     */
    private IStatusMessageView mStatusMessageView;

    /**
     * variable to store object of IStatusMessageModel
     */
    private IStatusMessageModel mStatusMessageModel;

    /**
     * @brief StatusMessagePresenterImpl constructor
     * @param statusMessageView : object of IStatusMessageView
     */
    public StatusMessagePresenterImpl(IStatusMessageView statusMessageView) {
        mStatusMessageView = statusMessageView;
        mStatusMessageModel = new StatusMessageModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mStatusMessageView, mStatusMessageModel);
    }

    /**
     * @brief method to get current metadata
     * @return TrackInfo: track information
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mStatusMessageModel.getCurrentTrackInfo();
    }

    /**
     * @brief  Method to get Device Name.
     * @param  sourceType : source type.
     * @return String : string value of the device name.
     */
    @Override
    public String getDeviceName(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mStatusMessageModel.getDeviceName(sourceType);
    }

    /**
     * @brief Method to activate alexa session
     */
    @Override
    public void getStartedButtonActivated() {
        TraceLog.entryLog();
        mStatusMessageModel.getStartedButtonActivated();
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify track change
     * @param trackInfo : track information
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mStatusMessageView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }
}
