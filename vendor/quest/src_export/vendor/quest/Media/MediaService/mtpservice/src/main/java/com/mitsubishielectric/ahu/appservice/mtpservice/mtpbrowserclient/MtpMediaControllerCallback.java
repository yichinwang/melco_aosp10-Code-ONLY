/**
 * @file        MtpMediaControllerCallback.java
 * @brief       This class is responsible for media play control related callbacks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BUNDLE_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_INDEX;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.FILE_NOT_FOUND_NOTIFICATION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.HEX_VALUE_FOR_FF;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INDEX_VALUE_ONE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INDEX_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INTELLIGENT_SEARCH_REF_BUF_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_ABC_INDEX_TABLE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_ACTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_DEVICE_NAME;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_DEVICE_PORT_NUM;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_DEVICE_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_LIST_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_NOTIFICATION_DATA;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_NOTIFICATION_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_PLAYABLE_ITEMS_FOUND;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_RESUME_PLAYBACK_FAILED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_SCAN_FAILED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_SMART_SEARCH;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_CONNECTION_STATUS_ACTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_NOTIFICATION_TYPE_CONNECTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_NOTIFICATION_TYPE_DISCONNECTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_NOTIFICATION_TYPE_SCAN_COMPLETED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_NOTIFICATION_TYPE_SCAN_STARTED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_SCAN_STATUS_ACTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_DEVICE_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_INDEX_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_TRACK_IDENTIFIER_REGEX;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.NULL_CHARACTER;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.NUMBER_REGX_PATTERN;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ROOT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PLAYBACK_ERROR;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.REPEAT_MODE_NOTIFICATION_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SHUFFLE_MODE_NOTIFICATION_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.UNKNOWN_CATEGORY_NAME_FROM_STACK;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.UNKNOWN_CATEGORY_NAME_TO_HMI;

import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mtpservice.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 *@bref This class is responsible for handling play control related call backs.
 */
public class MtpMediaControllerCallback extends MediaControllerCompat.Callback {


