/**
 * @file        BtServiceListener.java
 * @brief       Listener for Avrcp or A2DP device media related broadcast handling.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothAvrcpPlayerSettings;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Listener for Avrcp or A2DP device media related broadcast handling.
 */
public class BtServiceListener extends MediaControllerCompat.Callback  {

    /**
     * Member variable for keeping the instance of BtServiceListener.
     */
    private static final BtServiceListener BT_SERVICE_LISTENER = new BtServiceListener();

    /**
     * Constant for keeping default zero.
     */
    private static final int DEFAULT_VALUE_ZERO = 0;

    /**
     * Constant for keeping default long value
     */
    private static final String LONG_DEFAULT_VALUE = "0";

    /**
     * @brief Class which holds the different error code values.
     */
    private static final class BtaErrorConstants {
        private static final int ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND = 0x7c;
        private static final int ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS = 0x00;
        private static final int ERROR_OPERATION_CODE_BROWSE_PLAYER = 0xFF;
        private static final int ERROR_EXTRA_ID_SET_PLAYER_SETTINGS = 0x14;
        private static final int ERROR_EXTRA_ID_PLAY_ITEM = 0x74;
        private static final int ERROR_EXTRA_ID_SEARCH = 0x80;
        private static final int ERROR_EXTRA_ID_CHANGE_PATH = 0x72;
        private static final int ERROR_EXTRA_ID_FOLDER_ITEM = 0x71;
        private static final int ERROR_STATUS_FILE_NOT_FOUND = 0x09;
        private static final int ERROR_STATUS_FILE_NOT_SUPPORTED = 0x0d;
    }

    /**
     * Member variable for keeping the instance of IBtServiceNotification.
     */
    private IBtServiceNotification mBtServiceNotification;

    /**
     * Member variable for keeping the instance of BtServiceManager
     */
    private BtServiceManager mBtServiceManager = BtServiceManager.getBtServiceManager();

    /**
     * Member variable for keeping the instance of track info.
     */
    private TrackInfo mTrackInfo = null;

    /**
     * Member variable for keeping the instance of play status.
     */
    private boolean mPlayStatus;

    /**
     * Member variable for keeping the instance of playback stop status.
     */
    private boolean mPlaybackStopStatus;

    /**
     * Member variable for keeping the instance of total song duration.
     */
    private String mDuration;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep the current playing track count
     */
    private int mCurrentTrackNumber = 0;

    /**
     * Member variable to keep the total track count
     */
    private int mTotalTackCount = 0;

    /**
     * Member variable to keep the error status.
     */
    private int mErrorState = Constants.ErrorStatus.NO_ERROR;

    /**
     * Member variable for keeping the instance of MediaMetaData.
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable for keeping the instance of context
     */
    private Context mContext;

    /**
     * Member variable for checking if Bt Broadcast is registered.
     */
    private boolean mBtReceiverRegistered = false;

