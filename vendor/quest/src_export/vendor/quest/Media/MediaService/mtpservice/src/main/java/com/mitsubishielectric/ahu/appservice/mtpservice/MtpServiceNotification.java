/**
 * @file        MtpServiceNotification.java
 * @brief       Used to pass the notifications to Media Service by handler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Used to pass the notifications to Media Service by handler.
 */
public class MtpServiceNotification implements IMtpServiceNotification {

    /**
     * Member variable for keeping the instance of Handler
     */
    Handler mHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get media handler
     * @param handler media handler send notification back
     */
    public MtpServiceNotification(Handler handler) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = handler;
    }

    /**
     * @brief Service callback method to notify seek change.
     * @param elapsedTime : Elapsed time
     * @param totalDuration : Total duration
     */
    @Override
    public void notifySeekChange(int elapsedTime, int totalDuration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Elapsedtime : " + elapsedTime);
        TraceLog.log(Log.INFO, TAG, "TotalDuration : " + totalDuration);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_SEEK_CHANGE,
                new Integer[]{elapsedTime, totalDuration});
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_PROGRESS_UPDATE);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_PROGRESS_UPDATE, elapsedTime, totalDuration));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify play status.
     * @param playStatus : Play status.
     */
    @Override
    public void notifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "PlayStatus : " + playStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_PLAY_STATUS,
                playStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_PLAY_STATUS, playStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify file Error.
     * @param errorType : Error type
     */
    @Override
    public void notifyError(int errorType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Error type : " + errorType);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_ERROR,
                errorType);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_ERROR_STATUS, errorType));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify DB Error.
     */
    @Override
    public void notifyDbError() {
        TraceLog.entryLog();
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_DB_ERROR);
        mHandler.sendMessage(mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_DB_ERROR));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify shuffle status.
     * @param shuffleStatus : Shuffle status.
     */
    @Override
    public void notifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "ShuffleStatus : " + shuffleStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_SHUFFLE_STATUS,
                shuffleStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_SHUFFLE_STATUS, shuffleStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify repeat status.
     * @param repeatStatus : Repeat status.
     */
    @Override
    public void notifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "RepeatStatus : " + repeatStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_REPEAT_STATUS,
                repeatStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_REPEAT_STATUS, repeatStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify indexing status.
     * @param status : indexing status.
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "IndexingStatus : " + status);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_INDEXING_STATUS,
                status.toString());
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_INDEXING_STATUS, status));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify track change.
     * @param trackInfo : Track info.
     */
    @Override
    public void notifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
            TraceLog.log(Log.INFO, TAG, "TrackInfo media metadata : " + trackInfo.getMediaMetaData());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_TRK_CHNG_TRK_INFO_METADATA,
                    trackInfo.getMediaMetaData().toString());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "trackInfo or media metadata is null ");
        }
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_TRACK_CHANGE);
        mHandler.sendMessage(
                mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_TRACK_CHANGE, trackInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify category list items.
     * @param browseItems : Browse items.
     */
    @Override
    public void notifyCategoryListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseItems : " + browseItems);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_CTGRY_LIST_ITMS_BRW_ITMS,
                browseItems.toString());

        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS, browseItems));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify folder list items
     * @param browseItems : Browse items.
     */
    @Override
    public void notifyFolderListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseItems : " + browseItems);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_FLDR_LIST_ITMS_BRW_ITEMS,
                browseItems.toString());
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS, browseItems));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify mtp device connection status.
     * @param deviceConnectionInfo : Device connection info
     */
    @Override
    public void notifyMtpDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "DeviceConnectionInfo device type: "
                + deviceConnectionInfo.getDeviceType());
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_NOTIFY_MTP_DEVICE_CONNECTION,
                deviceConnectionInfo.toString());
        mHandler.sendMessage(mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_CONNECTION_STATUS,
                deviceConnectionInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify mtp browse category list size.
     * @param listSize : browse list size
     */
    @Override
    public void notifyBrowseCategoryListSize(int listSize) {
        TraceLog.entryLog();
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE);
        mHandler.sendMessage(mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE,
                listSize));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify mtp current playing category list size.
     * @param browseList : current track list items
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST);
        mHandler.sendMessage(mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST,
                browseList));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify that the current play list have changed
     */
    @Override
    public void notifyCurrentPlayListChanged() {
        TraceLog.entryLog();
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify mtp available search character candidates.
     * @param charaCandicates : current character candidates for search.
     */
    @Override
    public void notifyCharacterCandicates(String charaCandicates) {
        TraceLog.entryLog();
        mHandler.removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_CHARACTER_CANDIDATES);
        mHandler.sendMessage(mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_CHARACTER_CANDIDATES,
                charaCandicates
        ));
        TraceLog.exitLog();
    }
}