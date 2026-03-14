/**
 * @file        BtServiceNotification.java
 * @brief       Used to pass the notifications to Media Service by handler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Used to pass the notifications to Media Service by handler.
 */
public class BtServiceNotification implements IBtServiceNotification {

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get media handler
     */
    public BtServiceNotification() {
        BtServiceManager btServiceManager = BtServiceManager.getBtServiceManager();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = new BtServiceHandler(btServiceManager);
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
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_SEEK_CHNG_ELAPSED_AND_TOTAL_DURATN,
                new Integer[]{elapsedTime, totalDuration});
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_PROGRESS_UPDATE);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_PROGRESS_UPDATE, elapsedTime, totalDuration));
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
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_PL_STATUS,
                playStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_PLAY_STATUS, playStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify Errors.
     * @param errorType : Error type
     */
    @Override
    public void notifyError(int errorType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Error type : " + errorType);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_ERR_TYPE,
                errorType);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_ERROR_STATUS, errorType));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify DB Error.
     */
    @Override
    public void notifyDbError() {
        TraceLog.entryLog();
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_DB_ERROR);
        mHandler.sendMessage(mHandler.obtainMessage(Constants.BtAidlTags.NOTIFY_DB_ERROR));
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
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_SHUFFLE_STATUS,
                shuffleStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_SHUFFLE_STATUS, shuffleStatus));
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
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_REPEAT_STATUS,
                repeatStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_REPEAT_STATUS, repeatStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify indexing status.
     * @param status : indexing status.
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaIndexingStatus : " + status);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_INDEXING_STATUS,
                status.getIndexingProgress());
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_INDEXING_STATUS);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_INDEXING_STATUS, status));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify track change.
     * @param trackInfo : Track info.
     */
    @Override
    public void notifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "TrackInfo media metadata : " + trackInfo.getMediaMetaData());
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_TRK_CHNG_METADATA,
                trackInfo.getMediaMetaData().getId());
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_TRACK_CHANGE);
        mHandler.sendMessage(
                mHandler.obtainMessage(Constants.BtAidlTags.NOTIFY_TRACK_CHANGE, trackInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify category list items.
     * @param browseList : Browse list items
     */
    @Override
    public void notifyCategoryListItems(BrowseList browseList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyCategoryListItems browseItems : " + browseList);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_CAT_LIST_ITMS, browseList.getListType());
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_CATEGORY_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_CATEGORY_LIST_ITEMS, browseList));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify current track list items.
     * @param browseList : Browse list items
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyCurrentTrackListItems browseItems : " + browseList);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_CUR_TRA_LIST_ITMS, browseList.getListType());
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_TRACK_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_TRACK_LIST_ITEMS, browseList));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify folder list items
     * @param browseItems : Browse items.
     */
    @Override
    public void notifyFolderListItems(List<BrowseItem> browseItems) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyFolderListItems browseItems : " + browseItems);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_FLDR_LIST_ITMS, browseItems.toString());
        mHandler.removeMessages(Constants.BtAidlTags.NOTIFY_FOLDER_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_FOLDER_LIST_ITEMS, browseItems));
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify BT device connection status.
     * @param deviceConnectionInfo : Device connection info
     */
    @Override
    public void notifyBtDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "DeviceConnectionInfo device type: "
                + deviceConnectionInfo.getDeviceType());
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_BT_DEV_CONNECTN_INFO_DEV_TYPE,
                deviceConnectionInfo.getDeviceType());
        mHandler.sendMessage(mHandler.obtainMessage(Constants.BtAidlTags.NOTIFY_CONNECTION_STATUS,
                deviceConnectionInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify BtService is ready.
     */
    @Override
    public void notifyBtServiceReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "BtService Ready ");
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_SRV_READY);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_BT_SERVICE_READY));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Bt now playing change
     */
    @Override
    public void notifyBtNowPlayingChange() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Now playing changed");
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_BT_NOW_PLAYING_CHANGED));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyEmergency call status" + emergencyCallStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus));
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyLoadInitialBrowseScreen called");
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_LOAD_INITIAL_BROWSE_SCREEN));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify active device change
     * @param activeDeviceId : active Device Id
     */
    @Override
    public void notifyActiveDeviceChange(String activeDeviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyActiveDeviceChange called");
        mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_ACTIVE_DEVICE_CHANGE, activeDeviceId);
        mHandler.sendMessage(mHandler.obtainMessage(
                Constants.BtAidlTags.NOTIFY_ACTIVE_DEVICE_CHANGE, activeDeviceId));
        TraceLog.exitLog();
    }
}