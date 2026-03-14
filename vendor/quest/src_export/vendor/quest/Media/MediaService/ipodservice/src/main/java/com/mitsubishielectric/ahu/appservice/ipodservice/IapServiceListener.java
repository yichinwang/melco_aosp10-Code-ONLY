/**
 * @file        IapServiceListener.java
 * @brief       Class for listen iap service changes to notify ipodservice.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxyListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Class for listen iap service changes to notify ipodservice.
 */
public class IapServiceListener  {

    /**
     * Member variable to keep the instance for IpodDeviceManager.
     */
    private IpodDeviceManager mIpodDeviceManager;

    /**
     * Member variable to keep the instance for IpodDeviceManager.
     */
    private IpodPlayerManager mIpodPlayerManager;

    /**
     * Member variable to keep the instance for IpodDeviceManager.
     */
    private IpodBrowseManager mIpodBrowseManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep the instance for IpodIapManagerProxyListener.
     */
    private IpodIapManagerProxyListener mIpodIapManagerProxyListener =
            new IpodIapManagerProxyListener() {

        /**
         * @brief Call back method for init success.
         */
        @Override
        public void onIpodIapInitSuccessful() {
            TraceLog.entryLog();
            mIpodDeviceManager.onIpodInitSuccess();
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method for iPod init error.
         */
        @Override
        public void onIpodIapInitError() {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method for track duration.
         * @param duration : Track duration
         */
        @Override
        public void onTrackMsDuration(long duration) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onTrackMsDuration : " + duration);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_TRK_MS_DURATION, String.valueOf(duration));
            mIpodPlayerManager.onTrackTotalDurationChanged(duration);
            TraceLog.exitLog();
        }

        /**
         * @brief Method which is invoked by iap service contains the details about
         *        iPod device connection
         * @param connectionStatus : device connection status
         * @param ipodDevice : device connection status
         */
        @Override
        public void onConnectStatusChanged(int connectionStatus, IpodDevice ipodDevice) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "Connection status:" + connectionStatus + ":" + ipodDevice);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_CONNECTION_STATUS, connectionStatus);
            if (ipodDevice != null) {
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_IPOD_DEV,
                        ipodDevice.getUsbDevice().getDeviceName());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IapServiceListener onConnectStatusChanged ipodDevice");
            }
            mIpodDeviceManager.onConnectStatusChanged(connectionStatus, ipodDevice);
            TraceLog.exitLog();
        }

        /**
         * @brief Method which is invoked by iap service contains the play status
         * @param play : device play status
         */
        @Override
        public void onPlayStatusChanged(int play) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "PlayStatus:" + play);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_PL_STATUS, play);
            mIpodPlayerManager.onPlayStatusChanged(play);
            TraceLog.exitLog();
        }

        /**
         * @brief Method for on track index change.
         */
        @Override
        public void onTrackIndexChanged() {
            TraceLog.entryLog();
            mIpodPlayerManager.onTrackIndexChanged();
            TraceLog.exitLog();
        }

        /**
         * @brief Call back for Cover art fetch success.
         * @param path : Cover art bit map
         */
        @Override
        public void onGettingArtworkDataSuccess(String path) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onGettingArtworkDataSuccess:" + path);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_ARTWORK_DATA_SUCCESS_PATH, path);
            mIpodPlayerManager.onIpodArtworkChanged(path);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method for A2dp status changed.
         * @param status : Status
         * @param usbPort : Usb port
         */
        @Override
        public void onA2dpConnectStatusChanged(int status, int usbPort) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "A2dpconnection status:" + status);
            TraceLog.log(Log.INFO, TAG, "A2dpconnected port:" + usbPort);
            mIpodPlayerManager.notifyA2dpConnectionStatus(status, usbPort);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is for notify error status.
         * @param errorStatus : error status.
         */
        @Override
        public void onIpodErrorNotification(int errorStatus) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onIpodErrorNotification:"
                    + errorStatus);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_IPOD_ERR_NOTIFICATION, errorStatus);
            mIpodPlayerManager.handleIpodError(errorStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is for Getting IpodTrackInfo Success
         * @param ipodId3Info : ipod id info
         */
        @Override
        public void onGettingTrackInfoSuccess(IpodId3Info ipodId3Info) {
            TraceLog.entryLog();
            if (ipodId3Info != null) {
                TraceLog.log(Log.INFO, TAG, "onGettingTrackInfoSuccess:"
                        + ipodId3Info.toString());
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_TRK_INFO_SUCCESS,
                        ipodId3Info.getTitle());
                mIpodPlayerManager.onTrackInfoChanged(ipodId3Info);
                mIpodBrowseManager.onTrackInfoChanged(ipodId3Info);
                TraceLog.exitLog();
            } else {
                TraceLog.log(Log.ERROR, TAG, "onGettingTrackInfoSuccess: Null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IapServiceListener onGettingTrackInfoSuccess ipodId3Info");
            }
        }

        /**
         * @brief Method is for Getting search result
         * @param ipodMediaInfo : ipod id info
         */
        @Override
        public void onGettingSearchListSuccess(IpodMediaInfo ipodMediaInfo) {
            TraceLog.entryLog();
            if (ipodMediaInfo != null) {
                TraceLog.log(Log.INFO, TAG, "onGettingSearchListSuccess:"
                        + ipodMediaInfo.toString());
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_SEARCH_LIST_SUCCESS,
                        ipodMediaInfo.toString());
                mIpodBrowseManager.extractBrowseData(ipodMediaInfo, Constants.BrowseListType.BROWSE_SEARCH);
                TraceLog.exitLog();
            } else {
                TraceLog.log(Log.ERROR, TAG, "onGettingSearchListSuccess: Null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IapServiceListener onGettingSearchListSuccess ipodMediaInfo");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Callback method to notify scan progress.
         * @param port : Port number
         * @param progress : scan progress
         * @param count  : media files count
         */
        @Override
        public void onMediaUpdateProgress(int port, int progress, int count) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "Update progress:" + progress + "Count:" + count + "Port:" + port);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_MEDIA_PROGRESS_UPDATE,
                    new Integer[]{port, progress, count});
            mIpodPlayerManager.onMediaUpdateProgress(port, progress, count);
            mIpodBrowseManager.onMediaUpdateProgress(port, progress, count);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method to indicate cover art change.
         * @param coverArtPath : Cover Art Path
         */
        @Override
        public void onIpodArtworkChanged(String coverArtPath) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onIpodArtworkChanged:" + coverArtPath);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ARTWORK_CHNGD_PATH, coverArtPath);
            mIpodPlayerManager.onIpodArtworkChanged(coverArtPath);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method for ABC jump index.
         * @param list : Ipod ABC jump index
         */
        @Override
        public void onGettingIpodJumpSuccess(List<IpodJumpIndexInfo> list) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onGettingIpodJumpSuccess:" + list);
            if (list != null) {
                mLogUtility.info(IpodServiceLogIds
                        .IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_IPOD_JUMP_SUCCESS_LIST, list.toString());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IapServiceListener onGettingIpodJumpSuccess list");
            }
            mIpodBrowseManager.onJumpListSuccess(list);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method ipod event.
         * @param type : Callback type
         * @param data1 : Reserved parameter
         * @param data2 : Reserved parameter
         */
        @Override
        public void onIpodEvent(int type, long data1, long data2) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "type:" + type + "data1:" + data1 + "data2:" + data2);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_IPODEVENT,
                    new Integer[]{type, (int) data1, (int) data2});
            mIpodPlayerManager.onIpodEvent(type, data1, data2);
            mIpodDeviceManager.onIpodEvent(type);
            mIpodBrowseManager.onIpodEvent(type, data1);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method for ipod app change event.
         * @param appName : application name
         * @param appBundleid : application id
         */
        @Override
        public void onIpodAppInfoChanged(String appName, String appBundleid) {
            TraceLog.log(Log.INFO, TAG, "appName:" + appName + "appBundleid:" + appBundleid);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_APP_INFO_CHNG,
                    "appName:" + appName + "appBundleid:" + appBundleid);
            mIpodPlayerManager.onIpodAppInfoChanged(appName, appBundleid);
        }

        /**
         * @brief Method is to inform repeat mode changed status.
         * @param repeatMode : repeat mode
         */
        @Override
        public void onRepeatModeChanged(int repeatMode) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onRepeatModeChanged:" + repeatMode);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_REPEAT_MOD_CHNGD, repeatMode);
            mIpodPlayerManager.onRepeatModeChanged(repeatMode);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is to inform track off set changed.
         * @param trackMSoffset : track off set
         */
        @Override
        public void onTrackMsOffsetChanged(long trackMSoffset) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "TrackMsOffsetChanged:" + trackMSoffset);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_TRK_MS_OFFSET_CHNGD,
                    String.valueOf(trackMSoffset));
            mIpodPlayerManager.onTrackMsOffsetChanged((int) trackMSoffset);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is to inform shuffle mode changed.
         * @param shuffleMode : shuffle mode change
         */
        @Override
        public void onShuffleModeChanged(int shuffleMode) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onShuffleModeChanged:" + shuffleMode);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_SHUFFLE_MOD_CHNGD, shuffleMode);
            mIpodPlayerManager.onShuffleModeChanged(shuffleMode);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is to inform ElapsedTimeAvailable status.
         * @param status : Elapsed time available status.
         */
        @Override
        public void onElapsedTimeAvailable(int status) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onElapsedTimeAvailable:" + status);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_IAP_SRV_LISTNR_ON_ELAPSED_TIME_CHANGED, status);
            mIpodPlayerManager.onElapsedTimeAvailable(status);
            TraceLog.exitLog();
        }

        /**
         * @brief Method is to inform Track num changed status.
         * @param trackCount : Track count
         */
        @Override
        public void onTracksNumChanged(int trackCount) {
            TraceLog.entryLog();
            mIpodPlayerManager.onTracksNumChanged(trackCount);
            mIpodBrowseManager.onTracksNumChanged(trackCount);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief public constructor of IapServiceListener
     * @param ipodDeviceManager : IpodDeviceManager instance
     * @param ipodPlayerManager : IpodPlayerManager instance
     * @param ipodBrowseManager : IpodBrowseManager instance
     */
    public IapServiceListener(IpodDeviceManager ipodDeviceManager, IpodPlayerManager
            ipodPlayerManager, IpodBrowseManager ipodBrowseManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mIpodDeviceManager = ipodDeviceManager;
        mIpodPlayerManager = ipodPlayerManager;
        mIpodBrowseManager = ipodBrowseManager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the instance of IpodIapManagerProxyListener.
     * @return IpodIapManagerProxyListener : Instance of IpodIapManagerProxyListener
     */
    public IpodIapManagerProxyListener getIpodListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodIapManagerProxyListener;
    }
}
