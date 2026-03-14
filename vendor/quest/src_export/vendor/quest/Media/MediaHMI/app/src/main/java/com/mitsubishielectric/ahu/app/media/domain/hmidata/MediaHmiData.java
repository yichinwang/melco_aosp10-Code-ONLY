/**
 * @file        MediaHmiData.java
 * @brief       This is the HMI data class to update values received from service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @brief   Implementation for MediaHmiData class.
 *          MediaHmiData contains the data values received from service.
 */
public class MediaHmiData {

    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store connection status of available sources
     */
    private int[] mConnectionStatus = new int[MediaConstants.CONST_ELEVEN];
    /**
     * Variable to store the current source state
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the previous source state
     */
    private SourceStateInfo mPreviousSourceInfo;

    /**
     * Variable to store the current track information
     */
    private TrackInfo mTrackInfo;
    /**
     * Variable to store the current progress information
     */
    private MediaProgress mMediaProgress;
    /**
     * Variable to store the current track album art path
     */
    private String mAlbumArtPath;
    /**
     * Variable to store the current  msp logo path
     */
    private String mMspLogoPath;
    /**
     * Variable to store the current source file error type
     */
    private int mErrorType;
    /**
     * Variable to store the current play status
     */
    private int mPlayStatus;
    /**
     * Variable to store the current controller list
     */
    private ControllerList mControllerList;
    /**
     * Variable to store the current source's shuffle status
     */
    private int mShuffleStatus;
    /**
     * Variable to store the current source's ThumbUpState
     */
    private boolean mThumbUpState;
    /**
     * Variable to store the current source's ThumbDownState
     */
    private boolean mThumbDownState;
    /**
     * Variable to store recent sources.
     */
    private int[] mSourceArray;
    /**
     * Variable to store the current source's repeat status
     */
    private int mRepeatStatus;
    /**
     * Variable to store the object of audio mute state.
     */
    private int mMuteState;
    /**
     * Variable to store the object of application type.
     */
    private int mApplicationType;
    /**
     * Variable to store the indexing status
     */
    private MediaIndexingStatus mIndexingStatus;
    /**
     * Variable to store the balance/fade values
     */
    private BalanceFadeValues mBalanceFadeValues;
    /**
     * Variable to store the Speed Adjusted Vol Setting
     */
    private int mSpeedAdjustedVolStatus;
    /**
     * Variable to store the Surround sound Setting
     */
    private int mSurroundSoundStatus;
    /**
     * Variable to store the aux volume offset
     */
    private int mAuxVolumeOffset;
    /**
     * Variable to store the equalizer values
     */
    private EqualizerValues mEqualizerValues;

    /**
     * Variable to store the auto play status
     */
    private int mAutoPlayStatus;

    /**
     * Variable to store the auto radio on status
     */
    private int mAutoRadioOnStatus;

    /**
     * Variable to store the alexa auth state
     */
    private boolean mAlexaAuthState;

    /**
     * Variable to store the loudness on status
     */
    private int mLoudnessOnStatus;

    /**
     * Variable to store the radio off with door status
     */
    private int mRadioOffWithDoor;
    /**
     * Variable to store the usb1 device type
     */
    private int mUsb1DeviceType;

    /**
     * Variable to store the usb2 device type
     */
    private int mUsb2DeviceType;

    /**
     * For identifying the current selected fragment.
     */
    private int mCurrentFragment;

    /**
     * For identifying the current selected fragment of widget.
     */
    private int mCurrentWidgetFragment;

    /**
     * For identifying the active settings category id.
     */
    private int mSettingsActiveCategoryId;

    /**
     * For identifying the if app is active.
     */
    private int mAppActiveStatus;

    /**
     * Variable to store the Driver Distraction State Type 1
     */
    private int mJudgementStateType1;

    /**
     * Variable to store the Driver Distraction State Type 4
     */
    private int mJudgementStateType4;

    /**
     * Save the usb1 device name
     */
    private String mUsb1DeviceName;

    /**
     * Save the usb2 device name
     */
    private String mUsb2DeviceName;

    /**
     * Save the BT device name
     */
    private String mBtDeviceName;

    /**
     * Variable to store the vehicle configuration
     */
    private VehicleConfig mVehicleConfig;

    /**
     * List of USB1 projection
     */
    private int mUsb1ProjectionType;

    /**
     * List of USB2 projection
     */
    private int mUsb2ProjectionType;

    /**
     * List of dedicated projection type.
     */
    private int mDedicatedProjectionType;

    /**
     * Variable to indicate service connected or not.
     */
    private boolean mIsServiceReady;

    /**
     * Variable to store sxm popup screen value.
     */
    private String mSxmPopupScreen;

    /**
     * Variable to indicate whether phone call is active.
     */
    private boolean mIsPhoneCallActive;

    /**
     * Variable to indicate whether announcement is wait or not.
     */
    private boolean mIsAnnouncementWait;

    /**
     * Variable to store the object of top activity.
     */
    private int mTopActivity;

    /**
     * Variable to store the receipt number of active sxm popup.
     */
    private int mActivePopupReceiptNumber;

    /**
     * Variable to store the sxm channel number.
     */
    private long mSxmChannelNumber;

    /**
     * Variable to store favorite bar visibility status
     */
    private boolean mFavoriteVisibility;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable to store the selected tab index.
     */
    private int mMultiPagerTabIndex;

    /**
     * Variable to store emergency call status.
     */
    private int mEmergencyCallStatus;

    /**
     * Variable for keeping ipod A2dp connection status
     */
    private HashMap<Integer, Integer> mIpodA2dpConnectionStatus;

    /**
     * Variable to store getDabPresence value.
     */
    private boolean mDabPresence;

    /**
     * Variable for surround sound available status based on source.
     */
    private boolean mIsSurroundSoundAvailable;

    /**
     * Variable to store All preset click.
     */
    private boolean mSxmAllPresetActive = false;

    /**
     * Variable to store object of MediaSettingsValues.
     */
    private MediaSettingsValues mMediaSettingsValues;

    /**
     * Boolean to store whether linear tuner currently showing or not.
     */
    private boolean mIsLinearShown;