    /**
     * Member variable for keeping the instance of Indexing Status.
     */
    private final MediaIndexingStatus mMediaIndexingStatus
            = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, 0);
    /**
     * Variable to keep MtpServiceNotification object
     */
    private IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the last play time.
     */
    private long mLastPlayTime;

    /**
     * Member variable for keeping the current play status.
     */
    private int mLastPlayBackStatus;

    /**
     * Member variable for accessing the details of songs in MediaMetaData class
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep MtpServiceClient object
     */
    private MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * Member variable to keep current tracks of current play list
     */
    private int mCurrentTrackNumber = 0;

    /**
     * Member variable to keep total tracks in current play list
     */
    private int mTotalTrackCount = 0;

    /**
     * Member variable for keeping the device port number.
     */
    private String mDevicePortNumber = null;

    /**
     * Member variable for keeping the device port number.
     */
    private String mDeviceData = null;

    /**
     * Member variable for keeping the device port number.
     */
    private String mDeviceName = null;

    /**
     * Member variable to keep total tracks in current play list
     */
    private int mCurrentTrackNumberInPlayList = INDEX_VALUE_ZERO;

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaCmsConnectionManager = MediaConnectionManager.getInstance();

    /**
     * @brief MtpMediaControllerCallback constructor
     */
    public MtpMediaControllerCallback() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize MtpServiceNotification.
     * @param serviceNotification : IMtpServiceNotification
     */
    public void initMtpServiceNotification(IMtpServiceNotification serviceNotification) {
        TraceLog.entryLog();
        mMtpServiceNotification = serviceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture playback state changes
     * @param playbackState : Playback state
     */
    @Override
    public void onPlaybackStateChanged(PlaybackStateCompat playbackState) {
        TraceLog.entryLog();
        if (playbackState != null) {
            TraceLog.log(TAG, "MediaControllerCompat onPlaybackStateChanged Callback");
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_CLBK);

            // Fix of CACDF-9531/CACAQ-6495
            int errorStatus = Constants.ErrorStatus.NO_ERROR;
            int errorCode = playbackState.getErrorCode();
            int playStatus = playbackState.getState();

            TraceLog.log(TAG, "Current Error Status:" + mMtpServiceClient.getErrorStatus()
                    + "ErrorCode: " + errorCode + "PlayStatus: " + playStatus);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_ERROR_STATUS,
                    new Integer[]{mMtpServiceClient.getErrorStatus(), errorCode, playStatus});

            if (mMtpServiceClient.getErrorStatus() != Constants.ErrorStatus.FILE_READING_ERROR) {
                if (errorCode == PLAYBACK_ERROR) {
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_CLBK_ERROR, errorCode);
                    errorStatus = Constants.ErrorStatus.FILE_READING_ERROR;
                    if (mMtpServiceNotification != null) {
                        mMtpServiceNotification.notifyError(errorStatus);
                        mMtpServiceClient.setMediaMetadata(null);
                        mMtpServiceClient.startFileReadingErrorTimer();
                    }
                }
                mMtpServiceClient.setMtpErrorStatus(errorStatus);
                updatePlaybackStateChanges(playbackState);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture metadata related changes
     * @param metadata : Metatdata
     */
    @Override
    public void onMetadataChanged(MediaMetadataCompat metadata) {
        TraceLog.entryLog();

        if (mMtpServiceClient.isMtpPlaybackStopped()) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_STOPPED);
            TraceLog.log(TAG, "mMtpPlaybackStopped status: " + mMtpServiceClient.isMtpPlaybackStopped()
                    + "getMtpErrorStatus: " + mMtpServiceClient.getErrorStatus());
            return;
        }

        TraceLog.log(TAG, "MediaControllerCompat onMetadataChanged Callback");
        if (metadata != null) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_NULL);
        }

        if ((metadata != null) && (mMtpServiceNotification != null)) {
            if (isMetaDataChanged(metadata)) {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_NOT_NULL,
                        metadata.toString());

                Bitmap albumArt = metadata.getBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART);
                String coverArt = mMtpServiceClient.getAlbumArtPath(albumArt);
                mMtpServiceClient.setMtpCoverArtPath(coverArt);
                TraceLog.log(Log.INFO, Constants.TAG, "CoverArt " + coverArt);

                createMetadata(metadata);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_TRACK_INFO,
                        mMtpServiceClient.getErrorStatus(), getCurrentTrackInfo().toString());

                TraceLog.log(TAG, "getMtpErrorStatus: " + mMtpServiceClient.getErrorStatus());
                if (mMtpServiceClient.getErrorStatus() != Constants.ErrorStatus.FILE_READING_ERROR) {
                    // CACAQ-6495 playback error handling implementation
                    int errorStatus = Constants.ErrorStatus.NO_ERROR;
                    if (mMtpServiceClient.getMediaControllerCompat() != null) {
                        int errorCode = mMtpServiceClient.getMediaControllerCompat().getPlaybackState().getErrorCode();
                        if (errorCode == PLAYBACK_ERROR) {
                            errorStatus = Constants.ErrorStatus.FILE_READING_ERROR;
                            mMtpServiceClient.startFileReadingErrorTimer();
                        } else {
                            errorStatus = Constants.ErrorStatus.NO_ERROR;
                        }
                        mMtpServiceClient.setMtpErrorStatus(errorStatus);
                    }
                    mMtpServiceNotification.notifyError(errorStatus);
                }
                if (mMtpServiceClient.isMtpIndexingCompletedNotified()) {
                    mMtpServiceNotification.notifyTrackChange(getCurrentTrackInfo());
                }
                int currentSource = mMtpServiceClient.getMtpSourceType();
                List<PortDeviceDetailsOfMtp> portDeviceDetails = mMtpServiceClient.getPortDeviceDetils();
                String currentPortId = mMtpServiceClient.getMtpPortId();
                for (int index = INDEX_VALUE_ZERO; index < portDeviceDetails.size(); index++) {
                    if (portDeviceDetails.get(index).getSourceType() == currentSource
                            && currentPortId != null && !TextUtils.isEmpty(currentPortId)
                            && portDeviceDetails.get(index).getPortNumber().equals(currentPortId)
                            && portDeviceDetails.get(index).isScanCompleted()
                            && !mMtpServiceClient.isMtpIndexingCompletedNotified()) {
                        notifyIndexingStatusCompleted(Integer.parseInt(currentPortId));
                    }
                }

            } else {
                TraceLog.log(Log.WARN, Constants.TAG,
                        "MTP Metadata are same");
                mLogUtility.warn(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_METADATA_SAME);
            }
            mMtpServiceClient.setMtpPlaybackSequenceStarted(true);

        } else {
            TraceLog.log(Log.WARN, Constants.TAG,
                    "Metadata or mSourceNotifications is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpMediaControllerCallback onMetadataChanged metadata");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture session related changes
     */
    @Override
    public void onSessionDestroyed() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "MediaControllerCompat onSessionDestroyed Callback");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_SESSION_DSTRYD_CLBK);
        MtpServiceClient.getInstance().unRegisterMediaService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture shuffle mode changes
     * @param shuffleMode : Shuffle mode
     */
    @Override
    public void onShuffleModeChanged(@PlaybackStateCompat.ShuffleMode int shuffleMode) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "MediaControllerCompat onShuffleModeChanged Callback : " + shuffleMode);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_SHUFFLE_MOD_CHNGD_CLBK, shuffleMode);
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyShuffleStatus(shuffleMode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture repeat mode changes
     * @param repeatMode : Repeat mode.
     */
    @Override
    public void onRepeatModeChanged(@PlaybackStateCompat.RepeatMode int repeatMode) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "MediaControllerCompat onRepeatModeChanged Callback : " + repeatMode);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_REPT_MOD_CHNGD_CLBK, repeatMode);
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyRepeatStatus(repeatMode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to capture device connection related items.
     * @param extras : Bundle
     */
    @Override
    public void onExtrasChanged(Bundle extras) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaControllerCompat onExtrasChanged Callback");
        String actionContent = extras.getString(KEY_ACTION);
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged actionContent" + actionContent);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ACTION_CNT, actionContent);
        int action = INVALID_VALUE;
        if (actionContent != null && !TextUtils.isEmpty(actionContent)
                && TextUtils.isDigitsOnly(actionContent)) {
            action = Integer.parseInt(actionContent);
        }
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged action" + action);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ACTION, action);
        String deviceTypeContent = extras.getString(KEY_DEVICE_TYPE);
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged deviceTypeContent" + deviceTypeContent);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_TYPE_CNT,
                deviceTypeContent);
        int deviceType = INVALID_VALUE;
        if (deviceTypeContent != null && !TextUtils.isEmpty(deviceTypeContent)
                && TextUtils.isDigitsOnly(deviceTypeContent)) {
            deviceType = Integer.parseInt(deviceTypeContent);
        }
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged deviceType" + deviceType);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_TYPE,
                deviceType);
        String notificationTypeContent = extras.getString(KEY_NOTIFICATION_TYPE);
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged notificationTypeContent"
                + notificationTypeContent);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NOTIFICATION_TYPE_CNT,
                notificationTypeContent);
        int notificationType = INVALID_VALUE;
        if (notificationTypeContent != null && !TextUtils.isEmpty(notificationTypeContent)
                && TextUtils.isDigitsOnly(notificationTypeContent)) {
            notificationType = Integer.parseInt(notificationTypeContent);
        }
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged notificationType" + notificationType);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NOTIFICATION_TYPE,
                notificationType);

        updateDeviceAttributes(extras);
        switch (notificationType) {
            case MTP_DEVICE_NOTIFICATION_TYPE_CONNECTION:
                if (deviceType == MTP_DEVICE_TYPE && action == MTP_DEVICE_CONNECTION_STATUS_ACTION) {
                    handleDeviceConnectionNotification();
                }
                break;
            case MTP_DEVICE_NOTIFICATION_TYPE_DISCONNECTION:
                if (deviceType == MTP_DEVICE_TYPE && action == MTP_DEVICE_CONNECTION_STATUS_ACTION) {
                    handleDeviceDisconnectionNotification();
                }
                break;
            case MTP_DEVICE_NOTIFICATION_TYPE_SCAN_STARTED:
                if (deviceType == MTP_DEVICE_TYPE && action == MTP_DEVICE_SCAN_STATUS_ACTION) {
                    handleDeviceScanStartedNotification();
                }
                break;
            case MTP_DEVICE_NOTIFICATION_TYPE_SCAN_COMPLETED:
                if (deviceType == MTP_DEVICE_TYPE && action == MTP_DEVICE_SCAN_STATUS_ACTION) {
                    handleDeviceScanProgressNotification();
                }
                break;
            case KEY_PLAYABLE_ITEMS_FOUND:
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_PLAYABLE_ITEM_FOUND);
                break;
            case KEY_RESUME_PLAYBACK_FAILED:
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_RESUME_PLAY_FAILED);
                handleResumePlaybackFailedNotification();
                break;
            case SHUFFLE_MODE_NOTIFICATION_TYPE:
                int shuffleStatus = extras.getInt(KEY_NOTIFICATION_DATA);
                handleShuffleModeChange(shuffleStatus);
                break;
            case REPEAT_MODE_NOTIFICATION_TYPE:
                int repeatStatus = extras.getInt(KEY_NOTIFICATION_DATA);
                handleRepeatModeChange(repeatStatus);
                break;
            case KEY_SCAN_FAILED:
                handleScanFailedNotification();
                break;
            default:
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEF_NOTIFICATION_TYPE);
                break;
        }

        if (extras.getInt(KEY_LIST_SIZE, BUNDLE_DEFAULT_VALUE) != BUNDLE_DEFAULT_VALUE) {
            int listSize = extras.getInt(KEY_LIST_SIZE, BUNDLE_DEFAULT_VALUE);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_FULL_LIST_SIZE, listSize);
            handleBrowseListSizeNotification(listSize);
        } else if (extras.getStringArrayList(KEY_ABC_INDEX_TABLE) != null) {
            List<String> abcIndexTable = extras.getStringArrayList(KEY_ABC_INDEX_TABLE);
            handleAbcIndexTableNotification(abcIndexTable);
        } else if (extras.getByteArray(KEY_SMART_SEARCH) != null) {
            byte[] suggestedCharsInByte = extras.getByteArray(KEY_SMART_SEARCH);
            handleAvailableCharChangedNotification(suggestedCharsInByte);
        } else {
            TraceLog.log(Log.INFO, TAG, "Connection or indexing related notification");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update device details from onExtras changed notification.
     * @param extras : Bundle for getting device details
     */
    private void updateDeviceAttributes(Bundle extras) {
        TraceLog.entryLog();
        mDeviceName = extras.getString(KEY_DEVICE_NAME);
        if (mDeviceName == null) {
            mDeviceName = Constants.DEFAULT_DEVICE_NAME;
        }
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged deviceName" + mDeviceName);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_NAME,
                mDeviceName);

        mDeviceData = extras.getString(KEY_NOTIFICATION_DATA);
        if (mDeviceData == null) {
            mDeviceData = Constants.DEFAULT_SERIAL_NUMBER;
        }
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged deviceData" + mDeviceData);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_DATA,
                mDeviceData);

        String devicePortNumber = extras.getString(KEY_DEVICE_PORT_NUM);
        TraceLog.log(Log.INFO, TAG, "onExtrasChanged devicePortNumber : " + devicePortNumber);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_PORT_NUM,
                devicePortNumber);

        if (devicePortNumber != null && !devicePortNumber.isEmpty()) {
            mDevicePortNumber = devicePortNumber;
        }

        int sourceType = mMtpServiceClient.getMtpSourceType();
        String portId = mMtpServiceClient.getMtpPortId();

        int connectedUsbSource = mMediaCmsConnectionManager.getSourceType(mDevicePortNumber);
        if ((sourceType == Constants.SourceType.USB1
                && connectedUsbSource == Constants.SourceType.USB1
                && portId.equals(mDevicePortNumber))
                || (sourceType == Constants.SourceType.USB2
                && connectedUsbSource == Constants.SourceType.USB2
                && portId.equals(mDevicePortNumber))) {
            String deviceId = extras.getString(KEY_NOTIFICATION_DATA);
            if (deviceId != null && !deviceId.isEmpty()) {
                mMtpServiceClient.setMtpDeviceIdForResumePlayback(mDeviceData, mDevicePortNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device connection notification from MTP-Stack
     */
    private void handleDeviceConnectionNotification() {
        TraceLog.entryLog();
        List<PortDeviceDetailsOfMtp> portDeviceDetails = mMtpServiceClient.getPortDeviceDetils();
        boolean isDeviceAlreadyAvailable  = false;
        int connectedUsbSource = mMediaCmsConnectionManager.getSourceType(mDevicePortNumber);
        // Checking for the connected device already available
        for (int index = 0; index < portDeviceDetails.size(); index++) {
            if ((portDeviceDetails.get(index).getPortNumber().equals(mDevicePortNumber))
                    && (portDeviceDetails.get(index).isDeviceConnected())) {
                isDeviceAlreadyAvailable = true;
                break;
            }
        }
        if (!isDeviceAlreadyAvailable) {
            updatePortDeviceDetailsOnConnection(true);
            TraceLog.log(Log.INFO, TAG, "port source" + connectedUsbSource);
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_PORT_SRC,
                    connectedUsbSource);
            DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                    connectedUsbSource, Constants.ConnectionStatus.CONNECTED,
                    Constants.DeviceType.MTP);
            deviceConnectionInfo.setDeviceName(mDeviceName);
            deviceConnectionInfo.setSerialNumber(mDeviceData);
            deviceConnectionInfo.setPortId(mDevicePortNumber);
            if (mMtpServiceNotification != null) {
                mMtpServiceNotification.notifyMtpDeviceConnection(deviceConnectionInfo);
            }
            mMtpServiceClient.subscribeForId(PARENT_ID_ROOT);
        } else {
            TraceLog.log(TAG, "Connected device already available : ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device connection notification from MTP-Stack
     */
    private void handleDeviceDisconnectionNotification() {
        TraceLog.entryLog();
        List<PortDeviceDetailsOfMtp> portDeviceDetails = mMtpServiceClient.getPortDeviceDetils();
        boolean isDeviceAlreadyAvailable = false;
        int connectedUsbSource = mMediaCmsConnectionManager.getSourceType(mDevicePortNumber);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_DISCONNECTION,
                new Integer[]{connectedUsbSource, portDeviceDetails.size()});

        // Checking for the connected device already available
        for (int index = 0; index < portDeviceDetails.size(); index++) {
            if ((portDeviceDetails.get(index).getPortNumber().equals(mDevicePortNumber))
                    && (portDeviceDetails.get(index).isDeviceConnected())) {
                mLogUtility.info(MtpServiceLogIds
                        .MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_DISCONNECTION_DEV_EXISTS);
                isDeviceAlreadyAvailable = true;
                break;
            }
        }

        if (isDeviceAlreadyAvailable) {
            DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                    connectedUsbSource, Constants.ConnectionStatus.DISCONNECTED,
                    Constants.DeviceType.MTP);
            deviceConnectionInfo.setDeviceName(mDeviceName);
            deviceConnectionInfo.setSerialNumber(mDeviceData);
            deviceConnectionInfo.setPortId(mDevicePortNumber);
            if (mMtpServiceNotification != null) {
                mMtpServiceNotification.notifyMtpDeviceConnection(deviceConnectionInfo);
            }
            updatePortDeviceDetailsOnConnection(false);
            mMtpServiceClient.setMediaMetadata(null);
            mMtpServiceClient.stopFileReadingErrorTimer();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to handle device port number is integer or not.
     */
    private int getDevicePortNumberValid() {
        TraceLog.entryLog();
        int portId = DEFAULT_INDEX;
        if (mDevicePortNumber != null && mDevicePortNumber.matches(NUMBER_REGX_PATTERN)) {
            portId = Integer.parseInt(mDevicePortNumber);
        }
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_CURRENT_DEV_ID,
                portId);
        TraceLog.exitLog();
        return portId;
    }

    /**
     * @brief Method to handle device scan progress notification from MTP-Stack
     */
    private void handleDeviceScanProgressNotification() {
        TraceLog.entryLog();
        // Bug fix for matrix ticket 44900
        if (mDeviceData.equals(FILE_NOT_FOUND_NOTIFICATION)) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NO_FILES);
            if (mMtpServiceNotification != null) {
                MediaIndexingStatus mediaIndexingStatus
                        = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, 0);
                mediaIndexingStatus.setPort(getDevicePortNumberValid());
                mMtpServiceNotification.notifyIndexingStatus(mediaIndexingStatus);
                mMtpServiceClient.setSubscribedSongsToStartPlayback(false);
            }
        } else {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SCAN_COMPLETED);
            if (!mMtpServiceClient.isMtpIndexingCompletedNotified()
                    && mMtpServiceClient.isMtpPlaybackSequenceStarted()) {
                notifyIndexingStatusCompleted(DEFAULT_INDEX);
            }
            mMtpServiceClient.updateRepeatShuffleStatus();
            handleDeviceScanCompletedNotification(mDevicePortNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle device scan started notification from MTP-Stack
     */
    private void handleDeviceScanStartedNotification() {
        TraceLog.entryLog();
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SCAN_STARTED);
        mMediaIndexingStatus.setCount(MTP_INDEX_DEFAULT_VALUE);
        mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
        mMediaIndexingStatus.setPort(getDevicePortNumberValid());
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyIndexingStatus(mMediaIndexingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle shuffle mode change
     * @param shuffleStatus : shuffle status
     */
    private void handleShuffleModeChange(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "MediaControllerCompat shuffleModeChanged Callback : "
                + shuffleStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SHUFFLE_MOD_CHNGD,
                shuffleStatus);
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyShuffleStatus(shuffleStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle repeat mode change
     * @param repeatStatus : repeat status
     */
    private void handleRepeatModeChange(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "MediaControllerCompat repeatModeChanged Callback : "
                + repeatStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_REPT_MOD_CHNGD,
                repeatStatus);
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyRepeatStatus(repeatStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle browse list size notification
     * @param listSize : browse list size
     */
    private void handleBrowseListSizeNotification(int listSize) {
        TraceLog.entryLog();
        if (mMtpServiceClient.isSubscribedSongsToStartPlayback()) {
            TraceLog.log(Log.INFO, TAG, "Song list size : " + listSize);
            mMtpServiceClient.setMtpSongListSize(listSize);
        } else {
            int categoryListSize = listSize;
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_LIST_SIZE, categoryListSize);
            // This notification is used in case of browse failure.
            TraceLog.log(Log.INFO, TAG, "browse list size : " + categoryListSize);
            mMtpServiceClient.setCategorySize(categoryListSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle browse list abc index table notification
     */
    private void handleAbcIndexTableNotification(List<String> abcIndexTable) {
        TraceLog.entryLog();
        if (abcIndexTable != null) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ABC_INDEX,
                    abcIndexTable.toString());
            TraceLog.log(TAG, "abcIndexTable received: " + abcIndexTable.toString());
            updateAbcIndexTable(abcIndexTable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle available characters changed notification
     */
    private void handleAvailableCharChangedNotification(byte[] suggestedCharsInByte) {
        TraceLog.entryLog();
        StringBuilder suggestedCharacters = new StringBuilder();
        for (byte aux : suggestedCharsInByte) {
            int b = aux & HEX_VALUE_FOR_FF;
            if (Integer.toHexString(b).length() == INDEX_VALUE_ONE) {
                suggestedCharacters.append(Integer.toHexString(b));
            }
        }
        TraceLog.log(TAG, "Smart search chars from stack: " + suggestedCharacters);
        StringBuilder searchCandidate = new StringBuilder();
        for (int index = INDEX_VALUE_ZERO; index < INTELLIGENT_SEARCH_REF_BUF_SIZE; index++) {
            if (suggestedCharacters.charAt(index) != NULL_CHARACTER) {
                searchCandidate.append(MtpServiceConstants.getSearchBuffer()[index]);
            }
        }
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SMART_SEARCH,
                suggestedCharacters.toString(), searchCandidate.toString());
        TraceLog.log(TAG, "Smart search array: " + searchCandidate);
        mMtpServiceClient.setSearchCandidates(searchCandidate.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle scan failed notification
     */
    private void handleScanFailedNotification() {
        TraceLog.entryLog();
        int indexingProgress = Constants.IndexingStatus.FAILED;
        mMediaIndexingStatus.setIndexingProgress(indexingProgress);
        mMediaIndexingStatus.setCount(MTP_INDEX_DEFAULT_VALUE);
        mMediaIndexingStatus.setPort(getDevicePortNumberValid());
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyIndexingStatus(mMediaIndexingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update play back state changes
     * @param playbackState : Playback state.
     */
    public void updatePlaybackStateChanges(PlaybackStateCompat playbackState) {
        TraceLog.entryLog();
        long elapsedTime;
        int currentPlayStatus;
        TraceLog.log(Log.INFO, Constants.TAG, "STATE : " + playbackState.toString());
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE,
                playbackState.toString());
        currentPlayStatus = playbackState.getState();
        TraceLog.log(Log.INFO, Constants.TAG, "CurrentPlayStatus : " + currentPlayStatus);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_CRNT_PL_STATUS,
                currentPlayStatus);
        if (mMtpServiceNotification != null) {
            switch (currentPlayStatus) {
                case PlaybackState.STATE_STOPPED:
                case PlaybackState.STATE_ERROR:
                    if (mLastPlayBackStatus != currentPlayStatus) {
                        mMtpServiceNotification.notifyPlayStatus(Constants.PlayStatus.PAUSE);
                        mLastPlayBackStatus = currentPlayStatus;
                    }
                    break;
                case PlaybackState.STATE_PAUSED:
                    if (mLastPlayBackStatus != currentPlayStatus) {
                        mMtpServiceNotification.notifyPlayStatus(Constants.PlayStatus.PAUSE);
                        mLastPlayBackStatus = currentPlayStatus;
                    }

                    elapsedTime = playbackState.getPosition();

                    TraceLog.log(Log.INFO, Constants.TAG, "currentTime : " + elapsedTime);
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_CRNT_TIME,
                            String.valueOf(elapsedTime));
                    if (mMediaMetaData != null) {
                        if (mLastPlayTime != elapsedTime) {
                            mMtpServiceNotification.notifySeekChange((int) elapsedTime,
                                    Integer.valueOf(mMediaMetaData
                                            .getAlbumSongDuration()));
                            mLastPlayTime = elapsedTime;
                        } else {
                            TraceLog.log(Log.WARN, Constants.TAG, "Skip notifying seek info.");
                        }
                    } else {
                        TraceLog.log(Log.WARN, Constants.TAG, "Media metadata is null ");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MtpMediaControllerCallback updatePlaybackStateChanges mMediaMetaData");
                    }
                    break;
                case PlaybackState.STATE_PLAYING:
                    if (mLastPlayBackStatus != currentPlayStatus) {
                        mMtpServiceNotification.notifyPlayStatus(Constants.PlayStatus.PLAY);
                        mLastPlayBackStatus = currentPlayStatus;
                    }

                    elapsedTime = playbackState.getPosition();
                    TraceLog.log(Log.INFO, Constants.TAG, "currentTime : " + elapsedTime);
                    mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_CRNT_TIME,
                            String.valueOf(elapsedTime));
                    if (mMediaMetaData != null) {
                        if (mLastPlayTime != elapsedTime) {
                            mMtpServiceNotification.notifySeekChange((int) elapsedTime,
                                    Integer.valueOf(mMediaMetaData
                                            .getAlbumSongDuration()));
                            mLastPlayTime = elapsedTime;
                        } else {
                            TraceLog.log(Log.WARN, Constants.TAG, "Skip notifying seek info.");
                        }
                    } else {
                        TraceLog.log(Log.WARN, Constants.TAG, "Media metadata is null ");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MtpMediaControllerCallback updatePlaybackStateChanges mMediaMetaData");
                    }
                    break;
                default:
                    TraceLog.log(Log.WARN, Constants.TAG, "Invalid play status");
                    mLogUtility.warn(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_INVLD);
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "mSourceNotifications is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpMediaControllerCallback updatePlaybackStateChanges mMtpServiceNotification");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        mCurrentTrackNumber = updateCurrentTrackNumber();
        TraceLog.log(Log.INFO, Constants.TAG, "currentTrackCount"
                + mCurrentTrackNumber + ":" + mTotalTrackCount);
        mMtpServiceClient.updateTotalTrackNumber(mCurrentTrackNumber, mTotalTrackCount);
        TrackInfo currentTrackInfo = new TrackInfo(mMediaMetaData, mCurrentTrackNumber, mTotalTrackCount);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_GET_CRNT_TRACK_INFO_CRNT_TRACK_INFO,
                currentTrackInfo.toString());
        TraceLog.exitLog();
        return currentTrackInfo;
    }

    /**
     * @brief Function to set last connection status
     * @param status : connection status
     */
    public void setLastConnectionStatus(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, Constants.TAG, "setLastConnectionStatus");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_SET_LAST_CONNECTION_STATUS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting metadata details and passing the values to MediaMetadata
     *        constructor.
     * @param metadata : metadata details of a song from MediaController.callback.
     * @return MediaMetaData : passing metadata to trigger notification to HMI.
     */
    public MediaMetaData createMetadata(MediaMetadataCompat metadata) {
        TraceLog.entryLog();
        mMediaMetaData = null;
        if (metadata != null) {
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_NOT_NULL,
                    metadata.toString());
            String itemId = metadata.getDescription().getMediaId();
            TraceLog.log(Log.INFO, Constants.TAG, "ItemId " + itemId);

            String title = (String) metadata.getText(MediaMetadata.METADATA_KEY_TITLE);
            TraceLog.log(Log.INFO, Constants.TAG, "Title " + title);

            String artist = (String) metadata.getText(MediaMetadata.METADATA_KEY_ARTIST);
            if (artist == null || (artist.contains(UNKNOWN_CATEGORY_NAME_FROM_STACK))) {
                artist = UNKNOWN_CATEGORY_NAME_TO_HMI;
            }
            TraceLog.log(Log.INFO, Constants.TAG, "Artist " + artist);

            String album = (String) metadata.getText(MediaMetadata.METADATA_KEY_ALBUM);
            if (album == null || (album.contains(UNKNOWN_CATEGORY_NAME_FROM_STACK))) {
                album = UNKNOWN_CATEGORY_NAME_TO_HMI;
            }
            TraceLog.log(Log.INFO, Constants.TAG, "Album " + album);

            long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            TraceLog.log(Log.INFO, Constants.TAG, "Duration " + duration);

            String iconUrl = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI);
            TraceLog.log(Log.INFO, Constants.TAG, "IconURL " + iconUrl);

            long year = metadata.getLong(MediaMetadata.METADATA_KEY_YEAR);
            TraceLog.log(Log.INFO, Constants.TAG, "Year " + year);
            // Fix for issue CACDF-18537
            String yearValue = null;
            if (year != INDEX_VALUE_ZERO) {
                yearValue = String.valueOf(year);
            }

            String composer = metadata.getString(MediaMetadata.METADATA_KEY_COMPOSER);
            if (composer == null || (composer.contains(UNKNOWN_CATEGORY_NAME_FROM_STACK))) {
                composer = UNKNOWN_CATEGORY_NAME_TO_HMI;
            }
            TraceLog.log(Log.INFO, Constants.TAG, "Composer " + composer);

            String genre = metadata.getString(MediaMetadata.METADATA_KEY_GENRE);
            if (genre == null || (genre.contains(UNKNOWN_CATEGORY_NAME_FROM_STACK))) {
                genre = UNKNOWN_CATEGORY_NAME_TO_HMI;
            }
            TraceLog.log(Log.INFO, Constants.TAG, "Genre " + genre);

            long trackNo = metadata.getLong(MediaMetadata.METADATA_KEY_TRACK_NUMBER);
            TraceLog.log(Log.INFO, Constants.TAG, "TrackNo " + trackNo);

            long totalTracks = metadata.getLong(MediaMetadata.METADATA_KEY_NUM_TRACKS);
            TraceLog.log(Log.INFO, Constants.TAG, "TotalTracks " + totalTracks);
            int songId = Integer.parseInt(itemId);
            mCurrentTrackNumberInPlayList = songId;
            mMtpServiceClient.setCurrentTrackId(songId);
            mMediaMetaData = new MediaMetaData(itemId, album,
                    songId, title, iconUrl, String.valueOf(duration),
                    artist, yearValue, composer, genre);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Metadata is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpMediaControllerCallback createMetadata metadata");
        }
        TraceLog.exitLog();
        return mMediaMetaData;
    }

    /**
     * @brief Function to handle metadata change .
     * @param currentMetaData : current metadata.
     * @returns boolean : if metadata is changed, return true otherwise false.
     */
    private boolean isMetaDataChanged(MediaMetadataCompat currentMetaData) {
        TraceLog.entryLog();
        boolean metaDataChanged = false;

        MediaMetadataCompat previousMetaData = mMtpServiceClient.getMediaMetadata();

        if (previousMetaData == null && currentMetaData != null) {
            metaDataChanged = true;
            previousMetaData = currentMetaData;
            mMtpServiceClient.setMediaMetadata(currentMetaData);
        }

        MediaMetaData currentMediaMetaData = createMetadata(currentMetaData);
        MediaMetaData previousMediaMetaData = createMetadata(previousMetaData);
        if ((currentMediaMetaData != null) && ((currentMediaMetaData.getAlbumSongName() != null
                && !currentMediaMetaData.getAlbumSongName().equals(
                previousMediaMetaData.getAlbumSongName()))
                || (currentMediaMetaData.getId() != null
                && !currentMediaMetaData.getId().equals(
                previousMediaMetaData.getId()))
                || (currentMediaMetaData.getAlbumName() != null
                && !currentMediaMetaData.getAlbumName().equals(
                previousMediaMetaData.getAlbumName()))
                || (currentMediaMetaData.getArtist() != null
                && !currentMediaMetaData.getArtist().equals(
                previousMediaMetaData.getArtist()))
                || (currentMediaMetaData.getAlbumSongDuration() != null
                && !currentMediaMetaData.getAlbumSongDuration().equals(
                previousMediaMetaData.getAlbumSongDuration()))
                || (currentMediaMetaData.getComposer() != null
                && !currentMediaMetaData.getComposer().equals(
                previousMediaMetaData.getComposer()))
                || (currentMediaMetaData.getGenre() != null
                && !currentMediaMetaData.getGenre().equals(
                previousMediaMetaData.getGenre()))
                || (currentMediaMetaData.getSongUrl() != null
                && !currentMediaMetaData.getSongUrl().equals(
                previousMediaMetaData.getSongUrl()))
                || (currentMediaMetaData.getYear() != null
                && !currentMediaMetaData.getYear().equals(
                previousMediaMetaData.getYear())))) {
            metaDataChanged = true;
            mMtpServiceClient.setMediaMetadata(currentMetaData);

        }

        TraceLog.exitLog();
        return metaDataChanged;
    }

    /**
     * @brief Method to update mtp-port connection status
     * @param status : Connection/Disconnection status
     */
    public void updatePortDeviceDetailsOnConnection(boolean status) {
        TraceLog.entryLog();
        mMtpServiceClient.setPortDeviceIdTable(mDevicePortNumber, mDeviceData, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update mtp scan status
     * @param devicePortNumber : device Port Number
     */
    public void updateResumePlaybackFailedStatus(String devicePortNumber) {
        TraceLog.entryLog();
        mMtpServiceClient.startPlaybackOnResumePlaybackFails(devicePortNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update mtp scan status
     * @param devicePortNumber : port number
     * @param status : scan status
     */

    public void updateScanCompletedStatus(String devicePortNumber, boolean status) {
        TraceLog.entryLog();
        mMtpServiceClient.updateScanCompletedStatus(devicePortNumber, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to parse AbcIndexTable
     * @param abcIndexTable : abc index table
     */
    public void updateAbcIndexTable(List<String> abcIndexTable) {
        TraceLog.entryLog();
        List<AbcSectionIndex> abcSelectionIndex = new ArrayList<>();
        String character = null;
        String charIndex = null;
        int index = DEFAULT_INDEX;
        for (String abcIndex : abcIndexTable) {
            TraceLog.log(Log.INFO, Constants.TAG, "abcIndex: " + abcIndex);
            if (abcIndex.contains(":")) {
                String[] breakIndex = abcIndex.split(":");
                character = breakIndex[0];
                TraceLog.log(Log.INFO, Constants.TAG, "Character: " + character);
                charIndex = breakIndex[1];
                TraceLog.log(Log.INFO, Constants.TAG, "CharIndex: " + charIndex);
            }
            if (charIndex != null) {
                index = Integer.parseInt(charIndex);
            }

            if (index != DEFAULT_INDEX) {
                index++;
                AbcSectionIndex selectionIndex = new AbcSectionIndex(character, index);
                abcSelectionIndex.add(selectionIndex);
            }
        }

        mMtpServiceClient.setAbcSelectionIndex(abcSelectionIndex);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send indexing status completed notification
     * @param portId : current port id
     */
    private void notifyIndexingStatusCompleted(int portId) {
        int indexingProgress = Constants.IndexingStatus.COMPLETED;
        mMediaIndexingStatus.setIndexingProgress(indexingProgress);
        mMediaIndexingStatus.setCount(MTP_INDEX_DEFAULT_VALUE);
        if (portId == DEFAULT_INDEX) {
            portId = getDevicePortNumberValid();
        }
        mMediaIndexingStatus.setPort(portId);
        if (mMtpServiceNotification != null) {
            mMtpServiceNotification.notifyIndexingStatus(mMediaIndexingStatus);
            mMtpServiceClient.setMtpIndexingCompletedNotified(true);
            mMtpServiceClient.updateRepeatShuffleStatus();
        }
    }

    /**
     * @brief Method to notify that current playing item have changed
     * @param queue : Queue list items
     */
    @Override
    public void onQueueChanged(List<MediaSessionCompat.QueueItem> queue) {
        TraceLog.entryLog();
        List<MediaBrowserCompat.MediaItem> currentPlayList = new ArrayList<>();
        if (queue == null) {
            TraceLog.log(Log.INFO, Constants.TAG, "Queue empty");
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Queue is not empty : " + queue.size());
            for (int i = 0; i < queue.size(); i++) {
                MediaBrowserCompat.MediaItem mediaItem
                        = new MediaBrowserCompat.MediaItem(
                        queue.get(i).getDescription(), INDEX_VALUE_ZERO);
                currentPlayList.add(mediaItem);
            }
            long currentSongId = mMtpServiceClient.getMediaControllerCompat().getPlaybackState().getActiveQueueItemId();
            TraceLog.log(Log.INFO, Constants.TAG, "Current song Id "
                    + currentSongId);
            mMtpServiceClient.setCurrentPlayList(currentPlayList);
            mTotalTrackCount = queue.size();
            TrackInfo trackInfo = getCurrentTrackInfo();
            //Notify HMI if current playing context changed
            if (mMtpServiceNotification != null) {
                if (mMtpServiceClient.isMtpIndexingCompletedNotified()) {
                    mMtpServiceNotification.notifyTrackChange(trackInfo);
                }
                mMtpServiceNotification.notifyCurrentPlayListChanged();
                TraceLog.log(Log.INFO, Constants.TAG, "notified current playing queue change");
            }
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_ON_QUEUE_CHANGED,
                    new Integer[] {mCurrentTrackNumber, mTotalTrackCount});
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume playback failed notification
     */
    public void handleResumePlaybackFailedNotification() {
        TraceLog.entryLog();
        int currentSource = mMtpServiceClient.getMtpSourceType();
        String currentPortId = mMtpServiceClient.getMtpPortId();
        List<PortDeviceDetailsOfMtp> portDeviceDetails = mMtpServiceClient.getPortDeviceDetils();

        for (int index = 0; index < portDeviceDetails.size(); index++) {
            if (portDeviceDetails.get(index).getSourceType() == currentSource
                    && portDeviceDetails.get(index).getPortNumber().equals(currentPortId)) {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_RESUME_PLAYBACK_FAILED, currentPortId);

                mMtpServiceClient.setResumePlaybackStatus(currentPortId);
                updateResumePlaybackFailedStatus(currentPortId);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle scan completed notification
     * @param devicePortNumber  : device port number
     */
    public void handleDeviceScanCompletedNotification(String devicePortNumber) {
        TraceLog.entryLog();
        int connectedSource = mMediaCmsConnectionManager.getSourceType(devicePortNumber);
        updateScanCompletedStatus(devicePortNumber, true);
        int currentSource = mMtpServiceClient.getMtpSourceType();
        TraceLog.log(Log.INFO, Constants.TAG, "DeviceScanCompletedNotification " + connectedSource
                + ":" + currentSource);

        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MEDIA_CNTRLR_DEVICE_SCAN_COMPLETED,
                mMtpServiceClient.isResumePlaybackCommandSent());
        if (connectedSource == currentSource && !mMtpServiceClient.isResumePlaybackCommandSent()) {
            mMtpServiceClient.setMtpPlaybackStopped(false);
            mMtpServiceClient.setSubscribedRootToSendPlayDeviceCustomAction(true);
            mMtpServiceClient.subscribeForId(PARENT_ID_ROOT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current and total track numbers
     * @return : track number
     */
    public int updateCurrentTrackNumber() {
        TraceLog.entryLog();
        int trackNumber = INDEX_VALUE_ZERO;
        List<MediaBrowserCompat.MediaItem> currentPlayList = mMtpServiceClient.getCurrentPlayList();

        if (currentPlayList != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "currentPlayList size: " + currentPlayList.size());
            String songId;
            for (MediaBrowserCompat.MediaItem mediaItem : currentPlayList) {
                trackNumber++;
                songId = mediaItem.getMediaId();
                TraceLog.log(Log.INFO, Constants.TAG, "currentTrackNumber songId: " + songId);
                if (songId != null) {
                    songId = songId.replaceAll(MTP_TRACK_IDENTIFIER_REGEX, "");
                    TraceLog.log(Log.INFO, Constants.TAG, "currentTrackNumber songId: " + songId);
                    if (songId != null && !songId.isEmpty()) {
                        int trackIdReceived = Integer.parseInt(songId);
                        if (mCurrentTrackNumberInPlayList == trackIdReceived) {
                            break;
                        }
                    }
                }
            }

            TraceLog.log(Log.INFO, Constants.TAG, "updateCurrentTrackNumber: " + trackNumber);
        }
        TraceLog.exitLog();
        return trackNumber;
    }

    /**
     * Method to reset current and total track count source switch
     */
    public void resetTrackCount() {
        TraceLog.entryLog();
        mCurrentTrackNumber = 0;
        mTotalTrackCount = 0;
        TraceLog.exitLog();
    }
}