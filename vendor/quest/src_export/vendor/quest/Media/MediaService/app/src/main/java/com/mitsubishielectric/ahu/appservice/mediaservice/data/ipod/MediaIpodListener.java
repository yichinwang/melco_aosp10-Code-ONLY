/**
 * @file        MediaIpodListener.java
 * @brief       This file contains the ipod service event listener implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This Class contains the ipod service event listener implementation.
 */
public class MediaIpodListener {

    /**
     * Member variable for keeping the instance of IpodManager.
     */
    private IpodManager mIpodManager;

    /**
     * Variable to store object of IipodServiceListener stub
     */
    private IipodServiceListener mIipodServiceListener = new IipodServiceListener.Stub() {

        /**
         * @brief Service callback method to notify device connection details.
         * @param ipodDevice : Ipod device
         */
        @Override
        public void notifyConnectionStatus(MediaIpodDevice ipodDevice) {
            TraceLog.entryLog();
            mIpodManager.notifyConnectionStatus(ipodDevice);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass play status notification.
         * @param playStatus : play status
         * @param usbPort : port number
         */
        @Override
        public void notifyPlayStatus(int playStatus, int usbPort) {
            TraceLog.entryLog();
            mIpodManager.notifyPlayStatus(playStatus, usbPort);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass repeat status notification.
         * @param repeatStatus : repeat status
         */
        @Override
        public void notifyRepeatStatus(int repeatStatus) {
            TraceLog.entryLog();
            mIpodManager.notifyRepeatStatus(repeatStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass progress info  notification.
         * @param trackMSoffset : track progress.
         * @param trackDuration : track duration.
         */
        @Override
        public void notifyOnTrackMsOffsetChanged(int trackMSoffset, int trackDuration) {
            TraceLog.entryLog();
            mIpodManager.notifySeekChange(trackMSoffset, trackDuration);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass track change info  notification.
         * @param ipodTrackInfo : progress info
         */
        @Override
        public void notifyTrackChange(TrackInfo ipodTrackInfo) {
            TraceLog.entryLog();
            mIpodManager.notifyTrackChange(ipodTrackInfo);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass shuffle status notification.
         * @param shuffleStatus : shuffle status
         */
        @Override
        public void notifyShuffleStatus(int shuffleStatus) {
            TraceLog.entryLog();
            mIpodManager.notifyShuffleStatus(shuffleStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass ipod media list notification.
         * @param browseList : media list
         */
        @Override
        public void notifyOnGettingListSuccess(BrowseList browseList) {
            TraceLog.entryLog();
            mIpodManager.notifyOnGettingListSuccess(browseList);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass search list notification.
         * @param searchList : search list data
         */
        @Override
        public void notifyOnGettingSearchListSuccess(BrowseList searchList) {
            TraceLog.entryLog();
            mIpodManager.notifyOnGettingSearchListSuccess(searchList);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass error notification.
         * @param errorStatus : error status
         */
        @Override
        public void notifyError(int errorStatus) {
            TraceLog.entryLog();
            mIpodManager.notifyError(errorStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass indexing notification.
         * @param status : indexing status
         */
        @Override
        public void notifyIndexingStatus(MediaIndexingStatus status) {
            TraceLog.entryLog();
            mIpodManager.notifyIndexingStatus(status);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to pass cover art notification.
         * @param coverArtPath : Cover art path.
         */
        @Override
        public void notifyArtWorkChange(String coverArtPath) {
            TraceLog.entryLog();
            mIpodManager.notifyArtWorkChange(coverArtPath);
            TraceLog.exitLog();
        }

        /**
         * @brief Notifies IAP service is initialized
         */
        @Override
        public void notifyIpodInitSuccess() {
            TraceLog.entryLog();
            mIpodManager.onIpodInitSuccess();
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
            mIpodManager.notifyA2dpConnectionStatusChange(status, usbPort);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify the current track list items
         * @param browseList : Browse list
         */
        @Override
        public void notifyCurrentTrackListItems(BrowseList browseList) throws RemoteException {
            TraceLog.entryLog();
            mIpodManager.notifyCurrentTrackListItems(browseList);
            TraceLog.exitLog();
        }

        @Override
        public void notifyCurrentPlayListChanged() throws RemoteException {
            TraceLog.entryLog();
            mIpodManager.notifyCurrentPlayListChanged();
            TraceLog.log(Log.INFO, Constants.TAG, "notified current playing list change");
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor for MediaIpodListener.
     * @param ipodManager : IpodManager object
     */
    public MediaIpodListener(IpodManager ipodManager) {
        TraceLog.entryLog();
        mIpodManager = ipodManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener object.
     * @return IipodServiceListener : ipod service listener object.
     */
    public IipodServiceListener getIipodServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIipodServiceListener;
    }
}