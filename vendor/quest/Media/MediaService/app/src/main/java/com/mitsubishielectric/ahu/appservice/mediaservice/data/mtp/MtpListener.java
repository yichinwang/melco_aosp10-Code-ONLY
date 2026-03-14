/**
 * @file        MtpListener.java
 * @brief       This file contains the implementation of MtpListener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief this class contains mtp service event listener implementation.
 */
public class MtpListener {

    /**
     * Member variable for keeping instance of MtpManager.
     */
    private MtpManager mMtpManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of IMtpServiceListener stub
     */
    private IMtpServiceListener mIMtpServiceListener = new IMtpServiceListener.Stub() {

        /**
         * @brief Service callback method to notify seek change.
         * @param elapsedTime : Elapsed time
         * @param totalDuration : Total duration
         */
        @Override
        public void notifySeekChange(int elapsedTime, int totalDuration) {
            TraceLog.entryLog();
            mMtpManager.notifySeekChange(elapsedTime, totalDuration);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify play status.
         * @param playStatus : Play status.
         */
        @Override
        public void notifyPlayStatus(int playStatus) {
            TraceLog.entryLog();
            mMtpManager.notifyPlayStatus(playStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify file Error.
         * @param errorType : Error type
         */
        @Override
        public void notifyError(int errorType) {
            TraceLog.entryLog();
            mMtpManager.notifyError(errorType);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify DB Error.
         */
        @Override
        public void notifyDbError() {
            TraceLog.entryLog();
            mMtpManager.notifyDbError();
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify shuffle status.
         * @param shuffleStatus : Shuffle status.
         */
        @Override
        public void notifyShuffleStatus(int shuffleStatus) {
            TraceLog.entryLog();
            mMtpManager.notifyShuffleStatus(shuffleStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify repeat status.
         * @param repeatStatus : Repeat status.
         */
        @Override
        public void notifyRepeatStatus(int repeatStatus) {
            TraceLog.entryLog();
            mMtpManager.notifyRepeatStatus(repeatStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify indexing status.
         * @param status : Indexing status.
         */
        @Override
        public void notifyIndexingStatus(MediaIndexingStatus status) {
            TraceLog.entryLog();
            mMtpManager.notifyIndexingStatus(status);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify track change.
         * @param trackInfo : Track info.
         */
        @Override
        public void notifyTrackChange(TrackInfo trackInfo)  {
            TraceLog.entryLog();
            mMtpManager.notifyTrackChange(trackInfo);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify category list items.
         * @param browseItems : Browse items.
         */
        @Override
        public void notifyCategoryListItems(BrowseList browseItems) {
            TraceLog.entryLog();
            mMtpManager.notifyCategoryListItems(browseItems);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify folder list items
         * @param browseItems : Browse items.
         */
        @Override
        public void notifyFolderListItems(BrowseList browseItems) {
            TraceLog.entryLog();
            mMtpManager.notifyFolderListItems(browseItems);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify mtp device connection status.
         * @param deviceConnectionInfo : Device connection info
         */
        @Override
        public void notifyMtpDeviceConnection(DeviceConnectionInfo deviceConnectionInfo)
                throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyConnectionStatus: "
                    + deviceConnectionInfo.getConnectionStatus());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_LSNR_DEV_CONN,
                    deviceConnectionInfo.getConnectionStatus());
            deviceConnectionInfo.setDeviceType(Constants.DeviceType.MTP);
            mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify mtp browse category list size.
         * @param listSize : browse list size
         */
        @Override
        public void notifyBrowseCategoryListSize(int listSize) {
            TraceLog.entryLog();
            mMtpManager.notifyBrowseCategoryListSize(listSize);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify mtp current playing category list size.
         * @param browseList : current track list items
         */
        @Override
        public void notifyCurrentTrackListItems(BrowseList browseList) {
            TraceLog.entryLog();
            mMtpManager.notifyCurrentTrackListItems(browseList);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify the available character candidates.
         * @param characterCandidates : Available character Candidate String.
         */
        @Override
        public void notifyAvailSearchCandicates(String characterCandidates)
                throws RemoteException {
            TraceLog.entryLog();
            mMtpManager.notifyAvailSearchCandicates(characterCandidates);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify that the current play list is changed
         */
        @Override
        public void notifyCurrentPlayListChanged() throws RemoteException {
            TraceLog.entryLog();
            mMtpManager.notifyCurrentPlayListChanged();
            TraceLog.log(Log.INFO, Constants.TAG, "notified current playing list change");
            TraceLog.exitLog();
        }
    };

    /**
     * Constructor of MtpListener.
     */
    public MtpListener(MtpManager mtpManager) {
        mMtpManager = mtpManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get MtpServiceListener object.
     * @return IMtpServiceListener : MtpListener object.
     */
    public IMtpServiceListener getMtpServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIMtpServiceListener;
    }
}
