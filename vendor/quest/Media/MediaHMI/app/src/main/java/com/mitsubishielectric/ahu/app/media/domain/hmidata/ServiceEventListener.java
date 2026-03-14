/**
 * @file      ServiceEventListener.java
 * @brief     This file contains the media service event listener implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_SOURCE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.A2dpInfoKey.A2DP_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SbrInfoKey.SBR_MUTE_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SbrInfoKey.SBR_POPUP_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_GROUP;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeInfoKey.VOLUME_LEVEL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_LEVEL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_STATUS;

import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Implementation for ServiceEventListener class.
 *          ServiceEventListener contains the implementations for listening the events from Service.
 */
public class ServiceEventListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of ServiceEventHandler
     */
    private ServiceEventHandler mServiceEventHandler;

    private MediaHmiData mMediaHmiData;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IMediaListener stub
     */
    private final IMediaListener mMediaServiceListener = new IMediaListener.Stub() {
        /**
         * @brief Service callback method to notify seek change from media service.
         * @param time : elapsed time.
         * @param duration : total duration.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifySeekChange(int time, int duration) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifySeekChange: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "time : " + time);
                TraceLog.log(Log.INFO, TAG, "duration : " + duration);
                MediaProgress mediaProgress = new MediaProgress(time, duration);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE, mediaProgress);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifySeekChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify source change.
         * @param sourceStateInfo : current source state info.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifySourceStateInfo(SourceStateInfo sourceStateInfo) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifySourceStateInfo: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "sourceStateInfo received : " + sourceStateInfo);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                        sourceStateInfo);

                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifySourceStateInfo service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify play status.
         * @param playStatus : play status.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyPlayStatus(int playStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyPlayStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "playStatus : " + playStatus);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS, playStatus);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyPlayStatus service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify controller change.
         * @param controllerList : controller List.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyControllerChanged(ControllerList controllerList) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyControllerChanged: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "controllerList : " + controllerList);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED, controllerList);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyControllerChanged service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify track change.
         * @param trackInfo : object of MediaMetaData.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyTrackChange(TrackInfo trackInfo) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyTrackChange: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "track info received : " + trackInfo);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, trackInfo);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyTrackChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify connection status.
         * @param deviceConnectInfo : device connect information.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyConnectionStatus(DeviceConnectionInfo
                        deviceConnectInfo) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyConnectionStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, deviceConnectInfo);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyConnectionStatus service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify error status of a source.
         * @param errorType : Error type.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyError(int errorType) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyError: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "errorType : " + errorType);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR, errorType);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyError service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify favorite change.
         * @param favorites : Favorite order.
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyFavoriteChange(int[] favorites) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyFavoriteChange: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE, favorites);
            TraceLog.log(Log.INFO, TAG, "Favorites :" + favorites);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify DB save error.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyDBError() throws RemoteException {
            //TODO: Need to handle this.
        }

        /**
         * @brief Service callback method to notify shuffle status.
         * @param shuffleStatus : shuffle status.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyShuffleStatus(int shuffleStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyShuffleStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "shuffleStatus : " + shuffleStatus);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS, shuffleStatus);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyShuffleStatus service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notifyThumbDownState
         * @param thumbDownState : thumbDownState status.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyThumbDownState(boolean thumbDownState) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyShuffleStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "thumbDownState : " + thumbDownState);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE, thumbDownState);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyThumbDownState service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notifyThumbUpState
         * @param thumbUpState : thumbUpState status.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyThumbUpState(boolean thumbUpState) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyThumbUpState: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "thumbUpState : " + thumbUpState);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE, thumbUpState);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyThumbUpState service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify repeat status.
         * @param repeatStatus : repeat status.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyRepeatStatus(int repeatStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyRepeatStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "repeatStatus  : " + repeatStatus);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS, repeatStatus);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyRepeatStatus service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify indexing status.
         * @param indexingStatus : indexingStatus.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyIndexingStatus(MediaIndexingStatus indexingStatus)
                throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyIndexingStatus: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "indexingStatus : " + indexingStatus);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, indexingStatus);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyIndexingStatus service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify browse category list items
         * @param browseList : List of BrowseItems
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyCategoryListItems(BrowseList browseList) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyCategoryListItems: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "browseList : " + browseList);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST_ITEMS, browseList);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify folder list items
         * @param browseList : List of BrowseItems
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyFolderListItems(BrowseList browseList) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify current track list items
         * @param browseList : List of BrowseItems
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyCurrentTrackListItems(BrowseList browseList) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyCurrentTrackListItems: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "browseList : " + browseList);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS, browseList);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify cover art change
         * @param coverArtPath : cover art path
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyAlbumArtChange(String coverArtPath) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyAlbumArtChange: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "coverArtPath : " + coverArtPath);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH, coverArtPath);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyAlbumArtChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify msp logo change
         * @param mspLogoPath : msp logo path
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyMspLogoChange(String mspLogoPath) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyMspLogoChange: Appln: " + getApplicationType());
            if (isServiceReady()) {
                TraceLog.log(Log.INFO, TAG, "mspLogoPath : " + mspLogoPath);
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH, mspLogoPath);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyMspLogoChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify service ready
         * @param isReady : service ready status
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyServiceReady(boolean isReady) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyServiceReady: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "isReady: " + isReady);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, isReady);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @breif Driver Distraction restriction state changed
         * @param judgementType : judgement Type
         * @param restrictionState : State of Driver Distraction restricted/ non restricted
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyERestrictionStateChanged: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "restrictionState: " + restrictionState);
            HashMap<String, Integer> hashMap = new HashMap<>();
            hashMap.put(MediaConstants.KEY_DD_TYPE, judgementType);
            hashMap.put(MediaConstants.KEY_DD_STATUS, restrictionState);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE, hashMap);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Personal account change notification
         * @param updateStatus : status
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyPersonalAccountChange: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "updateStatus: " + updateStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE, updateStatus);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify MTP browse list size
         * @param listSize :MTP browse list size
         * @throws RemoteException :remote exception
         */
        @Override
        public void notifyBrowseCategoryListSize(int listSize) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyBrowseCategoryListSize: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "browseCategoryListSize : " + listSize);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE, listSize);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Notify the mute state
         * @param muteState : updated mute State
         * @throws RemoteException : remote exception
         */
        @Override
        public void notifyMuteState(int muteState) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyMuteState: Appln: " + getApplicationType());
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE,
                    muteState);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Funtion to notify the camera state
         * @param cameraState : camera State
         */
        @Override
        public void notifyCameraStatus(int cameraState) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyCameraStatus: Appln: " + getApplicationType());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_REAR_CAMERA_STATE_STATUS, cameraState);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_CAMERA_STATE,
                    cameraState);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify the volume change state
         * @param volumeGroup : volume group
         * @param volumeLevel : volume level
         */
        @Override
        public void notifyVolumeChange(int volumeGroup, int volumeLevel) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyVolumeChange: Appln: " + getApplicationType());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_CHANGE_STATUS,
                    new Integer[]{volumeGroup, volumeLevel});
            HashMap<String, Integer> volumeInfo = new HashMap<>();
            volumeInfo.put(VOLUME_GROUP, volumeGroup);
            volumeInfo.put(VOLUME_LEVEL, volumeLevel);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_CHANGE_STATE, volumeInfo);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_CHANGE_STATE);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify the projection source activated status
         * @param status : projection source activated status
         */
        @Override
        public void notifyProjectionSourceActivated(boolean status) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyProjectionSourceActivated: Appln: " + getApplicationType());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PROJECTION_SOURCE_ACTIVE_STATUS, status);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS,
                    status);
            mServiceEventHandler.sendMessage(msg);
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
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyAvailSearchCandicates: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES,
                    characterCandidates);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify bt now playing changed
         */
        @Override
        public void notifyBtNowPlayingChange() throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyBtNowPlayingChange: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * @brief Function to notify top activity
         * @param topActivity : top Activity.
         */
        @Override
        public void notifyTopActivityChange(String topActivity) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyTopActivityChange: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE, topActivity);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * @brief Function to notify Current Playlist changed.
         */
        @Override
        public void notifyCurrentPlayListChanged() throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyCurrentPlayListChanged: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAYING_LIST_CHANGED);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * @brief Function to notify shortcut source switch type.
         * @param sourceType : source type.
         * @throws RemoteException : throws exception.
         */
        @Override
        public void notifyShortcutSwitchSourceType(int sourceType) throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyShortcutSwitchSourceType: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED, sourceType);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * @brief Function to notify emergency call status
         * @param emergencyCallStatus : Status of emergecy call
         */
        @Override
        public void notifyEmergencyCallStatus(int emergencyCallStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyEmergencyCallStatus: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "emergencyCallStatus :" + emergencyCallStatus);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_EVN_LSR_NFY_EMR_CALL_STATUS, emergencyCallStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify dab presence changed
         * @param dabPresence : Status of dab Presence
         * @throws RemoteException : throws exception.
         */
        @Override
        public void notifyDabPresenceChanged(boolean dabPresence) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyDabPresenceChanged: Appln: " + getApplicationType());
            TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged :");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_EVN_LSR_NFY_DAB_PRE_CHND);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_DAB_PRESENCE_CHANGED, dabPresence);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify Current Playlist changed.
         * @param connectionStatus : a2dp status.
         * @param source : Source Type.
         */
        @Override
        public void notifyA2dpChange(int connectionStatus, int source) throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyA2dpChange: Appln: " + getApplicationType());
            HashMap<String, Integer> a2dpInfo = new HashMap<>();
            a2dpInfo.put(A2DP_SOURCE, source);
            a2dpInfo.put(A2DP_STATUS, connectionStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_A2DP_STATUS_CHANGE, a2dpInfo);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_A2DP_STATUS_CHANGE);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * Notify load initial browse screen
         */
        @Override
        public void notifyLoadInitialBrowseScreen() throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyLoadInitialBrowseScreen: Appln: " + getApplicationType());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * Notify locale change to update status bar.
         */
        @Override
        public void notifyLanguageChange() throws RemoteException {
            if (isServiceReady()) {
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_LOCALE_CHANGE);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOCALE_CHANGE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyLanguageChange service not ready");
            }
        }

        /**
         * Notify configuration change.
         */
        @Override
        public void notifyConfigurationChange() throws RemoteException {
            if (isServiceReady()) {
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE);
                mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyConfigurationChange service not ready");
            }
        }

        /**
         * Notify to check if MediaHmi is Alive
         */
        @Override
        public void isMediaHmiAlive() throws RemoteException {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "isMediaHmiAlive: Appln: " + getApplicationType());
            if (getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
                getMediaHmiServiceInterface().setMediaHmiAlive();
            }
        }

        /**
         * @brief Method to notify the KeySense Volume Limit Status.
         * @param volumeLimitStatus : volume limit status.
         */
        @Override
        public void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLimitLevel) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyKeySenseVolumeLimitStatus Appln: " + getApplicationType());
            HashMap<String, Integer> volumeLimitInfo = new HashMap<>();
            volumeLimitInfo.put(VOLUME_LIMIT_STATUS, volumeLimitStatus);
            volumeLimitInfo.put(VOLUME_LIMIT_LEVEL, volumeLimitLevel);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT, volumeLimitInfo);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * @brief Service callback method to notify auth state change.
         * @param authState : auth status information.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyAuthStateChange(boolean authState) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyAuthStateChange Appln: " + getApplicationType());
            if (isServiceReady()) {
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED, authState);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyAuthStateChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service callback method to notify auth state change.
         * @param alexaPresence : AlexaPresenceChange information.
         * @exception RemoteException : remote exception
         */
        @Override
        public void notifyAlexaPresenceChange(int alexaPresence) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyAlexaPresenceChange Appln: " + getApplicationType());
            if (isServiceReady()) {
                Message msg = mServiceEventHandler.obtainMessage(
                        MediaConstants.ServiceEvent.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED, alexaPresence);
                mServiceEventHandler.sendMessage(msg);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                        "notifyAlexaPresenceChange service not ready");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify that the KeySense entertainment mute status have changed.
         * @param muteStatus : mute status.
         * @param popupStatus : sbr popup status.
         */
        @Override
        public void notifyKeySenseEntertainmentMuteStatus(int muteStatus, int popupStatus) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_EVNT_LSTNR_METHOD_CALL,
                    "notifyKeySenseEntertainmentMuteStatus: Appln: " + getApplicationType());
            HashMap<String, Integer> sbrInfo = new HashMap<>();
            sbrInfo.put(SBR_MUTE_STATUS, muteStatus);
            sbrInfo.put(SBR_POPUP_STATUS, popupStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE, sbrInfo);
            mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE);
            mServiceEventHandler.sendMessage(msg);
        }

        /**
         * Method to check if service is ready
         */
        private boolean isServiceReady() {
            return mMediaHmiData.isServiceReady();
        }

        /**
         * Method to get application type
         */
        private int getApplicationType() {
            return mMediaHmiData.getApplicationType();
        }
    };

    /**
     * @brief ServiceEventListener constructor.
     * @param serviceEventHandler : object of ServiceEventHandler.
     */
    public ServiceEventListener(ServiceEventHandler serviceEventHandler, MediaHmiData mediaHmiData) {
        mServiceEventHandler = serviceEventHandler;
        mMediaHmiData = mediaHmiData;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Function to get the listener object.
     * @return IMediaListener : media service listener.
     */
    IMediaListener getMediaServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceListener;
    }

    /**
     * @brief  Method return the media service interface.
     * @return MediaHmiServiceInterface : media hmi service interface.
     */
    private MediaHmiServiceInterface getMediaHmiServiceInterface() {
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface();
    }
}
