/**
 * @file        MediaBtListener.java
 * @brief       This file contains the implementation of MediaBtListener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief this class contains BT service event listener implementation.
 */
public class MediaBtListener extends IBtServiceListener.Stub {

    /**
     * Member variable for keeping instance of BtManager.
     */
    private BtManager mBtManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Constructor of MediaBtListener.
     */
    public MediaBtListener(BtManager btManager) {
        mBtManager = btManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Service callback method to notify seek change.
     * @param elapsedTime : Elapsed time
     * @param totalDuration : Total duration
     */
    @Override
    public void notifySeekChange(int elapsedTime, int totalDuration) {
        TraceLog.entryLog();
        mBtManager.notifySeekChange(elapsedTime, totalDuration);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify play status.
     * @param playStatus : Play status.
     */
    @Override
    public void notifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mBtManager.notifyPlayStatus(playStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify file Error.
     * @param errorType : Error type
     */
    @Override
    public void notifyError(int errorType) {
        TraceLog.entryLog();
        mBtManager.notifyError(errorType);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify DB Error.
     */
    @Override
    public void notifyDbError() {
        TraceLog.entryLog();
        mBtManager.notifyDbError();
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify shuffle status.
     * @param shuffleStatus : Shuffle status.
     */
    @Override
    public void notifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mBtManager.notifyShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify repeat status.
     * @param repeatStatus : Repeat status.
     */
    @Override
    public void notifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mBtManager.notifyRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify indexing status.
     * @param status : Indexing status.
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        mBtManager.notifyIndexingStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify track change.
     * @param trackInfo : Track info.
     */
    @Override
    public void notifyTrackChange(TrackInfo trackInfo)  {
        TraceLog.entryLog();
        mBtManager.notifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify category list items.
     * @param browseList : Browse items.
     */
    @Override
    public void notifyCategoryListItems(BrowseList browseList) {
        TraceLog.entryLog();
        mBtManager.notifyCategoryListItems(browseList);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify current playing category list size.
     * @param browseList : current track list items
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        mBtManager.notifyCurrentTrackListItems(browseList);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify folder list items
     * @param browseItems : Browse items.
     */
    @Override
    public void notifyFolderListItems(List<BrowseItem> browseItems) {
        TraceLog.entryLog();
        mBtManager.notifyFolderListItems(browseItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify BT device connection status.
     * @param deviceConnectionInfo : Device connection info
     */
    @Override
    public void notifyBtDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyConnectionStatus: "
                + deviceConnectionInfo.getConnectionStatus());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_LSNR_NTFY_BT_DEVICE_CONN_NOTIFY_CONN_STATUS,
                deviceConnectionInfo.getConnectionStatus());
        mBtManager.notifyConnectionStatus(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify BtService is ready.
     */
    @Override
    public void notifyBtServiceReady() {
        TraceLog.entryLog();
        mBtManager.notifyBtServiceReady();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Bt Now playing changed.
     */
    @Override
    public void notifyBtNowPlayingChange() {
        TraceLog.entryLog();
        mBtManager.notifyBtNowPlayingChange();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     * @exception RemoteException : handles remote exception
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus" + emergencyCallStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_LSNR_NTFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
        mBtManager.notifyEmergencyCallStatus(emergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyLoadInitialBrowseScreen");
        mBtManager.notifyLoadInitialBrowseScreen();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass cover art notification.
     * @param activeDeviceId : Cover art path.
     */
    @Override
    public void notifyActiveDeviceChange(String activeDeviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyActiveDeviceChange");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_LSNR_NTFY_ACTV_DVC_CHNG,
                "activeDeviceId:" + activeDeviceId);
        mBtManager.notifyActiveDeviceChange(activeDeviceId);
        TraceLog.exitLog();
    }
}
