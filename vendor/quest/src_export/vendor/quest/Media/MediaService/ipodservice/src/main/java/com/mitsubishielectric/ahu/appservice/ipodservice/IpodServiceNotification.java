/**
 * @file        IpodServiceNotification.java
 * @brief       Used to pass the notifications to Media Service by handler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Used to pass the notifications to Media Service by handler.
 */
public class IpodServiceNotification implements IipodServiceNotification {

    /**
     * Member variable for keeping the instance of Handler
     */
    Handler mHandler;

    /**
     * @brief constructor to get media handler
     * @param handler media handler send notification back
     */
    public IpodServiceNotification(Handler handler) {
        mHandler = handler;
    }

    /**
     * @brief This method is used to notify device connection status.
     * @param ipodDevice : Ipod device
     */
    @Override
    public void notifyConnectionStatus(MediaIpodDevice ipodDevice) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants
                .AIDL_IPOD_NOTIFY_CONNECTION_STATUS);
        mHandler.sendMessage(mHandler.obtainMessage(IpodServiceConstants
                .AIDL_IPOD_NOTIFY_CONNECTION_STATUS, ipodDevice));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify play status.
     * @param playStatus : device play status
     * @param usbPort : port number
     */
    @Override
    public void notifyPlayStatus(int playStatus, int usbPort) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_PLAY_STATUS,
                playStatus, usbPort));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass repeat status notification.
     * @param repeatStatus : repeat status
     */
    @Override
    public void notifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_REPEAT_STATUS,
                repeatStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod track progress info status.
     * @param trackMSoffset : progress duration.
     * @param trackDuration : current track duration.
     */
    @Override
    public void notifyOnTrackMsOffsetChanged(int trackMSoffset, int trackDuration) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants.AIDL_IPOD_NOTIFY_PROGRESS_UPDATE);
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_PROGRESS_UPDATE,
                trackMSoffset, trackDuration));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the track info to media service.
     * @param ipodTrackInfo : track info
     */
    @Override
    public void notifyTrackChange(TrackInfo ipodTrackInfo) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants.AIDL_IPOD_NOTIFY_TRACK_CHANGE);
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_TRACK_CHANGE,
                ipodTrackInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass shuffle status notification.
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void notifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_SHUFFLE_STATUS,
                shuffleStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass ipod media list notification.
     * @param browseList : media list
     */
    @Override
    public void notifyonGettingListSuccess(BrowseList browseList) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants
                .AIDL_IPOD_NOTIFY_CATEGORY_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(IpodServiceConstants
                .AIDL_IPOD_NOTIFY_CATEGORY_LIST_ITEMS, browseList));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass search list notification.
     * @param searchList : search list data
     */
    @Override
    public void notifyonGettingSearchListSuccess(BrowseList searchList) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants.AIDL_IPOD_NOTIFY_SEARCH_CATEGORY_LIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_SEARCH_CATEGORY_LIST_ITEMS, searchList));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass error notification.
     * @param errorStatus : error status
     */
    @Override
    public void notifyError(int errorStatus) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_ERROR_STATUS,
                errorStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass indexing notification.
     * @param status : indexing status
     */
    @Override
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_INDEXING_STATUS,
                status));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass cover art notification.
     * @param coverArtPath : Cover art path.
     */
    @Override
    public void notifyArtWorkChange(String coverArtPath) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_COVER_ART_PATH,
                coverArtPath));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod A2dp connection status
     * @param status : A2dp connection status.
     * @param usbPort : Usb port
     */
    @Override
    public void notifyA2dpConnectionStatus(int status, int usbPort) {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_A2DP_CONNECTION_STATUS,
                status, usbPort));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the current track list items
     * @param browseList : Browse list
     */
    @Override
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants.AIDL_IPOD_NOTIFY_CURRENT_TRACKLIST_ITEMS);
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_CURRENT_TRACKLIST_ITEMS,
                browseList));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify that the current play list have changed
     */
    @Override
    public void notifyCurrentPlayListChanged() {
        TraceLog.entryLog();
        mHandler.removeMessages(IpodServiceConstants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED);
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify IAP init success.
     */
    @Override
    public void notifyIpodInitSuccess() {
        TraceLog.entryLog();
        mHandler.sendMessage(mHandler.obtainMessage(
                IpodServiceConstants.AIDL_IPOD_NOTIFY_INIT_SUCCESS));
        TraceLog.exitLog();
    }
}