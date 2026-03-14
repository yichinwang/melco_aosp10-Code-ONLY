/**
 * @file        SiriuxmProgressBarModelImpl.java
 * @brief       This file contains the siriusxm progress bar model implementation
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmProgressBarPresenter;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of siriusxm progress bar model class.
 */
public class SiriusxmProgressBarModelImpl extends MediaBaseModelImpl
        implements ISiriusxmProgressBarModel {

    /**
     * Variable to store object of ISiriusxmProgressBarPresenter.
     */
    private ISiriusxmProgressBarPresenter mSiriusxmProgressBarPresenter;

    /**
     * @brief SiriusxmPlayingModelImpl constructor.
     * @param siriusxmProgressBarPresenter : Object of ISiriusxmProgressBarPresenter.
     */
    public SiriusxmProgressBarModelImpl(ISiriusxmProgressBarPresenter siriusxmProgressBarPresenter) {
        TraceLog.entryLog();
        mSiriusxmProgressBarPresenter = siriusxmProgressBarPresenter;
        // Initialize media base model class
        initBaseModel(mSiriusxmProgressBarPresenter);
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Events add start");

        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE);
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Events add complete");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Received siriusxm AIDL_NOTIFY_LIVE_PROGRESS_CHANGE");
            mSiriusxmProgressBarPresenter.onNotifyLiveProgressChange((LiveProgress) data);
        } else {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
            super.notifyEvent(event, data);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress.
     */
    public LiveProgress getCurrentLiveProgress() {
        return getSiriusxmHmiServiceInterface().getCurrentLiveProgress();
    }
}
