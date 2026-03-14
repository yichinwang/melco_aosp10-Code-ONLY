/**
 * @file        SiriusxmProgressBarPresenterImpl.java
 * @brief       This file contains the siriusxm progress bar presenter implementation.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmProgressBarModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmProgressBarModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmProgressBarView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * @brief Implementation of siriusxm progress bar Presenter class.
 *        This class contain implementation for siriusxm progress bar presenter class.
 */
public class SiriusxmProgressBarPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmProgressBarPresenter {

    /**
     * Variable to store live string text.
     */
    private static final String LIVE_TEXT = "LIVE";

    /**
     * Variable to store object of ISiriusxmProgressBarView.
     */
    private ISiriusxmProgressBarView mSiriusxmPlaybackControlView;

    /**
     * Variable to store object of ISiriusxmPlayingModel.
     */
    private ISiriusxmProgressBarModel mSiriusxmProgressBarModel;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief SiriusxmProgressBarPresenterImpl constructor.
     * @param siriusxmProgressBarView : Object of ISiriusxmProgressBarView.
     */
    public SiriusxmProgressBarPresenterImpl(ISiriusxmProgressBarView siriusxmProgressBarView) {
        mSiriusxmPlaybackControlView = siriusxmProgressBarView;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmProgressBarModel = new SiriusxmProgressBarModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mSiriusxmPlaybackControlView, mSiriusxmProgressBarModel);
    }

    /**
     * @brief This method is used to notify the live progress update for now playing screen.
     * @param liveProgress : Object for live progress now playing update details.
     */
    @Override
    public void onNotifyLiveProgressChange(LiveProgress liveProgress) {
        TraceLog.entryLog();
        handleLiveProgress(liveProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief This method handles the live progress related content and update the view based on it.
     * @param liveProgress : Object for live progress now playing update details.
     */
    private void handleLiveProgress(LiveProgress liveProgress) {
        TraceLog.entryLog();
        if (liveProgress != null) {
            int totalBuffer = MediaConstants.CONST_ZERO;
            int playPoint = MediaConstants.CONST_ZERO;
            long timeStamp = liveProgress.getTimeToLive();
            int bufferFillPercentOfTot = liveProgress.getBufferFillPercentOfTotalBuffer();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PROGRESS_BAR_TIME_STAMP, (int) timeStamp);
            if ((bufferFillPercentOfTot != MediaConstants.CONST_ZERO) || (timeStamp
                    != MediaConstants.CONST_ZERO)) {
                if (timeStamp != MediaConstants.CONST_ZERO) {
                    // For setting play point on non-live condition.
                    playPoint = liveProgress.getBufferFillPercentOfTotalBuffer()
                            - liveProgress.getPlayPercentOfTotalBuffer();
                }
                totalBuffer = bufferFillPercentOfTot;
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PROGRESS_BAR_BUFFER_PERCENT, playPoint);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PROGRESS_BAR_TOTAL_BUFFER, totalBuffer);
            TraceLog.log(Log.INFO, TAG, " bufferPercent : "
                    + playPoint + " totalBuffer : " + totalBuffer + "bufferFillPercent : "
                    + bufferFillPercentOfTot + " timeStamp:" + timeStamp);
            mSiriusxmPlaybackControlView.playPercentOfFilledBuffer(playPoint);
            mSiriusxmPlaybackControlView.totalBufferPercent(totalBuffer);
            String timeStampText = LIVE_TEXT;
            if (timeStamp > MediaConstants.CONST_ZERO) {
                String hm;
                // timeStamp < 1hr progress buffer
                if (timeStamp < SiriusXmConstants.SIRIUSXM_PROGRESS_BAR_HOUR) {
                    hm = String.format(Locale.ENGLISH, "%02d:%02d",
                            TimeUnit.MILLISECONDS.toMinutes(timeStamp) - TimeUnit.HOURS
                                    .toMinutes(TimeUnit.MILLISECONDS.toHours(timeStamp)),
                            TimeUnit.MILLISECONDS.toSeconds(timeStamp) - TimeUnit.MINUTES
                                    .toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeStamp)));

                    TraceLog.log(Log.INFO, TAG, " hm : " + hm);
                    timeStampText = "-" + hm;
                } else {
                    // Fix for CACDF-104952, blocks if timeStamp > 1hr
                    timeStamp = SiriusXmConstants.SIRIUSXM_PROGRESS_BAR_HOUR;
                    hm = String.format(Locale.ENGLISH, "%02d:%02d:%02d",
                            TimeUnit.MILLISECONDS.toHours(timeStamp),
                            TimeUnit.MILLISECONDS.toMinutes(timeStamp) - TimeUnit.HOURS
                                    .toMinutes(TimeUnit.MILLISECONDS.toHours(timeStamp)),
                            TimeUnit.MILLISECONDS.toSeconds(timeStamp) - TimeUnit.MINUTES
                                    .toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeStamp)));
                    TraceLog.log(Log.INFO, TAG, " hm : " + hm);
                    timeStampText = "-" + hm;
                }
                mSiriusxmPlaybackControlView.updateTimeStamp(timeStampText);
            } else {
                mSiriusxmPlaybackControlView.updateLiveTimeStamp();
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PROGRESS_BAR_TIME_STAMP, timeStampText);
        } else {
            TraceLog.log(Log.INFO, TAG, "LiveProgress data is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress.
     */
    public LiveProgress getCurrentLiveProgress() {
        LiveProgress liveProgress = mSiriusxmProgressBarModel.getCurrentLiveProgress();
        handleLiveProgress(liveProgress);
        return liveProgress;
    }
}