    /**
     * @brief MediaHmiData constructor
     */
    public MediaHmiData() {
        TraceLog.entryLog();
        mJudgementStateType1 = Constants.JudgmentState.NOT_RESTRICTED;
        mJudgementStateType4 = Constants.JudgmentState.NOT_RESTRICTED;
        mConnectionStatus[Constants.SourceType.RADIO_FM]  = Constants.ConnectionStatus.NOT_SUPPORTED;
        mConnectionStatus[Constants.SourceType.RADIO_AM]  = Constants.ConnectionStatus.NOT_SUPPORTED;
        mConnectionStatus[Constants.SourceType.SIRIUS_XM] = Constants.ConnectionStatus.NOT_SUPPORTED;
        mConnectionStatus[Constants.SourceType.USB1]      = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.USB2]      = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.CP_PROJECTION]      = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.AA_PROJECTION]      = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.CL_PROJECTION]      = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.BTA]       = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.AUX]       = Constants.ConnectionStatus.DISCONNECTED;
        mConnectionStatus[Constants.SourceType.ALEXA]     = Constants.ConnectionStatus.NOT_SUPPORTED;
        mSpeedAdjustedVolStatus                           = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF;
        mSurroundSoundStatus                              = Constants.SurroundStatus.NOT_AVAILABLE;
        mAutoPlayStatus                                   = Constants.AutoPlayStatus.AUTO_PLAY_OFF;
        mAutoRadioOnStatus                                = Constants.AutoRadioStatus.AUTO_RADIO_OFF;
        mLoudnessOnStatus                                 = Constants.LoudnessStatus.LOUDNESS_SETTING_OFF;
        mRadioOffWithDoor                                 = Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF;
        mUsb1DeviceType                                   = Constants.SourceType.NONE;
        mUsb2DeviceType                                   = Constants.SourceType.NONE;
        mCurrentFragment                                  = MediaConstants.FragmentsTag.DEFAULT_FRAGMENT;
        mCurrentWidgetFragment                            = MediaConstants.FragmentsTag.DEFAULT_FRAGMENT;
        mUsb1DeviceName = Constants.DEFAULT_DEVICE_NAME;
        mUsb2DeviceName = Constants.DEFAULT_DEVICE_NAME;
        mBtDeviceName = Constants.DEFAULT_DEVICE_NAME;
        mUsb1ProjectionType = Constants.ProjectionType.NONE;
        mUsb2ProjectionType = Constants.ProjectionType.NONE;
        mDedicatedProjectionType = Constants.ProjectionType.NONE;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFavoriteVisibility = true;
        mPreviousSourceInfo = new SourceStateInfo(Constants.SourceType.NONE);
        mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        mIpodA2dpConnectionStatus = new HashMap<>();
        //initializing media hmi data
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        mTrackInfo = new TrackInfo(null, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        mMediaProgress = new MediaProgress(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        mIndexingStatus = new MediaIndexingStatus(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        mMultiPagerTabIndex = MediaConstants.TabIndex.PLAYING;
        mAlbumArtPath = MediaConstants.EMPTY_STRING;
        mErrorType = Constants.ErrorStatus.NO_ERROR;
        mPlayStatus = Constants.PlayStatus.PAUSE;
        mShuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        mRepeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize member variable during source change
     */
    public void initializeMediaHmiData() {
        TraceLog.entryLog();
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        mTrackInfo = new TrackInfo(
                null, MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        mMediaProgress = new MediaProgress(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        mIndexingStatus = new MediaIndexingStatus(MediaConstants.CONST_ZERO,
                MediaConstants.CONST_ZERO);

        mAlbumArtPath                          = MediaConstants.EMPTY_STRING;
        mErrorType                             = Constants.ErrorStatus.NO_ERROR;
        mPlayStatus                            = Constants.PlayStatus.PAUSE;
        mShuffleStatus                         = Constants.ShuffleStatus.NOT_SUPPORTED;
        mRepeatStatus                          = Constants.RepeatStatus.NOT_SUPPORTED;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the media play time to zero
     */
    public void resetMediaProgressTime() {
        TraceLog.entryLog();
        mMediaProgress = new MediaProgress(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the connection status of a source
     * @param sourceType : source type
     * @return int : connectionStatus
     */
    public int getConnectionStatusData(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getConnectionStatusData sourceType : " + sourceType);
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (validateSourceType(sourceType)) {
            connectionStatus = mConnectionStatus[sourceType];
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid sourceType");
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to get the device type of a source
     * @param sourceType : source type
     * @return int : device type
     */
    public int getConnectedDeviceType(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getConnectedDeviceType sourceType : " + sourceType);
        int deviceType = Constants.DeviceType.NONE;
        if (validateSourceType(sourceType)) {
            int connectionStatus =  getConnectionStatusData(sourceType);
            if (sourceType == Constants.SourceType.USB1) {
                deviceType = mUsb1DeviceType;
            } else if (sourceType == Constants.SourceType.USB2) {
                deviceType = mUsb2DeviceType;
            } else if (sourceType == Constants.SourceType.CP_PROJECTION
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                deviceType = Constants.DeviceType.PROJECTION_WIRED_CP;
            } else if (sourceType == Constants.SourceType.AA_PROJECTION
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                deviceType = Constants.DeviceType.PROJECTION_WIRED_AA;
            } else if (sourceType == Constants.SourceType.CL_PROJECTION
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                deviceType = Constants.DeviceType.PROJECTION_WIRED_CL;
            } else {
                TraceLog.log(Log.INFO, TAG, "getConnectedDeviceType invalid sourceType");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid sourceType");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, "getConnectedDeviceType deviceType: " + deviceType);
        return deviceType;
    }

    /**
     * @brief Method to set the connection status of a source
     * @param deviceConnectInfo : Device Connection info
     */
    public void setConnectionStatusData(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();

        if (deviceConnectInfo != null) {
            int sourceType = deviceConnectInfo.getSourceType();
            TraceLog.log(Log.INFO, TAG, "setConnectionStatusData sourceType : " + sourceType);

            synchronized (this) {
                if (validateSourceType(sourceType)) {
                    mConnectionStatus[sourceType] = deviceConnectInfo.getConnectionStatus();
                }
                setProjectionDeviceInfo(sourceType, deviceConnectInfo.getDeviceType(),
                        deviceConnectInfo.getConnectionStatus());
                if (deviceConnectInfo.getConnectionStatus() == Constants.ConnectionStatus.CONNECTED) {
                    String deviceName = deviceConnectInfo.getDeviceName();
                    if (deviceName != null && TextUtils.isEmpty(deviceName.trim())) {
                        deviceName = null;
                    }
                    if (sourceType == Constants.SourceType.USB1) {
                        mUsb1DeviceType = deviceConnectInfo.getDeviceType();
                        mUsb1DeviceName = deviceName;
                    }
                    if (sourceType == Constants.SourceType.USB2) {
                        mUsb2DeviceType = deviceConnectInfo.getDeviceType();
                        mUsb2DeviceName = deviceName;
                    }
                    if (sourceType == Constants.SourceType.BTA) {
                        mBtDeviceName = deviceName;
                    }
                } else {
                    if (sourceType == Constants.SourceType.USB1) {
                        mUsb1DeviceType = Constants.DeviceType.MSC;
                    } else if (sourceType == Constants.SourceType.USB2) {
                        mUsb2DeviceType = Constants.DeviceType.MSC;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "setConnectionStatusData invalid sourceType");
                    }
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "deviceConnectionInfo is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source state of a device
     * @param sourceStateInfo : current source state info
     */
    public void setCurrentSourceStateData(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        synchronized (this) {
            if (sourceStateInfo != null) {
                mSourceStateInfo = sourceStateInfo;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the source state of a device
     * @return SourceStateInfo : current source state info
     */
    public SourceStateInfo getCurrentSourceStateData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceStateInfo;
    }

    /**
     * @brief Method to set the current track info
     * @param trackInfo : Track Information
     */
    public void setCurrentTrackData(TrackInfo trackInfo) {
        TraceLog.entryLog();
        synchronized (this) {
            mTrackInfo = trackInfo;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current track info
     * @return TrackInfo : Track Information
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTrackInfo;
    }

    /**
     * @brief Method to check alexa auth state
     * @return AlexaAuthState : Alexa authState
     */
    public boolean isAlexaLinked() {
        TraceLog.entryLog();
        TraceLog.entryLog();
        return mAlexaAuthState;
    }


    /**
     * @brief Method to check alexa auth state
     * @param authState : alexa auth state
     */
    public void setAlexaAuthState(boolean authState) {
        TraceLog.entryLog();
        mAlexaAuthState = authState;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the current track album art path
     * @param albumArtPath : Album art path
     */
    public void setAlbumArtData(String albumArtPath) {
        TraceLog.entryLog();
        synchronized (this) {
            mAlbumArtPath = albumArtPath;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current track album art path
     * @return String : Album art path
     */
    public String getAlbumArtData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAlbumArtPath;
    }


    /**
     * @brief Method to set the current msp logo path
     * @param mspLogoPath : Msp logo path
     */
    public void setMspLogoData(String mspLogoPath) {
        TraceLog.entryLog();
        synchronized (this) {
            mMspLogoPath = mspLogoPath;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current msp logo path
     * @return String : msp logo path
     */
    public String getMspLogoData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMspLogoPath;
    }

    /**
     * @brief Method to set the current source file error type
     * @param errorType : Error Type
     */
    public void setErrorData(int errorType) {
        TraceLog.entryLog();
        mErrorType = errorType;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source file error type
     * @return int : Error Type
     */
    public int getErrorData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mErrorType;
    }

    /**
     * @brief Method to validate the source type index
     * @param sourceType : source Type
     * @return boolean : is valid source
     */
    private boolean validateSourceType(int sourceType) {
        boolean isSourceValid = MediaConstants.CONST_FALSE;

        if (sourceType > Constants.SourceType.NONE && sourceType
                <= Constants.SourceType.ALEXA) {
            isSourceValid = MediaConstants.CONST_TRUE;
        }
        TraceLog.log(Log.INFO, TAG, "isSourceValid : " + isSourceValid);
        return isSourceValid;
    }

    /**
     * @brief Method to set the current source shuffle status
     * @param shuffleStatus : shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mShuffleStatus = shuffleStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source shuffle status
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mShuffleStatus;
    }

    /**
     * @brief Method to set the current thumb up state
     * @param thumbUpState : thumbUpState
     */
    public void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        mThumbUpState = thumbUpState;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source thumb up state
     * @return boolean : thumb up state
     */
    public boolean getThumbUpState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mThumbUpState;
    }

    /**
     * @brief Method to set the current thumb down state
     * @param thumbDownState :thumbDownState
     */
    public void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        mThumbDownState = thumbDownState;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source thumb down state
     * @return boolean : thumb down state
     */
    public boolean getThumbDownState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mThumbDownState;
    }

    /**
     * @brief Method to set the source controllerList
     * @param controllerList : controllerList
     */
    public void setControllerList(ControllerList controllerList) {
        TraceLog.entryLog();
        synchronized (this) {
            if (controllerList != null) {
                mControllerList = controllerList;
                setAlexaPlayControlStatus(controllerList);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to setAlexaPlayControlStatus
     * @param controllerList : Alexa playback controllerList
     */
    public void setAlexaPlayControlStatus(ControllerList controllerList) {
        TraceLog.entryLog();
        List<ControllerItem> controllerItemList = controllerList.getControllerItemList();
        for (ControllerItem controllerItem : controllerItemList)  {
            switch (controllerItem.getControlType()) {
                case Constants.ControllerItemType.SHUFFLE:
                    if (controllerItem.getIsSelected()) {
                        mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
                    } else {
                        mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
                    }
                    break;
                case Constants.ControllerItemType.LOOP:
                    if (controllerItem.getIsSelected()) {
                        mRepeatStatus = Constants.RepeatStatus.REPEAT_ONE;
                    } else {
                        mRepeatStatus = Constants.RepeatStatus.REPEAT_OFF;
                    }
                    break;
                case Constants.ControllerItemType.THUMBS_UP:
                    mThumbUpState = controllerItem.getIsSelected();
                    break;
                case Constants.ControllerItemType.THUMBS_DOWN:
                    mThumbDownState = controllerItem.getIsSelected();
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "controller type not recognised");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source controller list
     * @return ControllerList : controller list
     */
    public ControllerList getControllerList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mControllerList;
    }

    /**
     * @brief Method to set Source List
     */
    public void setRecentSourceList(int[] sourceList) {
        TraceLog.entryLog();
        mSourceArray =  sourceList.clone();
        TraceLog.log(Log.INFO, TAG, "mSourceArray : " + Arrays.toString(sourceList));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Source List
     */
    public int[] getRecentSourceList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceArray.clone();
    }

    /**
     * @brief Method to set the current source repeat status
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mRepeatStatus = repeatStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current source repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRepeatStatus;
    }

    /**
     * @brief Method to set the current play status
     * @param playStatus : play status
     */
    public void setPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mPlayStatus = playStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current play status
     * @return int : play status
     */
    public int getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlayStatus;
    }

    /**
     * @brief Method to set the current indexing status
     * @param indexingStatus : indexing Status
     */
    public void setIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();

        if (indexingStatus != null) {
            TraceLog.log(Log.INFO, TAG, "Received HMI count :" + indexingStatus.getCount()
                    + " \nProgress : " + indexingStatus.getIndexingProgress());
        } else {
            TraceLog.log(Log.INFO, TAG, "indexingStatus is null");
        }
        mIndexingStatus = indexingStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current indexing status
     * @return indexingStatus : indexing status
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIndexingStatus;
    }

    /**
     * @brief Method to set the current vehicle config
     * @param vehicleConfig : vehicle config
     */
    public void setVehicleConfig(VehicleConfig vehicleConfig) {
        TraceLog.entryLog();

        if (vehicleConfig != null) {
            TraceLog.log(Log.INFO, TAG, "Market Area :" + vehicleConfig.getMarketArea()
                    + " \nCountry Code : " + vehicleConfig.getCountryCode()
                    + " \nAux Presence : " + vehicleConfig.getAuxPresence()
                    + " \nUsb Presence : " + vehicleConfig.getUsbPresence()
                    + " \nExternal Ports : " + vehicleConfig.getExternalPorts()
                    + " \nDab Presence : " + vehicleConfig.getDabPresence()
                    + " \nSiriusxm Presence : " + vehicleConfig.getSiriusxmPresence()
                    + " \nAlexa Presence : " + vehicleConfig.getAlexaPresence());
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfig is null");
        }
        mVehicleConfig = vehicleConfig;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the vehicle configuration
     * @return VehicleConfig : vehicle configurations
     */
    public VehicleConfig getVehicleConfig() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mVehicleConfig;
    }


    /**
     * @brief Method to set the progress info
     * @param mediaProgress : progress Information
     */
    public void setCurrentProgress(MediaProgress mediaProgress) {
        TraceLog.entryLog();
        mMediaProgress = mediaProgress;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current progress info
     * @return MediaProgress : progress Information
     */
    public MediaProgress getCurrentProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaProgress;
    }

    /**
     * @brief Method to set the media init data
     * @param mediaInitData : media init data
     */
    public void setMediaInitData(MediaInitData mediaInitData) {
        TraceLog.entryLog();
        if (mediaInitData != null) {
            mSourceStateInfo = mediaInitData.getSourceStateInfo();
            TraceLog.log(Log.INFO, TAG, "mSourceStateInfo : " + mSourceStateInfo);
            mTrackInfo = mediaInitData.getTrackInfo();
            TraceLog.log(Log.INFO, TAG, "mTrackInfo : " + mTrackInfo);
            mAlbumArtPath = mediaInitData.getAlbumArtPath();
            TraceLog.log(Log.INFO, TAG, "mAlbumArtPath : " + mAlbumArtPath);
            mMspLogoPath = mediaInitData.getMspLogoPath();
            TraceLog.log(Log.INFO, TAG, "mMspLogoPath : " + mMspLogoPath);
            mAlexaAuthState = mediaInitData.getAuthState();
            TraceLog.log(Log.INFO, TAG, "mAlexaAuthState : " + mAlexaAuthState);
            mErrorType = mediaInitData.getErrorStatus();
            TraceLog.log(Log.INFO, TAG, "mErrorType : " + mErrorType);
            mConnectionStatus[Constants.SourceType.USB1] = mediaInitData.getUsb1ConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "usb1ConnStatus : "
                    + mConnectionStatus[Constants.SourceType.USB1]);
            mConnectionStatus[Constants.SourceType.USB2] = mediaInitData.getUsb2ConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "usb2ConnStatus : "
                    + mConnectionStatus[Constants.SourceType.USB2]);
            mConnectionStatus[Constants.SourceType.BTA] = mediaInitData.getBt1ConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "bt1ConnStatus : "
                    + mConnectionStatus[Constants.SourceType.BTA]);
            mConnectionStatus[Constants.SourceType.AUX] = mediaInitData.getAuxConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "auxConnStatus : "
                    + mConnectionStatus[Constants.SourceType.AUX]);
            mConnectionStatus[Constants.SourceType.CP_PROJECTION] = mediaInitData
                    .getCarPlayConnectionStatus();
            mConnectionStatus[Constants.SourceType.AA_PROJECTION] = mediaInitData
                    .getAndroidAutoConnectionStatus();
            mConnectionStatus[Constants.SourceType.CL_PROJECTION] = mediaInitData
                    .getCarLifeConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "cpProjectionConnStatus : "
                    + mConnectionStatus[Constants.SourceType.CP_PROJECTION]);
            TraceLog.log(Log.INFO, TAG, "aaProjectionConnStatus : "
                    + mConnectionStatus[Constants.SourceType.AA_PROJECTION]);
            TraceLog.log(Log.INFO, TAG, "clProjectionConnStatus : "
                    + mConnectionStatus[Constants.SourceType.CL_PROJECTION]);
            mControllerList = mediaInitData.getControllerList();
            TraceLog.log(Log.INFO, TAG, "mControllerList : " + mControllerList);
            mPlayStatus = mediaInitData.getPlayStatus();
            TraceLog.log(Log.INFO, TAG, "mPlayStatus : " + mPlayStatus);
            mShuffleStatus = mediaInitData.getShuffleStatus();
            TraceLog.log(Log.INFO, TAG, "mShuffleStatus : " + mShuffleStatus);
            mRepeatStatus = mediaInitData.getRepeatStatus();
            TraceLog.log(Log.INFO, TAG, "mRepeatStatus : " + mRepeatStatus);
            mThumbDownState = mediaInitData.getThumbDownState();
            TraceLog.log(Log.INFO, TAG, "mThumbDownState : " + mThumbDownState);
            mThumbUpState = mediaInitData.getThumbUpState();
            TraceLog.log(Log.INFO, TAG, "mThumbDownState : " + mThumbUpState);
            mIndexingStatus = mediaInitData.getIndexingStatus();
            TraceLog.log(Log.INFO, TAG, "mIndexingStatus : " + mIndexingStatus);
            mUsb1DeviceType = mediaInitData.getUsb1DeviceType();
            TraceLog.log(Log.INFO, TAG, "mUsbDeviceType : " + mUsb1DeviceType);
            mUsb2DeviceType = mediaInitData.getUsb2DeviceType();
            TraceLog.log(Log.INFO, TAG, "mUsbDeviceType : " + mUsb2DeviceType);
            TraceLog.log(Log.INFO, TAG, "mUsb2DeviceName : " + mUsb2DeviceName);
            mBtDeviceName = mediaInitData.getBtaDeviceName();
            TraceLog.log(Log.INFO, TAG, "mBtDeviceName : " + mBtDeviceName);
            mUsb1DeviceName = mediaInitData.getUsb1DeviceName();
            TraceLog.log(Log.INFO, TAG, "mUsb1DeviceName : " + mUsb1DeviceName);
            mUsb2DeviceName = mediaInitData.getUsb2DeviceName();
            TraceLog.log(Log.INFO, TAG, "mUsb2DeviceName : " + mUsb2DeviceName);
            mMuteState = mediaInitData.getMuteState();
            TraceLog.log(Log.INFO, TAG, "mMuteState : " + mMuteState);
            setProjectionDeviceInfo(Constants.SourceType.USB1, mUsb1DeviceType,
                    mConnectionStatus[Constants.SourceType.USB1]);
            setProjectionDeviceInfo(Constants.SourceType.USB2, mUsb2DeviceType,
                    mConnectionStatus[Constants.SourceType.USB2]);
            setProjectionDeviceInfo(Constants.SourceType.CP_PROJECTION,
                    Constants.DeviceType.PROJECTION_WIRED_CP,
                    mConnectionStatus[Constants.SourceType.CP_PROJECTION]);
            setProjectionDeviceInfo(Constants.SourceType.AA_PROJECTION,
                    Constants.DeviceType.PROJECTION_WIRED_AA,
                    mConnectionStatus[Constants.SourceType.AA_PROJECTION]);
            setProjectionDeviceInfo(Constants.SourceType.CL_PROJECTION,
                    Constants.DeviceType.PROJECTION_WIRED_CL,
                    mConnectionStatus[Constants.SourceType.CL_PROJECTION]);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the initial settings values
     * @param mediaSettingsValues : current settings values
     */
    public void setCurrentSettings(MediaSettingsValues mediaSettingsValues) {
        TraceLog.entryLog();
        if (mediaSettingsValues != null) {
            mSpeedAdjustedVolStatus = mediaSettingsValues.getSpeedAdjVol();
            TraceLog.log(Log.INFO, TAG, "mSpeedAdjustedVolStatus : " + mSpeedAdjustedVolStatus);
            mSurroundSoundStatus = mediaSettingsValues.getSurroundSound();
            TraceLog.log(Log.INFO, TAG, "mSurroundSoundStatus : " + mSurroundSoundStatus);
            mAutoPlayStatus = mediaSettingsValues.getAutoPlay();
            TraceLog.log(Log.INFO, TAG, "mAutoPlayStatus : " + mAutoPlayStatus);
            mAutoRadioOnStatus = mediaSettingsValues.getAutoOnRadio();
            TraceLog.log(Log.INFO, TAG, "mAutoRadioOnStatus : " + mAutoRadioOnStatus);
            mRadioOffWithDoor = mediaSettingsValues.getRadioOffWithDoor();
            TraceLog.log(Log.INFO, TAG, "mRadioOffWithDoor : " + mRadioOffWithDoor);
            mAuxVolumeOffset = mediaSettingsValues.getAuxVolume();
            TraceLog.log(Log.INFO, TAG, "mAuxVolumeOffset : " + mAuxVolumeOffset);
            mLoudnessOnStatus = mediaSettingsValues.getLoudness();
            TraceLog.log(Log.INFO, TAG, "mLoudnessOnStatus : " + mLoudnessOnStatus);
            setBalanceFadeSettings(new BalanceFadeValues(MediaConstants.ITEM_INVALID,
                    mediaSettingsValues.getBalance(), mediaSettingsValues.getFade(),
                    mediaSettingsValues.getBalancePixelPosition(),
                    mediaSettingsValues.getFadePixelPosition()));
            setEqualizerValues(new EqualizerValues(mediaSettingsValues.getBass(),
                    mediaSettingsValues.getMiddle(), mediaSettingsValues.getTreble()));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues : Balance/Fade value
     */
    public BalanceFadeValues getBalanceFadeSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBalanceFadeValues;
    }

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values
     */
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        mBalanceFadeValues = balanceFadeValue;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Surround Sound Setting
     * @param status : Surround Sound Setting
     */
    public void setSurroundSoundSettings(int status) {
        TraceLog.entryLog();
        mSurroundSoundStatus = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Surround Sound Setting
     * @return int : Surround Sound Setting
     */
    public int getSurroundSoundSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSurroundSoundStatus;
    }

    /**
     * @brief Method to set Speed Adjusted Vol Setting
     * @param status : Speed Adjusted Vol Setting
     */
    public void setSpeedAdjustedVolSetting(int status) {
        TraceLog.entryLog();
        mSpeedAdjustedVolStatus = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Speed Adjusted Vol Setting
     * @return int : Speed Adjusted Vol Setting
     */
    public int getSpeedAdjustedVolSetting() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSpeedAdjustedVolStatus;
    }

    /**
     * @brief Method to get the equalizer values
     * @return EqualizerValues  : equalizer Values
     */
    public EqualizerValues getEqualizerValues() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mEqualizerValues " + mEqualizerValues);
        TraceLog.exitLog();
        return mEqualizerValues;
    }

    /**
     * @brief Method to set the equalizer values
     * @param equalizerValues : equalizer values
     */
    public void setEqualizerValues(EqualizerValues equalizerValues) {
        TraceLog.entryLog();
        int bass = MediaConstants.CONST_ZERO;
        int middle = MediaConstants.CONST_ZERO;
        int treble = MediaConstants.CONST_ZERO;
        if (equalizerValues != null) {
            bass = MediaUtils.validateRange(equalizerValues.getBass(),
                    MediaConstants.EQUALIZER_MINVAL, MediaConstants.EQUALIZER_MAXVAL);
            middle = MediaUtils.validateRange(equalizerValues.getMiddle(),
                    MediaConstants.EQUALIZER_MINVAL, MediaConstants.EQUALIZER_MAXVAL);
            treble = MediaUtils.validateRange(equalizerValues.getTreble(),
                    MediaConstants.EQUALIZER_MINVAL, MediaConstants.EQUALIZER_MAXVAL);
        }
        mEqualizerValues = new EqualizerValues(bass, middle, treble);
        TraceLog.log(Log.INFO, TAG, "mEqualizerValues " + mEqualizerValues);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the aux volume offset value
     * @return int : Aux Volume Offset
     */
    public int getAuxVolumeOffset() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "auxVolOffset " + mAuxVolumeOffset);
        TraceLog.exitLog();
        return mAuxVolumeOffset;
    }

    /**
     * @brief Method to set the aux volume offset value
     * @param auxVolumeOffset : volume offset values
     */
    public void setAuxVolumeOffset(int auxVolumeOffset) {
        TraceLog.entryLog();
        mAuxVolumeOffset = MediaUtils.validateRange(auxVolumeOffset,
                MediaConstants.AUX_MINVAL, MediaConstants.AUX_MAXVAL);
        TraceLog.log(Log.INFO, TAG, "mAuxVolumeOffset " + mAuxVolumeOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings status
     * @param settingsStatus : auto radio settings status
     */
    public void setAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        mAutoRadioOnStatus = settingsStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int : auto radio settings status
     */
    public int getAutoRadioSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAutoRadioOnStatus;
    }

    /**
     * @brief Method to set loudness settings status
     * @param loudnessSettingsStatus : loudness settings status
     */
    public void setLoudnessSettings(int loudnessSettingsStatus) {
        TraceLog.entryLog();
        mLoudnessOnStatus = loudnessSettingsStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the loudness settings status.
     * @return int : loudness settings status
     */
    public int getLoudnessSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mLoudnessOnStatus;
    }

    /**
     * @brief Method to set radio off with door settings status
     * @param settingsStatus : radio off with door settings status
     */
    public void setRadioOffWithDoorSettings(int settingsStatus) {
        TraceLog.entryLog();
        mRadioOffWithDoor = settingsStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int : auto radio settings status
     */
    public int getRadioOffWithDoorSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioOffWithDoor;
    }

    /**
     * @brief Method to set auto play settings status
     * @param autoPlayStatus : auto play settings status
     */
    public void setAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        mAutoPlayStatus = autoPlayStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto play settings status.
     * @return int : auto play settings status
     */
    public int getAutoPlaySettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAutoPlayStatus;
    }

    /**
     * @brief Method to convert device type to projection type.
     * @param deviceType : device type.
     * @return ProjectionType of from device type.
     */
    private int convertToProjectionType(int deviceType) {
        int projectionType = Constants.ProjectionType.NONE;
        switch (deviceType) {
            case Constants.DeviceType.PROJECTION_WIRED_AA:
            case Constants.DeviceType.PROJECTION_WIRELESS_AA:
                projectionType = Constants.ProjectionType.ANDROID_AUTO;
                break;
            case Constants.DeviceType.PROJECTION_WIRED_CP:
            case Constants.DeviceType.PROJECTION_WIRELESS_CP:
                projectionType = Constants.ProjectionType.APPLE_CARPLAY;
                break;
            case Constants.DeviceType.PROJECTION_WIRED_CL:
                projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
                break;
            default:
                break;
        }
        return projectionType;
    }

    /**
     * @brief Method to save projection information of a device type.
     * @param sourceType : source type.
     * @param deviceType : device type.
     */
    private void setProjectionDeviceInfo(int sourceType, int deviceType, int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "Projection source: " + sourceType);
        int projectionType = Constants.ProjectionType.NONE;
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (sourceType == Constants.SourceType.CP_PROJECTION) {
                projectionType = Constants.ProjectionType.APPLE_CARPLAY;
            } else if (sourceType == Constants.SourceType.AA_PROJECTION) {
                projectionType = Constants.ProjectionType.ANDROID_AUTO;
            } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
                projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
            } else  {
                projectionType = convertToProjectionType(deviceType);
            }
        }
        TraceLog.log(TAG, "Projection type: "
                + projectionType);
        switch (sourceType) {
            case Constants.SourceType.USB1:
                mUsb1ProjectionType = projectionType;
                break;
            case Constants.SourceType.USB2:
                mUsb2ProjectionType = projectionType;
                break;
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
                mDedicatedProjectionType = projectionType;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Event not handled");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get projection type
     * @param sourceType : source type
     * @return projectionType: usb1 projection type
     */
    public int getProjectionType(int sourceType) {
        TraceLog.entryLog();
        int projectionType = Constants.ProjectionType.NONE;
        switch (sourceType) {
            case Constants.SourceType.USB1:
                projectionType = mUsb1ProjectionType;
                break;
            case Constants.SourceType.USB2:
                projectionType = mUsb2ProjectionType;
                break;
            case Constants.SourceType.CP_PROJECTION:
                projectionType = Constants.ProjectionType.APPLE_CARPLAY;
                break;
            case Constants.SourceType.AA_PROJECTION:
                projectionType = Constants.ProjectionType.ANDROID_AUTO;
                break;
            case Constants.SourceType.CL_PROJECTION:
                projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Event not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "projectionType : " + projectionType);
        TraceLog.exitLog();
        return projectionType;
    }

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : returning current selected fragment.
     */
    public int getCurrentFragment() {
        return mCurrentFragment;
    }

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : current selected fragment.
     */
    public void setCurrentFragment(int selectedFragment) {
        String status = " setCurrentFragment selectedFragment : " + selectedFragment;
        TraceLog.log(Log.INFO, TAG, status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
        this.mCurrentFragment = selectedFragment;
    }

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : returning current selected fragment.
     */
    public int getActiveWidgetFragment() {
        return mCurrentWidgetFragment;
    }

    /**
     * @brief Method to set the current selected widget fragment.
     * @param selectedFragment : current selected fragment of widget.
     */
    public void setActiveWidgetFragment(int selectedFragment) {
        if (this.mCurrentWidgetFragment != selectedFragment) {
            this.mCurrentWidgetFragment = selectedFragment;
        }
    }

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : returning current selected fragment.
     */
    public int getSettingsActiveCategoryId() {
        return mSettingsActiveCategoryId;
    }

    /**
     * @brief Method to set the current selected fragment.
     * @param activeCategoryId : current selected fragment.
     */
    public void setSettingsActiveCategoryId(int activeCategoryId) {
        this.mSettingsActiveCategoryId = activeCategoryId;
    }

    /**
     * @brief  Method to get the app active status.
     * @return int : returning app active status.
     */
    public int getAppActiveStatus() {
        return mAppActiveStatus;
    }

    /**
     * @brief Method to set the app active status.
     * @param activeStatus : app active status..
     */
    public void setAppActiveStatus(int activeStatus) {
        mAppActiveStatus = activeStatus;
    }

    /**
     * @brief Method to get the current Driver Distraction State info for Driver distraction.
     * @param judgementType : Driver Distraction judgement type.
     * @return int : Driver Distraction State.
     */
    public int getJudgementState(int judgementType) {
        int judgementState = Constants.JudgmentState.NOT_RESTRICTED;
        if (judgementType == Constants.JudgmentType.TYPE_1) {
            judgementState = mJudgementStateType1;
        } else if (judgementType == Constants.JudgmentType.TYPE_4) {
            judgementState = mJudgementStateType4;
        } else {
            TraceLog.log(Log.INFO, TAG, "getJudgementState invalid judgementType");
        }
        return judgementState;
    }

    /**
     * @brief Method to set the current Driver Distraction State info for Driver distraction.
     * @param state : Driver Distraction state.
     * @param judgementType : Driver Distraction judgement type.
     */
    public void setJudgementState(int state, int judgementType) {
        if (judgementType == Constants.JudgmentType.TYPE_1) {
            mJudgementStateType1 = state;
        } else if (judgementType == Constants.JudgmentType.TYPE_4) {
            mJudgementStateType4 = state;
        } else {
            TraceLog.log(Log.INFO, TAG, "setJudgementState invalid judgementType");
        }
    }

    /**
     * @brief  Method to get Device Name.
     * @param  sourceType : source type.
     * @return String : string value of the device name.
     */
    public String getDeviceName(int sourceType) {
        TraceLog.entryLog();
        String deviceName = Constants.DEFAULT_DEVICE_NAME;
        VehicleConfig vehicleConfig = getVehicleConfig();
        boolean showSourceNameForApac = Constants.CONST_FALSE;
        if (vehicleConfig != null) {
            boolean isApacMarketArea = vehicleConfig.getMarketArea() == Constants.MarketArea.APAC;
            if (isApacMarketArea) {
                int connectedDeviceType = getConnectedDeviceType(sourceType);
                showSourceNameForApac = connectedDeviceType == Constants.DeviceType.MSC;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaHmiData getDeviceName vehicleConfig");
        }
        switch (sourceType) {
            case Constants.SourceType.USB1:
                if (showSourceNameForApac) {
                    deviceName = null;
                } else {
                    deviceName = mUsb1DeviceName;
                }
                break;
            case Constants.SourceType.USB2:
                if (showSourceNameForApac) {
                    deviceName = null;
                } else {
                    deviceName = mUsb2DeviceName;
                }
                break;
            case Constants.SourceType.BTA:
                deviceName = mBtDeviceName;
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Method to get service connected or not.
     * @return mIsServiceReady : true if connected to the service.
     */
    public boolean isServiceReady() {
        return mIsServiceReady;
    }

    /**
     * @brief Method to change service status data.
     * @param isServiceReady : changes status of service ready function.
     */
    public void setServiceReady(boolean isServiceReady) {
        mIsServiceReady = isServiceReady;
    }

    /**
     * @brief Method to get muteState
     * @return int : muteState
     */
    public int getMuteState() {
        return mMuteState;
    }

    /**
     * @brief Method to set muteState
     * @param muteState : parameter to be set
     */
    public void setMuteState(int muteState) {
        mMuteState = muteState;
    }

    /**
     * @brief Method to set application type.
     * @param applicationType : type of the application.
     */
    public void setApplicationType(int applicationType) {
        mApplicationType = applicationType;
    }

    /**
     * @brief Method to get application type.
     * @return int : application type.
     */
    public int getApplicationType() {
        return mApplicationType;
    }

    /**
     * @brief Method to get sxm All preset is active.
     * @return mSxmAllPresetActive : click from all preset or not.
     */
    public boolean isSxmAllPresetActive() {
        return mSxmAllPresetActive;
    }

    /**
     * @brief Method to set sxm All preset is active.
     * @param sxmAllPresetActive  : click from all preset or not.
     */
    public void setSxmAllPresetActive(boolean sxmAllPresetActive) {
        TraceLog.entryLog();
        mSxmAllPresetActive = sxmAllPresetActive;
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set the sxm screen name for sxm notification.
     * @param sxmNotificationScreen : Screen name.
     */
    public void setSxmNotificationScreen(String sxmNotificationScreen) {
        TraceLog.entryLog();
        mSxmPopupScreen = sxmNotificationScreen;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the sxm screen name for sxm notification.
     * @return String : Screen name.
     */
    public String getSxmNotificationScreen() {
        return  mSxmPopupScreen;
    }

    /**
     * @brief Method to check source is projection or not.
     * @param sourceType : type of the source.
     * @return true if source is projection else false.
     */
    public boolean isProjection(int sourceType) {
        TraceLog.entryLog();
        boolean isProjection = false;
        if (sourceType == Constants.SourceType.NONE) {
            SourceStateInfo stateInfo = getCurrentSourceStateData();
            if (stateInfo != null) {
                sourceType = stateInfo.getSourceType();
            }
        }
        int connectionStatus = getConnectionStatusData(sourceType);
        if ((sourceType == Constants.SourceType.USB1
                && mUsb1ProjectionType != Constants.ProjectionType.NONE)

                || (sourceType == Constants.SourceType.USB2
                && mUsb2ProjectionType != Constants.ProjectionType.NONE)

                || ((sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION)
                && connectionStatus == Constants.ConnectionStatus.CONNECTED)) {
            isProjection = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "isProjection invalid sourceType");
        }
        TraceLog.log(TAG, "WirelessProjection : " + mDedicatedProjectionType);
        TraceLog.log(TAG, "Usb1Projection : " + mUsb1ProjectionType);
        TraceLog.log(TAG, "Usb2Projection : " + mUsb2ProjectionType);
        TraceLog.exitLog();
        return isProjection;
    }

    /**
     * @brief Method to check whether the source is supported.
     * @param sourceType : source type
     * @return true if the source supports projection else false.
     */
    public boolean isProjectionSupportedSource(int sourceType) {
        TraceLog.entryLog();
        boolean isProjectionSource = sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION
                || sourceType == Constants.SourceType.USB1
                || sourceType == Constants.SourceType.USB2;
        TraceLog.log(TAG, "isProjectionSource : " + isProjectionSource);
        TraceLog.exitLog();
        return isProjectionSource;
    }

    /**
     * @brief Method to get current active projection type.
     * @return active projection type.
     */
    public int getActiveProjectionType() {
        int activeProjectionType = Constants.ProjectionType.NONE;
        if (mUsb1ProjectionType
                != Constants.ProjectionType.NONE) {
            activeProjectionType = mUsb1ProjectionType;
        } else  if (mUsb2ProjectionType
                != Constants.ProjectionType.NONE) {
            activeProjectionType = mUsb2ProjectionType;
        } else if (getConnectionStatusData(Constants.SourceType.CL_PROJECTION)
                == Constants.ConnectionStatus.CONNECTED) {
            activeProjectionType = Constants.ProjectionType.BAIDU_CARLIFE;
        } else if (getConnectionStatusData(Constants.SourceType.AA_PROJECTION)
                == Constants.ConnectionStatus.CONNECTED) {
            activeProjectionType = Constants.ProjectionType.ANDROID_AUTO;
        } else if (getConnectionStatusData(Constants.SourceType.CP_PROJECTION)
                == Constants.ConnectionStatus.CONNECTED) {
            activeProjectionType = Constants.ProjectionType.APPLE_CARPLAY;
        } else {
            TraceLog.log(Log.INFO, TAG, "getActiveProjectionType invalid projection type");
        }
        return activeProjectionType;
    }

    /**
     * @brief Method to set phone call activity.
     * @param isCallActive : is Call Active..
     */
    public void setPhoneCallActive(boolean isCallActive) {
        mIsPhoneCallActive = isCallActive;
    }

    /**
     * @brief  Method to get phone call activity.
     * @return boolean : returning if phone call active.
     */
    public boolean getPhoneCallActive() {
        return mIsPhoneCallActive;
    }

    /**
     * @brief Method to set announcement wait status.
     * @param isAnnouncementWait : announcement wait status
     */
    public void setAnnouncementWaitStatus(boolean isAnnouncementWait) {
        mIsAnnouncementWait = isAnnouncementWait;
    }

    /**
     * @brief  Method to get announcement wait status.
     * @return boolean : returning if announcement wait status.
     */
    public boolean getAnnouncementWaitStatus() {
        return mIsAnnouncementWait;
    }

    /**
     * @brief Method to get active sxm popup receipt number.
     * @return int : Receipt number.
     */
    public int getActivePopupReceiptNumber() {
        TraceLog.log(Log.INFO, TAG, "getActivePopupReceiptNumber" + mActivePopupReceiptNumber);
        return mActivePopupReceiptNumber;
    }

    /**
     * @brief Method to set active sxm popup receipt number.
     * @param activePopupReceiptNumber : Receipt number.
     */
    public void setActivePopupReceiptNumber(int activePopupReceiptNumber) {
        this.mActivePopupReceiptNumber = activePopupReceiptNumber;
        TraceLog.log(Log.INFO, TAG, "setActivePopupReceiptNumber" + mActivePopupReceiptNumber);

    }

    /**
     * Method to get sxm channel number.
     * @return long : sxm channel number.
     */
    public long getSxmChannelNumber() {
        return mSxmChannelNumber;
    }

    /**
     * @brief Method to set sxm channel number.
     * @param sxmChannelNumber : SXM Channel number.
     */
    public void setSxmChannelNumber(long sxmChannelNumber) {
        mSxmChannelNumber = sxmChannelNumber;
    }

    /**
     * @brief Method to set top activity.
     * @param topActivity : current top activity.
     */
    public void setTopActivity(int topActivity) {
        mTopActivity = topActivity;
    }

    /**
     * @brief  Method to get top activity.
     * @return int : returning if current top activity.
     */
    public int getTopActivity() {
        return mTopActivity;
    }

    /**
     * @brief  Method to get judgement type based on country code.
     * @return int : judgement type.
     */
    public int getJudgementType() {
        TraceLog.entryLog();
        if (getVehicleConfig() != null) {
            if (getVehicleConfig().getCountryCode() == MediaConstants.CountryCode.HONK_KONG) {
                mJudgementType = Constants.JudgmentType.TYPE_1;
            } else {
                mJudgementType = Constants.JudgmentType.TYPE_4;
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getJudgementType mVehicleConfig");
        }
        TraceLog.log(Log.INFO, TAG, "Judgement type :" + mJudgementType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_DRIVER_DISTRACTION_JUDGEMENT_TYPE, mJudgementType);
        TraceLog.exitLog();
        return mJudgementType;
    }

    /**
     * @brief  Method to get the favorite bar visible status
     * @return boolean : returning favorite bar visible status
     */
    public boolean getFavoriteBarVisibility() {
        return mFavoriteVisibility;
    }

    /**
     * @brief Method to set the favorite bar visible status
     * @param visibility : favorite bar visible status
     */
    public void setFavoriteBarVisibility(boolean visibility) {
        mFavoriteVisibility = visibility;
    }

    /**
     * @brief Method to set tab index.
     * @param index : current tab index.
     */
    public void setTabIndex(int index) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setTabIndex : " + index);
        mMultiPagerTabIndex = index;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get tab index.
     * @return int : returning if current tab index.
     */
    public int getTabIndex() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getTabIndex : " + mMultiPagerTabIndex);
        TraceLog.exitLog();
        return mMultiPagerTabIndex;
    }

    /**
     * @brief Method to set the source state of a device
     * @param sourceStateInfo : current source state info
     */
    public void setPreviousSourceStateData(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        synchronized (this) {
            if (sourceStateInfo != null) {
                mPreviousSourceInfo = sourceStateInfo;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the source state of a device
     * @return SourceStateInfo : current source state info
     */
    public SourceStateInfo getPreviousSourceStateData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPreviousSourceInfo;
    }

    /**
     * @brief Method to get the source state of a device
     */
    public void initializeSourceData() {
        TraceLog.entryLog();
        mPreviousSourceInfo = new SourceStateInfo(Constants.SourceType.NONE);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get emergency call status
     * @return int : Emmergency call status
     */
    public int getEmergencyCallStatus() {
        return mEmergencyCallStatus;
    }

    /**
     * @brief  Method to set emergency call status
     * @param emergencyCallStatus : Emmergency call status
     */
    public void setEmergencyCallStatus(int emergencyCallStatus) {
        this.mEmergencyCallStatus = emergencyCallStatus;
    }

    /**
     * @brief Method to get surround sound availability status based on source.
     * @return boolean : surround sound availability status based on source.
     */
    public boolean isSurroundSoundAvailable() {
        return mIsSurroundSoundAvailable;
    }

    /**
     * @brief  Method to set surround sound availability status based on source.
     * @param isSurroundSoundAvailable : surround sound availability status based on source.
     */
    public void setSurroundSoundAvailable(boolean isSurroundSoundAvailable) {
        this.mIsSurroundSoundAvailable = isSurroundSoundAvailable;
    }

    /**
     * @brief  Method to get dab presence status
     * @return  boolean : Get dab presence value
     */
    public boolean getDabPresence() {
        return mDabPresence;
    }

    /**
     * @brief  Method to set dab prsence status
     * @param  getDabPresence : set dab presence value
     */
    public void setDabPresence(boolean getDabPresence) {
        this.mDabPresence = getDabPresence;
    }

    /**
     * @brief  Method to know if current region supports Radio setup
     * @return boolean : Returns true if current region support Radio setup
     */
    public boolean getIsRadioSetupSupported() {
        int region = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketArea();
        mLogUtility.info(DabHmiLogIds.RADIO_SETUP_REGION, "HMI RadioSetup " + region);
        boolean status;
        if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                || region == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA
                || ((region == RadioConstants.Region.REGION_VENDOR_ROW) && (!getDabPresence()))
                || region == RadioConstants.Region.REGION_VENDOR_JAPAN
                || region == RadioConstants.Region.REGION_VENDOR_CHINA
                || region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA
                || region == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            status = false;
        } else {
            status = true;
        }
        return status;
    }

    /**
     * @brief Method to get the ipod A2dp connection status
     * @param sourceType : sourceType
     * @return int : connection status
     */
    public int getIpodA2dpConnectionStatus(int sourceType) {
        TraceLog.entryLog();
        int status = Constants.IpodA2DpConnectionStatus.DISCONNECTED;
        TraceLog.log(Log.INFO, TAG, "getA2dpStatus sourceType : " + sourceType);
        if (mIpodA2dpConnectionStatus != null && !mIpodA2dpConnectionStatus.isEmpty()
                && mIpodA2dpConnectionStatus.containsKey(sourceType)) {
            status = mIpodA2dpConnectionStatus.get(sourceType);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to set the ipod A2dp connection status
     * @param sourceType : sourceType
     * @param status : connection status
     */
    public void setIpodA2dpConnectionStatus(int sourceType, int status) {
        TraceLog.entryLog();
        mIpodA2dpConnectionStatus.put(sourceType, status);
        TraceLog.exitLog();
    }

    /**
     * Method to set the Linear tuner showing status
     * @param status : Visibility status
     */
    public void setLinearTunerShownStatus(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, status);
        mIsLinearShown = status;
    }

    /**
     * Method to get the Linear tuner showing status
     * @return boolean : Visibility status
     */
    public boolean getLinearTunerStatus() {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, mIsLinearShown);
        return mIsLinearShown;
    }
}