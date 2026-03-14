/*
 * @file      LogoDownloadTask.java
 * @brief     This is the class is an ASYNC Task to download channel logos.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.AsyncTask;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.VectorLiveChannel;

import java.util.ArrayList;

/**
 * @brief This is the class is an ASYNC Task to download channel logos.
 */

public class ChannelListDownloadTask extends AsyncTask<VectorLiveChannel, Void, Void> {

    /**
     * Variable for handling channel channel list download task id.
     */
    private final int mId;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of the class.
     */
    public ChannelListDownloadTask() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mId = SiriusxmCommonInfo.getInstance().getChannelListCountId();
        TraceLog.exitLog();
    }

    @Override
    protected Void doInBackground(VectorLiveChannel... vectorLiveChannels) {
        TraceLog.entryLog();
        if (vectorLiveChannels != null
                && vectorLiveChannels.length >= 1
                && vectorLiveChannels[0] != null) {
            mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_STATUS,
                    "doInBackground : Channel logo download started.");
            VectorLiveChannel vectorLiveChannel = vectorLiveChannels[0];
            // Save Channel list.
            saveChannelList(vectorLiveChannel);
            if (!isCancelled()) {
                // Notify channel list ready.
                SiriusxmCommonInfo.getInstance().setChannelListReady(true);
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyChannelList();
                mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_STATUS, "doInBackground : Channel list is ready");
                // Get logos.
                saveChannelLogo(vectorLiveChannel);
            }
        }
        TraceLog.exitLog();
        return null;
    }

    @Override
    protected void onCancelled() {
        super.onCancelled();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onCancelled: " + mId);
    }

    @Override
    protected void onPostExecute(Void aVoid) {
        super.onPostExecute(aVoid);
        SiriusxmCommonInfo.getInstance().setCurrentListUpdateEvent(SxmConstants.ChannelChange.NONE);
    }

    /**
     * @brief This method is used to save channel list.
     * @param vectorLiveChannel : Emma object for list of channels.
     */
    private void saveChannelList(VectorLiveChannel vectorLiveChannel) {
        // CACDF-107741 : Issue fix for explicit channels in linear tuner.
        SiriusxmServiceManager.getInstance().getBlockExplicit();
        boolean isBlockExplicitOn = SiriusxmCommonInfo.getInstance().isBlockExplicit();
        mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_DOWNLOAD_TASK_SIZE, "getChannels  "
                + "list size : " + vectorLiveChannel.size() + "isBlockExplicit"  + isBlockExplicitOn);
        ArrayList<ChannelInfo> channelInfoList = new ArrayList<>();
        ArrayList<ChannelInfo> nonMatureList = new ArrayList<>();
        int explicitIndex = 0;
        for (int i = 0; i < vectorLiveChannel.size(); i++) {
            if (isCancelled()) {
                break;
            }
            LiveChannel channel = vectorLiveChannel.at(i);
            ChannelInfo channelInfo = SiriusxmObjectConverter.getInstance().getChannelInfo(channel);
            channelInfo.setChannelIndex(i);
            channelInfoList.add(channelInfo);
            if (isBlockExplicitOn && !channel.isMature()) {
                ChannelInfo matureChannelInfo = new ChannelInfo(channelInfo);
                matureChannelInfo.setChannelIndex(explicitIndex);
                explicitIndex++;
                nonMatureList.add(matureChannelInfo);
            }
        }
        if (!isBlockExplicitOn) {
            nonMatureList = channelInfoList;
        }
        String msg = "Channel list size "
                + "[mature: " + channelInfoList.size()
                + ", nonMature: " + nonMatureList.size() + "]";
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, msg);
        mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_DOWNLOAD_TASK_SIZE, msg);
        if (!isCancelled()) {
            SiriusxmCommonInfo.getInstance().setChannelInfoList(nonMatureList);
            SiriusxmCommonInfo.getInstance().setAllChannelList(channelInfoList);
            SiriusxmCommonInfo.getInstance().setChannelListReady(true);
        }
    }

    /**
     * @brief This method is used to save channel logos for channels.
     * @param vectorLiveChannel : Emma object for list of channels.
     */
    private void saveChannelLogo(VectorLiveChannel vectorLiveChannel) {
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifyImageUpdateState(new DownloadingImageStatus(
                        SiriusxmConstants.ImageType.CHANNEL_LIST_LOGO,
                        SiriusxmConstants.ImageState.LOADING));
        final long size = vectorLiveChannel.size();
        final Counter counter = new Counter(size);
        for (int i = 0; i < size; i++) {
            if (isCancelled()) {
                break;
            }
            LiveChannel channel = vectorLiveChannel.at(i);
            AsyncResult<String> asyncResult = new AsyncResult<String>() {
                @Override
                public void success(String value) {
                    counter.incrementCount();
                    checkAndNotify(counter.isLimitReached());
                }
            };
            FwImages.getChannelLogo(channel, asyncResult, null);
        }
    }

    /**
     * @brief This method will check and notify the image update status.
     * @param isLimitReached : The limit reached or not.
     */
    private void checkAndNotify(boolean isLimitReached) {
        if (isLimitReached && !isCancelled()) {
            mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_STATUS, "checkAndNotify : Channel logo download ended.");
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyImageUpdateState(new DownloadingImageStatus(
                            SiriusxmConstants.ImageType.CHANNEL_LIST_LOGO,
                            SiriusxmConstants.ImageState.READY));
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .onNotifyLogoUpdateEvent(SiriusxmConstants.LogoItem.LIVE_CHANNEL);
        }
    }
}