    /**
     * Member variable to handle all broadcast events already registered.
     */
    private BroadcastReceiver mBtReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            TraceLog.log(Log.INFO, TAG, "BroadcastReceiver: action " + action);
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTION, action);
            int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, Constants.INVALID_VALUE);
            TraceLog.log(Log.INFO, TAG, "BroadcastReceiver: state " + state);
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_STATE, state);
            switch (action) {
                case Constants.AvrcpBroadcast.ACTION_BROWSE_CONNECTION_STATE_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_BROWSE_CONNECTION_STATE_CHANGED");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_BRW_CONNECTN_STATE_CHNGD);
                    break;
                case Constants.AvrcpBroadcast.ACTION_PLAYER_SETTING:
                    onPlayerSetting(intent);
                    break;
                case Constants.AvrcpBroadcast.ACTION_NOW_PLAYING_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_NOW_PLAYING_CHANGED ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_NOW_PLYNG_CHNGD);
                    mBtServiceNotification.notifyBtNowPlayingChange();
                    mBtServiceManager.reSetTrackSpeed();
                    break;
                case Constants.AvrcpBroadcast.ACTION_ADDRESS_PLAYER_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_ADDRESS_PLAYER_CHANGED ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_ADDR_PLYR_CHNGD);
                    mBtServiceManager.exitBrowse();
                    MediaIndexingStatus mediaIndexingStatusAppChange = mBtServiceManager.getIndexingStatus();
                    if (mediaIndexingStatusAppChange != null) {
                        mediaIndexingStatusAppChange.setIndexingEventTrigger(Constants.IndexingEventTrigger
                                .BT_APPLICATION_CHANGE);
                        mBtServiceNotification.notifyIndexingStatus(mediaIndexingStatusAppChange);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Indexing status is null ");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "BtServiceListener mediaIndexingStatusAppChange is null");
                    }
                    mBtServiceNotification.notifyRepeatStatus(mBtServiceManager.getRepeatStatus());
                    mBtServiceNotification.notifyShuffleStatus(mBtServiceManager.getShuffleStatus());
                    mBtServiceNotification.notifyIndexingStatus(mBtServiceManager.getIndexingStatus());
                    break;
                case Constants.AvrcpBroadcast.ACTION_AVAIL_PLAYER_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_AVAIL_PLAYER_CHANGED ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_AVAIL_PLYR_CHNGD);
                    break;
                case Constants.AvrcpBroadcast.ACTION_CUR_TRACK_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_CUR_TRACK_CHANGED ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_CRNT_TRK_CHNGD);
                    break;
                case Constants.AvrcpBroadcast.ACTIVE_DEVICE_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTIVE_DEVICE_CHANGED");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACT_DVC_CHNGD);
                    BluetoothDevice bluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (bluetoothDevice != null) {
                        String activeDeviceId = bluetoothDevice.getAddress();
                        String currentDeviceId = mBtServiceManager.getActiveDeviceId();
                        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACT_DVC_CHNGD_ID,
                                "ActiveDevId: " + activeDeviceId + " CurrentDevId: " + currentDeviceId);
                        mBtServiceManager.setActiveDeviceId(activeDeviceId);
                        mBtServiceNotification.notifyActiveDeviceChange(activeDeviceId);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "ACTIVE_DEVICE_CHANGED bluetoothDevice is null");
                    }
                    break;
                case Constants.AvrcpBroadcast.ACTION_UID_COUNTER_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_UID_COUNTER_CHANGED ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_UID_COUNTER_CHNGD);
                    break;
                case Constants.A2dpActionCommands.ACTION_CUSTOM_ACTION_RESULT:
                    mBtServiceManager.handleActionCustomActionResult(intent);
                    break;
                case BluetoothAdapter.ACTION_STATE_CHANGED:
                    TraceLog.log(Log.INFO, TAG, "ACTION_STATE_CHANGED ");
                    int bluetoothState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE,
                            Constants.DEFAULT_INT_VALUE_ZERO);
                    mBtServiceManager.bluetoothStateChanged(bluetoothState);
                    break;
                case Constants.AvrcpBroadcast.ACTION_ERROR_STATUS_CODE:
                    TraceLog.log(Log.INFO, TAG, "ACTION_ERROR_STATUS_CODE ");
                    int operationCode = intent.getIntExtra(Constants.AvrcpBroadcast.EXTRA_OPERATION_CODE,
                            DEFAULT_VALUE_ZERO);
                    int extraId = intent.getIntExtra(Constants.AvrcpBroadcast.EXTRA_ID, DEFAULT_VALUE_ZERO);
                    int errorStatus = intent.getIntExtra(Constants.AvrcpBroadcast.EXTRA_STATUS, DEFAULT_VALUE_ZERO);
                    errorUpdates(operationCode, extraId, errorStatus);
                    break;
                case BluetoothAvrcpController.ACTION_UIDS_EVENT:
                    TraceLog.log(Log.INFO, TAG, "ACTION_UIDS_EVENT ");
                    mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_RECEIVER_ACTN_UID_EVENT);
                    mBtServiceManager.exitBrowse();
                    MediaIndexingStatus mediaIndexingStatusUid = mBtServiceManager.getIndexingStatus();
                    if (mediaIndexingStatusUid != null) {
                        mediaIndexingStatusUid.setIndexingEventTrigger(Constants.IndexingEventTrigger.BT_UID_CHANGE);
                        mBtServiceNotification.notifyIndexingStatus(mediaIndexingStatusUid);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Indexing status is null ");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "BtServiceListener mediaIndexingStatusUid is null");
                    }
                    break;
                default:
                    break;

            }
        }
    };

    /**
     * @brief Default Constructor
     */
    private BtServiceListener() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mMediaMetaData = new MediaMetaData();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static BtServiceListener getBtServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return BT_SERVICE_LISTENER;
    }

    /**
     * @brief This method is used to handle changes in playback state.
     * @param state : The new playback state of the session.
     */
    @Override
    public void onPlaybackStateChanged(@Nullable PlaybackStateCompat state) {
        TraceLog.entryLog();
        if (state != null) {
            int playState = state.getState();
            TraceLog.log(Log.INFO, TAG, "onTrackEvent state = " + playState);
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_PL_BK_CHNGD_ON_TRK_EVNT_STATE, playState);
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_PL_BK_CHNGD_PLAY_STATUS, mPlayStatus);
            switch (playState) {
                case PlaybackStateCompat.STATE_PLAYING:
                    mPlaybackStopStatus = false;
                    if (!mPlayStatus) {
                        mPlayStatus = true;
                        mBtServiceNotification.notifyPlayStatus(Constants.PlayStatus.PLAY);
                    }
                    updatePlaybackDuration(state);
                    break;
                case PlaybackStateCompat.STATE_FAST_FORWARDING:
                    updatePlaybackDuration(state);
                    break;
                case PlaybackStateCompat.STATE_REWINDING:
                    updatePlaybackDuration(state);
                    break;
                case PlaybackStateCompat.STATE_STOPPED:
                    mPlaybackStopStatus = true;
                    if (mPlayStatus) {
                        mPlayStatus = false;
                        mBtServiceNotification.notifyPlayStatus(Constants.PlayStatus.PAUSE);
                    }
                    break;
                case PlaybackStateCompat.STATE_PAUSED:
                case PlaybackStateCompat.STATE_NONE:
                    mPlaybackStopStatus = false;
                    if (mPlayStatus) {
                        mPlayStatus = false;
                        mBtServiceNotification.notifyPlayStatus(Constants.PlayStatus.PAUSE);
                    }
                    break;
                case PlaybackStateCompat.STATE_BUFFERING:
                default:
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "state is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceListener onPlaybackStateChanged PlaybackState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update play back duration of media
     * @param state : playback state
     */
    private void updatePlaybackDuration(PlaybackStateCompat state) {
        TraceLog.entryLog();
        long currentTime = state.getPosition();
        if (currentTime < Constants.DEFAULT_INT_VALUE_ZERO) {
            TraceLog.log(Log.WARN, TAG, "updatePlaybackDuration: invalid value" + currentTime);
            mLogUtility.warn(BtServiceLogIds.BT_SRV_LISTNR_PL_BK_CHNGD_CURNT_TIME_INVALID,
                    "invalid value :" + currentTime);
            currentTime = Constants.DEFAULT_INT_VALUE_ZERO;
        }
        TraceLog.log(Log.INFO, TAG, "currentTime : " + currentTime);
        TraceLog.log(Log.INFO, TAG, "onTrackEvent: mDuration " + mDuration);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_PL_BK_CHNGD_CURNT_TIME,
                String.valueOf(currentTime));
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_PL_BK_CHNGD_DURATION, mDuration);
        int totalDuration = DEFAULT_VALUE_ZERO;
        if (!TextUtils.isEmpty(mDuration) && TextUtils.isDigitsOnly(mDuration)) {
            totalDuration = Integer.parseInt(mDuration);
        }
        mBtServiceNotification.notifySeekChange((int) currentTime,
                    totalDuration);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to notify metadata changes.
     * @param metadata : metadata details of a song from MediaController.callback
     */
    @Override
    public void onMetadataChanged(@Nullable MediaMetadataCompat metadata) {
        TraceLog.entryLog();
        if (metadata != null && mBtServiceManager.getCurrentConnectState() == Constants.ConnectionStatus.CONNECTED) {
            createMetadata(metadata);
        } else {
            TraceLog.log(Log.WARN, TAG, "MediaMetadata is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceListener onMetadataChanged MediaMetadata");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify repeat mode status.
     * @param repeatMode : repeatMode.
     */
    @Override
    public void onRepeatModeChanged(@PlaybackStateCompat.RepeatMode int repeatMode) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_REPEAT_STATUS, repeatMode);
        mBtServiceNotification.notifyRepeatStatus(repeatMode);
        TraceLog.exitLog();
    }

    /**
      @brief Method to notify shuffle mode status.
     * @param shuffleMode : shuffleMode.
     */
    @Override
    public void onShuffleModeChanged(@PlaybackStateCompat.ShuffleMode int shuffleMode) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_SHUFFLE_STATUS, shuffleMode);
        if (shuffleMode == PlaybackStateCompat.SHUFFLE_MODE_GROUP) {
            shuffleMode = PlaybackStateCompat.SHUFFLE_MODE_ALL;
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_SHUFFLE_STATUS, shuffleMode);
        mBtServiceNotification.notifyShuffleStatus(shuffleMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle changes to items in the queue.
     * @param queue : A list of items in the current play queue.
     */
    @Override
    public void onQueueChanged(@Nullable List<MediaSessionCompat.QueueItem> queue) {
        TraceLog.entryLog();
        //onQueueChanged not implemented for DAB.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle changes to the title of the play queue items.
     * @param title : The title that should be displayed along with the play queue.
     */
    @Override
    public void onQueueTitleChanged(@Nullable CharSequence title) {
        TraceLog.entryLog();
        //onQueueTitleChanged not implemented for DAB.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle changes to the MediaSession extras.
     * @param extras : The extras that can include other information associated with
     *               the MediaSession.
     */
    @Override
    public void onExtrasChanged(@Nullable Bundle extras) {
        TraceLog.entryLog();
        //onExtrasChanged not implemented for DAB.
        TraceLog.exitLog();
    }

    /**
     * @brief Invoking the overridden method while changing audio information.
     * @param info : receives media controller playback info.
     */
    @Override
    public void onAudioInfoChanged(MediaControllerCompat.PlaybackInfo info) {
        TraceLog.entryLog();
        //onAudioInfoChanged not implemented for DAB.
        TraceLog.exitLog();
    }

    /**
     * @brief Method for initialization.
     * @param btServiceNotification : IBtServiceNotification object.
     */
    public void init(IBtServiceNotification btServiceNotification) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "init ");
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_INIT);
        mBtServiceNotification = btServiceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to register broadcast.
     * @param context : application context
     */
    public void registerForBroadcastEvents(Context context) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_REGISTER_BROADCAST_LISTENERS);
        mContext = context;
        IntentFilter filter = new IntentFilter();
        filter.addAction(Constants.AvrcpBroadcast.ACTION_BROWSE_CONNECTION_STATE_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_PLAYER_SETTING);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_NOW_PLAYING_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_AVAIL_PLAYER_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_ADDRESS_PLAYER_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_UID_COUNTER_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_CUR_TRACK_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTIVE_DEVICE_CHANGED);
        filter.addAction(Constants.AvrcpBroadcast.ACTION_ERROR_STATUS_CODE);
        filter.addAction(Constants.A2dpActionCommands.ACTION_CUSTOM_ACTION_RESULT);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        filter.addAction(BluetoothAvrcpController.ACTION_UIDS_EVENT);
        mContext.registerReceiver(mBtReceiver, filter);
        mBtReceiverRegistered = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method  used to un register broadcast events
     */
    public void unRegisterBroadCastEvents() {
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_UN_REGISTER_BROADCAST_LISTENERS);
        if (mContext != null && mBtReceiverRegistered) {
            mContext.unregisterReceiver(mBtReceiver);
            mBtReceiverRegistered = false;
        }
    }

    /**
     * @brief Method is used to create metadata on track change event.
     * @param metadata : Contains metadata about an item, such as the title, artist, etc.
     */
    private void createMetadata(MediaMetadataCompat metadata) {
        TraceLog.entryLog();
        boolean sameTrackStatus;
        String albumSongName = metadata.getString(metadata.METADATA_KEY_TITLE);
        String albumName = metadata.getString(metadata.METADATA_KEY_ALBUM);
        String artistName = metadata.getString(metadata.METADATA_KEY_ARTIST);
        String genre = metadata.getString(metadata.METADATA_KEY_GENRE);
        String composer = metadata.getString(metadata.METADATA_KEY_COMPOSER);
        mDuration = getLongvalue(metadata, metadata.METADATA_KEY_DURATION);
        String year = getLongvalue(metadata, metadata.METADATA_KEY_YEAR);
        String totalTrack = String.valueOf(metadata.getLong(metadata.METADATA_KEY_NUM_TRACKS));
        String currentTrackNo = String.valueOf(metadata.getLong(metadata.METADATA_KEY_TRACK_NUMBER));
        int currentTrackNumber = 0;
        if (!TextUtils.isEmpty(currentTrackNo) && TextUtils.isDigitsOnly(currentTrackNo)) {
            currentTrackNumber = Integer.parseInt(currentTrackNo);
        }
        if (((mMediaMetaData.getAlbumName() != null)
                && (mMediaMetaData.getAlbumName().equalsIgnoreCase(albumName)))
                && ((mMediaMetaData.getAlbumSongName() != null)
                && (mMediaMetaData.getAlbumSongName().equalsIgnoreCase(albumSongName)))
                && ((mMediaMetaData.getArtist() != null)
                && (mMediaMetaData.getArtist().equalsIgnoreCase(artistName)))
                && (mCurrentTrackNumber == currentTrackNumber)) {
            TraceLog.log(Log.INFO, TAG, "create metadata same track details");
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_CREAT_METADATA_SAME_TRK_DETAILS);
            sameTrackStatus = true;
        } else {
            TraceLog.log(Log.WARN, TAG, "create metadata new track details");
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_CREAT_METADATA_NEW_TRK_DETAILS);
            sameTrackStatus = false;
            mMediaMetaData.setAlbumName(albumName);
            mMediaMetaData.setAlbumSongName(albumSongName);
            mMediaMetaData.setAlbumSongDuration(mDuration);
            mMediaMetaData.setArtist(artistName);
            mMediaMetaData.setYear(year);
            mMediaMetaData.setComposer(composer);
            mMediaMetaData.setGenre(genre);
        }
        if (!TextUtils.isEmpty(totalTrack) && TextUtils.isDigitsOnly(totalTrack)) {
            mTotalTackCount = Integer.parseInt(totalTrack);
        }
        mCurrentTrackNumber = currentTrackNumber;
        if (mTotalTackCount <= 0 || mCurrentTrackNumber <= 0) {
            mTotalTackCount = 0;
            mCurrentTrackNumber = 0;
        }
        TraceLog.log(Log.INFO, TAG, "onTrackEvent state = " + mMediaMetaData.toString());
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_CREAT_METADATA_TRK_EVNT_STATE, mMediaMetaData.toString());
        if (!sameTrackStatus) {
            mTrackInfo = new TrackInfo(mMediaMetaData, mCurrentTrackNumber, mTotalTackCount);
            mErrorState = Constants.ErrorStatus.NO_ERROR;
            mBtServiceNotification.notifyError(mErrorState);
            mBtServiceNotification.notifyTrackChange(mTrackInfo);
        } else {
            TraceLog.log(Log.WARN, TAG, "Same Track onTrackEvent state = " + mMediaMetaData.toString());
        }
        TraceLog.log(Log.INFO, TAG, "totalTrack = " + totalTrack);
        TraceLog.log(Log.INFO, TAG, "currentTrackNo = " + currentTrackNo);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_CREAT_METADATA_TOTAL_TRK, totalTrack);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_CREAT_METADATA_CURRENT_TRK, currentTrackNo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set proper values if string contains invalid values
     * @param metadata : Contains metadata about an item, such as the title, artist, etc.
     * @param tag      : String data to modify.
     * @return String : Converted Values
     */
    private String getLongvalue(MediaMetadataCompat metadata, String tag) {
        TraceLog.entryLog();
        String value = String.valueOf(metadata.getLong(tag));
        if (value.equals(LONG_DEFAULT_VALUE)) {
            value = Constants.DEFAULT_METADATA_VALUE;
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to find and update Errors.
     * @param operationCode : Error operation code
     * @param extraId : Error Extra ID
     * @param errorStatus : Error status
     */
    private void errorUpdates(int operationCode, int extraId, int errorStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "errorUpdates:: operationCode" + operationCode);
        TraceLog.log(Log.INFO, TAG, "errorUpdates:: extraId" + extraId);
        TraceLog.log(Log.INFO, TAG, "errorUpdates:: errorStatus" + errorStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_ERROR_UPDATES_OPERCODE, "operationCode" + operationCode);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_ERROR_UPDATES_EXTRAID, "extraId" + extraId);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_ERROR_UPDATES_ERROR_STATUS, "errorStatus" + errorStatus);
        switch (operationCode) {
            case BtaErrorConstants.ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND:
                if (errorStatus == BtaErrorConstants.ERROR_STATUS_FILE_NOT_FOUND) {
                    mBtServiceNotification.notifyError(Constants.ErrorStatus.STOP_STATE_ERROR);
                } else if (errorStatus == BtaErrorConstants.ERROR_STATUS_FILE_NOT_SUPPORTED) {
                    mBtServiceNotification.notifyError(Constants.ErrorStatus.FILE_ERROR);
                    mErrorState = Constants.ErrorStatus.FILE_ERROR;
                } else if (errorStatus == Constants.ErrorStatus.NO_ERROR) {
                    mBtServiceNotification.notifyError(Constants.ErrorStatus.NO_ERROR);
                    mErrorState = Constants.ErrorStatus.NO_ERROR;
                } else {
                    TraceLog.log(Log.WARN, TAG, "errorUpdates:not determined error");
                }
                break;
            case BtaErrorConstants.ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS:
                if (BtaErrorConstants.ERROR_EXTRA_ID_SET_PLAYER_SETTINGS == extraId) {
                    TraceLog.log(Log.INFO, TAG, "ERROR_EXTRA_ID_SET_PLAYER_SETTINGS");
                }
                break;
            case BtaErrorConstants.ERROR_OPERATION_CODE_BROWSE_PLAYER: {
                if (BtaErrorConstants.ERROR_EXTRA_ID_CHANGE_PATH == extraId) {
                    TraceLog.log(Log.INFO, TAG, "ERROR_EXTRA_ID_CHANGE_PATH");
                } else if (BtaErrorConstants.ERROR_EXTRA_ID_FOLDER_ITEM == extraId) {
                    TraceLog.log(Log.INFO, TAG, "ERROR_EXTRA_ID_FOLDER_ITEM");
                } else if (BtaErrorConstants.ERROR_EXTRA_ID_SEARCH == extraId) {
                    TraceLog.log(Log.INFO, TAG, "ERROR_EXTRA_ID_SEARCH");
                } else if (BtaErrorConstants.ERROR_EXTRA_ID_PLAY_ITEM == extraId) {
                    TraceLog.log(Log.INFO, TAG, "ERROR_EXTRA_ID_PLAY_ITEM");
                } else {
                    TraceLog.log(Log.WARN, TAG, "unknown browse error:" + extraId);
                }
                break;
            }
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked on player settings changed such as repeat/shuffle status.
     * @param intent : Intents are used to signal to the system that a certain event has occurred.
     */
    private void onPlayerSetting(Intent intent) {
        TraceLog.entryLog();
        BluetoothAvrcpPlayerSettings playerSetting =
                intent.getParcelableExtra(Constants.AvrcpBroadcast.EXTRA_PLAYER_SETTING);
        int setting;
        if (playerSetting != null) {
            setting = playerSetting.getSettings();
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_ON_PLAYER_SETTINGS, setting);
            if (DEFAULT_VALUE_ZERO == setting) {
                return;
            }
            if (DEFAULT_VALUE_ZERO != (setting & BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE)) {
                shuffleStatus(playerSetting);
            }
            if (DEFAULT_VALUE_ZERO != (setting & BluetoothAvrcpPlayerSettings.SETTING_REPEAT)) {
                repeatStatus(playerSetting);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify shuffle status from device to HMI.
     * @param playerSetting : Bluetooth Avrcp player settings value.
     */
    private void shuffleStatus(BluetoothAvrcpPlayerSettings playerSetting) {
        TraceLog.entryLog();
        int shuffle = Constants.ShuffleStatus.NOT_SUPPORTED;
        try {
            shuffle = playerSetting.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE);
        } catch (IllegalStateException e) {
            mLogUtility.warn(BtServiceLogIds.BT_SRV_LISTNR_SHUFFLE_STATUS_SETTINGS_EXCEPTION,
                    e.getMessage());
            TraceLog.exceptionLog("BtServiceListener shuffleStatus", e);
        }
        switch (shuffle) {
            case BluetoothAvrcpPlayerSettings.STATE_ALL_TRACK:
            case BluetoothAvrcpPlayerSettings.STATE_GROUP:
                shuffle = Constants.ShuffleStatus.SHUFFLE_ON;
                break;
            case BluetoothAvrcpPlayerSettings.STATE_OFF:
                shuffle = Constants.ShuffleStatus.SHUFFLE_OFF;
                break;
            default:
                break;
        }
        TraceLog.log(Log.INFO, TAG, "shuffleStatus:: " + shuffle);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_SHUFFLE_STATUS, shuffle);
        mBtServiceNotification.notifyShuffleStatus(shuffle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify repeat status from device to HMI.
     * @param playerSetting : Bluetooth Avrcp player settings value.
     */
    private void repeatStatus(BluetoothAvrcpPlayerSettings playerSetting) {
        TraceLog.entryLog();
        int repeat = Constants.RepeatStatus.NOT_SUPPORTED;
        try {
            repeat = playerSetting.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT);
        } catch (IllegalStateException e) {
            mLogUtility.warn(BtServiceLogIds.BT_SRV_LISTNR_REPEAT_STATUS_SETTINGS_EXCEPTION,
                    e.getMessage());
            TraceLog.exceptionLog("BtServiceListener repeatStatus", e);
        }
        switch (repeat) {
            case BluetoothAvrcpPlayerSettings.STATE_ALL_TRACK:
            case BluetoothAvrcpPlayerSettings.STATE_GROUP:
                repeat = Constants.RepeatStatus.REPEAT_ALL;
                break;
            case BluetoothAvrcpPlayerSettings.STATE_SINGLE_TRACK:
                repeat = Constants.RepeatStatus.REPEAT_ONE;
                break;
            case BluetoothAvrcpPlayerSettings.STATE_OFF:
                repeat = Constants.RepeatStatus.REPEAT_OFF;
                break;
            default:
                break;
        }
        TraceLog.log(Log.INFO, TAG, "repeatStatus:: " + repeat);
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_REPEAT_STATUS, repeat);
        mBtServiceNotification.notifyRepeatStatus(repeat);
        TraceLog.exitLog();
    }

    /**
     * @brief Method returns current track info object.
     * @return TrackInfo : track info.
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        if (mTrackInfo == null) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_GET_CURR_TRK_DATA_TRACK_INFO,
                    new Integer[]{mTotalTackCount, mCurrentTrackNumber});
            mTrackInfo = new TrackInfo(mMediaMetaData, mCurrentTrackNumber, mTotalTackCount);
        } else {
            TraceLog.log(Log.WARN, TAG, "BtService Track info not null");
            mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_GET_CURR_TRK_DATA_TRK_INFO_NOT_NULL);

        }
        TraceLog.exitLog();
        return mTrackInfo;
    }

    /**
     * @brief Method to reset track count values on device connection change.
     */
    public void resetValues() {
        TraceLog.entryLog();
        mCurrentTrackNumber = Constants.DEFAULT_INT_VALUE_ZERO;
        mTotalTackCount = Constants.DEFAULT_INT_VALUE_ZERO;
        mErrorState = Constants.ErrorStatus.NO_ERROR;
        mMediaMetaData = new MediaMetaData();
        TraceLog.exitLog();
    }

    /**
     * @brief Method returns the current play status.
     * @return boolean : Play status.
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        boolean playStatus = mPlayStatus;
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_GET_PLAY_STATUS, playStatus);
        return playStatus;
    }

    /**
     * @brief Method returns the current playback stop status.
     * @return boolean : playback stop status.
     */
    public boolean getPlaybackStopStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlaybackStopStatus;
    }

    /**
     * @brief Method which returns the error status.
     * @return int : error status.
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        int errorStatus = mErrorState;
        mLogUtility.info(BtServiceLogIds.BT_SRV_LISTNR_GET_ERROR_STATUS, errorStatus);
        return errorStatus;
    }
}