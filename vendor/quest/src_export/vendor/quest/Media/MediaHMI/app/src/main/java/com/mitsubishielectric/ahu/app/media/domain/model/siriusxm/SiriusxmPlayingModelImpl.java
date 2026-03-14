/**
 * @file        SiriusxmPlayingModelImpl.java
 * @brief       This file contains the playback control model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlayingPresenter;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of siriusxm playing model class.
 */
public class SiriusxmPlayingModelImpl extends MediaBaseModelImpl
        implements ISiriusxmPlayingModel {

    /**
     * variable to store object of ISiriusxmPlayingPresenter.
     */
    private ISiriusxmPlayingPresenter mSiriusxmPlayingPresenter;

    /**
     * variable to store object of AsyncTask.
     */
    private AsyncTasker mAsyncTask;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of related channel list.
     */
    private List<ChannelInfo> mRelatedChannelList;

    /**
     * @brief SiriusxmPlayingModelImpl constructor.
     * @param siriusxmPlayingPresenter : object of ISiriusxmPlayingPresenter.
     */
    public SiriusxmPlayingModelImpl(ISiriusxmPlayingPresenter siriusxmPlayingPresenter) {
        mSiriusxmPlayingPresenter = siriusxmPlayingPresenter;
        // Initialize media base model class
        initBaseModel(mSiriusxmPlayingPresenter);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

        // Register the events to be observed.
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_DIRECT_TUNE_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RELATED_LIST_API_ERROR);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_ON_NOTIFY_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST");
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUS_PLAYING_MODEL_GET_PRESET);
                getSiriusxmHmiServiceInterface().getSiriusxmPreset();
                mSiriusxmPlayingPresenter.onNotifyChannelListChange();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                mSiriusxmPlayingPresenter.onNotifyChannelChange((ChannelInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SERVICE_STATE_READY" + (int) data);
                mSiriusxmPlayingPresenter.onNotifyServiceStateReady((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE" + (int) data);
                getSiriusxmHmiData().setSubscriptionStatus((int) data);
                mSiriusxmPlayingPresenter.onNotifySubscriptionStatusChange((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside sxm playing model");
                Bundle bundle = ((Bundle) data);
                if (bundle != null) {
                    String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mSiriusxmPlayingPresenter.sxmScreenNavigationEvent(screen);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST");
                mRelatedChannelList = (List<ChannelInfo>) data;
                mLogUtility.info(SiriusxmHmiLogIds
                                .SXM_PLAYING_MODEL_IMPL_ON_NOTIFY_EVENT_RELATED_CHANNEL_LIST_SIZE,
                        mRelatedChannelList.size());
                updateBannerInChannelList(null);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT");
                getSiriusxmHmiData().setSignalState((boolean) data);
                mSiriusxmPlayingPresenter.onNotifyAntennaStateChangeEvent((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                mSiriusxmPlayingPresenter.onNotifyLogoUpdateEvent((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                getSiriusxmHmiData().setSignalState((boolean) data);
                mSiriusxmPlayingPresenter.onNotifySignalStateChangeEvent((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_DIRECT_TUNE_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.LIVE_CHANNEL) {
                    mSiriusxmPlayingPresenter.onNotifyDirectTuneLogoUpdateEvent();
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA");
                mSiriusxmPlayingPresenter.onNotifyDirectTuneLiveMetaData((MetaData) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SPORTS_BANNER_LIST");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_BANNER_UPDATE_LIST);
                updateBannerInChannelList((List<ChannelInfo>) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RELATED_LIST_API_ERROR:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_RELATED_LIST_API_ERROR");
                if (mRelatedChannelList != null) {
                    mRelatedChannelList.clear();
                }
                mSiriusxmPlayingPresenter.onNotifyRelatedListApiError();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAULT_EVENT");
                mSiriusxmPlayingPresenter.onNotifyFaultEvent((int) data);
                break;

            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription.
     */
    @Override
    public int getSubscriptionStatus() {
        return getSiriusxmHmiData().getSubscriptionStatus();
    }

    /**
     * @brief  Method to get subscription status from service
     * @return int : To fetch the subscription status from the service.
     */
    @Override
    public int getSubscribeStatusService() {
        return getSiriusxmHmiServiceInterface().getSubscriptionStatus();
    }

    /**
     * @brief  This method is used to show the subscription modal popup.
     * @return int : Status of the api call.
     */
    @Override
    public int showSubscriptionModal() {
        return getSiriusxmHmiServiceInterface().showSubscriptionModal();
    }

    /**
     * @brief Method to return the service state.
     * @return int : Service state.
     */
    @Override
    public int getServiceState() {
        return getSiriusxmHmiServiceInterface().getServiceState();
    }

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param replayPressed : Boolean value for Replay Button is pressed.
     */
    @Override
    public void setPlaybackPressed(boolean replayPressed) {
        getSiriusxmHmiData().setPlaybackPressed(replayPressed);
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    @Override
    public void setReplayToggleState(boolean state) {
        getSiriusxmHmiServiceInterface().setReplayToggleState(state);
    }

    /**
     * @brief  This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    @Override
    public boolean getReplayToggleState() {
        return getSiriusxmHmiServiceInterface().getReplayToggleState();
    }

    /**
     * @brief Method to kill the timer task.
     */
    @Override
    public void cancelRelatedAsyncTask() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BEFORE_CANCEL,
                "cancelRelatedAsyncTask entry");
        if (mAsyncTask != null) {
            String status = getStatusAsync(mAsyncTask);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BEFORE_CANCEL, status);
            mAsyncTask.cancel(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update channel list with sports contextual banner list.
     * @param bannerList : List of contextual banner needed for sports channel.
     */
    private void updateBannerInChannelList(List<ChannelInfo> bannerList) {
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "updateBannerInChannelList");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_UPDATE_BANNER_IN_CHANNEL_LIST);
        if (mAsyncTask != null) {
            String status = getStatusAsync(mAsyncTask);

            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BEFORE_CANCEL, status);
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Async task status before cancel" + mAsyncTask.getStatus());

            mAsyncTask.cancel(false);

            status = getStatusAsync(mAsyncTask);

            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_AFTER_CANCEL, status);
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Async task status after cancel" + mAsyncTask.getStatus());

            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STATUS_BOOLEAN,
                    mAsyncTask.isCancelled());
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Async task status boolean value" + mAsyncTask.isCancelled());
            if (mAsyncTask.isCancelled()) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_CANCELED);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "async task canceled");
            }

        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_IS_NULL);
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "Async task is null");
        }
        if (mAsyncTask == null || mAsyncTask.getStatus() == AsyncTask.Status.FINISHED
                || mAsyncTask.isCancelled()) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "New Async task started");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_STARTED);

            mAsyncTask = new AsyncTasker();
            mAsyncTask.execute(bannerList);

        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_NOT_STARTED);
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "New Async task not started");
        }
    }

    /**
     * @brief Method to get status of async task.
     * @param mAsyncTask : Object of Async task.
     */
    private String getStatusAsync(AsyncTask mAsyncTask) {
        String status = "";
        if (mAsyncTask != null) {
            if (mAsyncTask.getStatus().equals(AsyncTask.Status.RUNNING)) {
                status = "RUNNING";
            } else if (mAsyncTask.getStatus().equals(AsyncTask.Status.PENDING)) {
                status = "PENDING";
            } else if (mAsyncTask.getStatus().equals(AsyncTask.Status.FINISHED)) {
                status = "FINISHED";
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getStatusAsync : AsyncTask not handled");
            }
        }
        return status;
    }

    /**
     * @brief Method to process comparison between two objects.
     * @param channelInfo       : Object of Related ChannelInfo class.
     * @param bannerChannelInfo : Object of sports banner ChannelInfo class
     */
    private void processListComparison(ChannelInfo channelInfo, ChannelInfo bannerChannelInfo) {
        if (channelInfo.getChannelNumber() == bannerChannelInfo.getChannelNumber()
                && channelInfo.isSubscribed() && !channelInfo.isUpSell()) {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "SCB processListComparison: related ch:"
                    + channelInfo.getChannelNumber() + "contextual banner"
                    + bannerChannelInfo.getContextualBanner());
            channelInfo.setContextualBanner(bannerChannelInfo.getContextualBanner());
            channelInfo.setChannelType(bannerChannelInfo.getChannelType());
        }
    }

    /**
     * @brief Async class for comparing the related channel list with sports event list.
     */
    private class AsyncTasker extends AsyncTask<List<ChannelInfo>, Void, Void> {

        /**
         * @brief Method to get status of async task.
         * @param lists : List obtained from sports event.
         */
        @Override
        protected Void doInBackground(List<ChannelInfo>... lists) {
            mAsyncTask.execute(() -> {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "SCB updateBannerInChannelList: related list");
                List<ChannelInfo> bannerChannelList = new ArrayList<>();
                if (lists == null) {
                    bannerChannelList = getSiriusxmHmiServiceInterface().getSportsBannerList();
                } else {
                    bannerChannelList = lists[0];
                }
                if (bannerChannelList != null) {
                    mLogUtility.info(SiriusxmHmiLogIds
                            .SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED_BANNER_LIST_SIZE, bannerChannelList.size());
                }
                if (mRelatedChannelList != null && !mRelatedChannelList.isEmpty()
                        && bannerChannelList != null && !bannerChannelList.isEmpty()) {
                    for (ChannelInfo channelInfo : mRelatedChannelList) {
                        for (ChannelInfo bannerChannelInfo : bannerChannelList) {
                            mLogUtility.info(SiriusxmHmiLogIds
                                    .SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_EXECUTED_CONTEXTUAL_BANNER,
                                    channelInfo.getContextualBanner());
                            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                                    "SCB updateBannerInChannelList: related loop ch:"
                                            + channelInfo.getChannelNumber() + "contextual banner"
                                            + bannerChannelInfo.getContextualBanner());
                            processListComparison(channelInfo, bannerChannelInfo);
                        }
                    }
                }
            });
            return null;
        }

        /**
         * @brief Async task method onPostExecute.
         */
        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "onPostExecute");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYING_MODEL_IMPL_NEW_ASYNC_TASK_ON_POST_EXECUTE);
            mSiriusxmPlayingPresenter.onNotifyRelatedChannelList(mRelatedChannelList);
        }
    }

    /**
     * @brief  This method is called to tune channel with direction of knob.
     * @param  direction : HardKeyDirection next or previous.
     * @param  step      : Step size.
     * @return int       : Api call status success or fail.
     */
    @Override
    public int tuneChannelWithStep(int direction, int step) {
        return getSiriusxmHmiServiceInterface().tuneChannelWithStep(direction, step);
    }
}