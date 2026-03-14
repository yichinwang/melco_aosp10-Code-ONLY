/**
 * @file        MediaSettingsManager.java
 * @brief       Media Settings Manager is common gateway between all
 *              media settings related functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PopupStatus.SHOW;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.util.Log;
import androidx.annotation.IntRange;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Media Settings Manager class contains the implementations for the different media
 *        settings related functionalities of various sources.
 */
public class MediaSettingsManager implements MediaAudioManager.IAudioManagerSettingsCallback  {

    /**
     * Timeout for handling the volume change progress state by user
     */
    private static final int VOLUME_CHANGE_PROGRESS_TIMEOUT = 1000;

    /**
     * Member variable for keeping browse list timeout in milliseconds
     */
    private static final int GROUP_VOLUME_DELAY = 250;

    /**
     * Member variable for keeping the instance of MediaSettingsManager
     */
    private static MediaSettingsManager sInstance;


    /**
     * Member variable for keeping the instance of PersonalAccountManager
     */
    private PersonalAccountManager mPersonalAccountManager = PersonalAccountManager.getInstance();

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    private VehicleFuncServiceManager mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();

    /**
     * Member variable for keeping the instance of SettingsNotifications
     */
    private SettingsNotifications mSettingsNotifications;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the mute state
     */
    private int mMuteState;

    /**
     * Member variable for keeping the instance of MediaSettingsHandler
     */
    private MediaSettingsHandler mMediaHandler;

    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<IMediaSettingsListener> mSettingsCallbackList =
            new RemoteCallbackList<>();

    /**
     * Member variable for keeping the singleton instance of MediaAudioManager
     */
    private MediaAudioManager mMediaAudioManager = MediaAudioManager.getInstance();

    /**
     * Member variable to store media settings value used in interface
     */
    private MediaSettingsValues mMediaSettingsValues = new MediaSettingsValues();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store last balance value
     */
    private int mLastBalanceValue;

    /**
     * Member variable to store last fade value
     */
    private int mLastFadeValue;

    /**
     * Member variable to store last bass value
     */
    private int mLastBassValue;

    /**
     * Member variable to store last mid value
     */
    private int mLastMidValue;

    /**
     * Member variable to store last treble value
     */
    private int mLastTrebleValue;

    /**
     * Member variable to store last aux value
     */
    private int mLastAuxValue;

    /**
     * Member variable to store last entertainment volume value
     */
    private int mLastEntertainmentVolumeValue;

    /**
     * Member variable to store last ringtone volume value
     */
    private int mLastRingtoneVolumeValue;

    /**
     * Member variable to store last navigation volume value
     */
    private int mLastNavigationVolumeValue;

    /**
     * Member variable to store last phone volume value
     */
    private int mLastPhoneVolumeValue;

    /**
     * Member variable to store last Vr volume value
     */
    private int mLastVrValue;

    /**
     * Member for keeping the instances of Timer for repeated balance change
     */
    private Timer mBalanceTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated fade change
     */
    private Timer mFadeTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated equalizer change for Bass
     */
    private Timer mEqualizerBassTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated equalizer change for Mid
     */
    private Timer mEqualizerMidTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated equalizer change for Treble
     */
    private Timer mEqualizerTrebleTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated aux change
     */
    private Timer mAuxOffsetTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated entertainment volume change
     */
    private Timer mEntertainmentVolumeTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated ringtone volume change
     */
    private Timer mRingtoneVolumeTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated navigation volume change
     */
    private Timer mNavigationVolumeTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated phone volume change
     */
    private Timer mPhoneVolumeTimer = null;

    /**
     * Member for keeping the instances of Timer for repeated vr volume change
     */
    private Timer mVrVolumeTimer = null;

    /**
     * Handler object for UI volume change request handling
     */
    private Handler mUiVolumeChangeHandler = new Handler();

    /**
     * Variable to keep the state of volume change request through UI
     */
    private boolean mUiVolumeChangeProgress;

    /**
     * Variable to lock hardkey object and it's functionality.
     */
    private final Object mHardKeyObjectLock = new Object();

    /**
     * Variable to keep the audio settings status
     */
    private AudioModeManager.AudioSettings mAudioSettings;

    /**
     * Variable to keep the volume request id
     */
    private int mVolumeRequestId = INVALID_VALUE;

    /**
     * Runnable object for UI volume change request action
     */
    private Runnable mUiVolumeChangeAction = new Runnable() {
        @Override
        public void run() {
            mUiVolumeChangeProgress = false;
        }
    };

    /**
     * Variable to store the registered status of volume listeners.
     */
    private boolean mIsRegisterVolumeListener = false;

    /**
     * Variable to store the surround sound change.
     */
    private boolean mIsSurroundSoundAvailable = false;

    /**
     * Member variable for keeping volume  callback listeners
     */
    private AudioModeManager.OnVolumeStateListener mVolumeStateListener = new AudioModeManager.OnVolumeStateListener() {
        /**
         * @brief Method to notify volume
         * @param volumeGroup : volume group
         * @param volumeLevel : volume level
         * @param changedByUser : user change
         */
        @Override
        public void onVolumeStateChanged(int volumeGroup, int volumeLevel, boolean changedByUser) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "OnVolumeStateListener volumeGroup : " + volumeGroup);
            TraceLog.log(Log.INFO, TAG, "OnVolumeStateListener volumeLevel : " + volumeLevel);
            TraceLog.log(Log.INFO, TAG, "OnVolumeStateListener changedByUser : " + changedByUser);
            if (!mUiVolumeChangeProgress) {
                mVolumeRequestId = Constants.VolumeRequest.REQ_KNOB_VOL_CHANGE;
                MediaServiceManager.getMediaServiceManager().sendBroadcastToHmi(null);
                MediaServiceManager.getMediaServiceManager().notifyVolumeChange(volumeGroup, volumeLevel);
            }
            int[] lastVolumeValues = getLastVolumes();
            if (lastVolumeValues != null && volumeGroup < lastVolumeValues.length) {
                lastVolumeValues[volumeGroup] = volumeLevel;
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager onVolumeStateChanged lastVolumeValues");
            }
            VolumeData volumeData = new VolumeData(volumeGroup, lastVolumeValues, mVolumeRequestId);
            onRequestChangeVolumeSetting(volumeGroup, volumeLevel, volumeData);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_DET,
                    new Integer[]{volumeGroup, volumeLevel});
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_DATA, volumeData.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_CHANGE_BY_USR, changedByUser);
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping mute state  callback listeners
     */
    private AudioModeManager.OnEntertainmentMuteStateListener mMuteStateListener =
            new AudioModeManager.OnEntertainmentMuteStateListener() {
        /**
         * @brief Method to notify mute state change
         * @param state : mute state
         */
        @Override
        public void onEntertainmentMuteStateChanged(int state) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "mute state onEntertainmentMuteStateChanged: " + state);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_ENTRTMNT_MUTE_STATE_CHNGD, state);
            MediaServiceManager mediaServiceManager = MediaServiceManager.getMediaServiceManager();
            if (mediaServiceManager != null && mMuteState != state) {
                mMuteState = state;
                synchronized (mHardKeyObjectLock) {
                    mediaServiceManager.handleMute(mMuteState);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping audio setting callback
     */
    private AudioModeManager.Callback<AudioModeManager.AudioSettings> mAudioSettingsCallback =
            new AudioModeManager.Callback<AudioModeManager.AudioSettings>() {
        /**
         * @brief Response listener from AudioModeManager
         * @param throwable : throwable
         * @param audioSettings : audio setting
         */
        @Override
        public void onResponse(Throwable throwable, AudioModeManager.AudioSettings audioSettings) {
            TraceLog.entryLog();
            if (audioSettings != null) {
                mAudioSettings = audioSettings;
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_SPEED_ADJ_VOLUME absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_BALANCE absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_FADE absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_EQ_BASS absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_EQ_MID absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_EQ_TREBLE absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_AUX_VOL_OFFSET absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_SURROUND_SOUND_ENABLED absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED));
                TraceLog.log(Log.INFO, TAG, "AUDIO_SETTING_LOUDNESS_ENABLED absent status : "
                        + audioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED));
                if (getMediaSettingsValues() != null) {
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                                mAudioSettings.balance);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_FADE,
                                mAudioSettings.fade);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_BASS,
                                mAudioSettings.equalizerBass);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_MID,
                                mAudioSettings.equalizerMid);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_TREBLE,
                                mAudioSettings.equalizerTreble);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME,
                                mAudioSettings.speedAdjustedVolumeLevel);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET,
                                mAudioSettings.auxVolumeOffset);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED,
                                mAudioSettings.loudnessEnabled);
                    }
                    if (!mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED)) {
                        onRequestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED,
                                mAudioSettings.surroundSoundEnabled);
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager onResponse audioSettings");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping audio setting callback
     */
    private AudioModeManager.Callback<AudioModeManager.VolumeInfo> mAudioVolumeInfoCallback
            = new AudioModeManager.Callback<AudioModeManager.VolumeInfo>() {

                @Override
                public void onResponse(Throwable throwable, AudioModeManager.VolumeInfo volumeInfo) {
                    TraceLog.entryLog();
                    if (volumeInfo != null) {
                        TraceLog.log(Log.INFO, TAG, "VolumeGroup: " + volumeInfo.currentVolumeGroup
                                + "VolumeLevelSize" + volumeInfo.volume.length + "mVolumeRequestId" + mVolumeRequestId);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_GROUP,
                                volumeInfo.currentVolumeGroup);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_VOLUME_SIZE,
                                volumeInfo.volume.length);
                        mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_VOLUME_REQUESTED_ID,
                                mVolumeRequestId);
                        if (mSettingsNotifications != null) {
                            int[] volumes = {
                                    volumeInfo.volume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT],
                                    volumeInfo.volume[AudioModeManager.VOLUME_GROUP_NAVIGATION],
                                    volumeInfo.volume[AudioModeManager.VOLUME_GROUP_PHONE],
                                    volumeInfo.volume[AudioModeManager.VOLUME_GROUP_VR],
                                    volumeInfo.volume[AudioModeManager.VOLUME_GROUP_RINGTONE],
                            };
                            if (MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
                                mLastEntertainmentVolumeValue = volumeInfo
                                        .volume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT];
                            }
                            VolumeData volumeData = new VolumeData(volumeInfo.currentVolumeGroup, volumes,
                                    mVolumeRequestId);
                            mSettingsNotifications.notifyAllVolumeData(volumeData);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_VOLUME_DATA, volumeData.toString());
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "VolumeInfo is null");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_INFO_NULL);
                    }
                    TraceLog.exitLog();
                }
            };

    /**
     * @brief Audio settings change callback for changing data.
     */
    private final AudioModeManager.Callback<Integer> mSurroundSettingsCallback = (throwable, audioSettings) -> {
        TraceLog.entryLog();
        if (audioSettings != null) {
            TraceLog.log(Log.WARN, TAG, "mSurroundSettingsCallback audioSettings "
                    + audioSettings);
            boolean isSurroundSoundAvailable = audioSettings == AudioModeManager.SURROUND_AVAILABLE_TRUE;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_SURROUND_AVAILABLE_STATUS, isSurroundSoundAvailable);
            if (isSurroundSoundAvailable != mIsSurroundSoundAvailable) {
                mIsSurroundSoundAvailable = isSurroundSoundAvailable;
                if (mSettingsNotifications != null) {
                    MediaSettingsValues mediaSettingsValues = getMediaSettingsValues();
                    mediaSettingsValues.setSurroundSoundAvailableValue(mIsSurroundSoundAvailable);
                    mSettingsNotifications.onSurroundSoundAvailabilityChange(mIsSurroundSoundAvailable);
                }
            }
        }
        TraceLog.exitLog();
    };


    /**
     * @brief private constructor for initialization.
     */
    private MediaSettingsManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mMuteState = AudioModeManager.MUTE_OFF;
        mMediaHandler = new MediaSettingsHandler(this);
        mSettingsNotifications = new SettingsNotifications(mMediaHandler);
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized MediaSettingsManager getMediaSettingsManager() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaSettingsManager();
        }
        TraceLog.exitLog();
        return  sInstance;
    }

    /**
     * @brief Initialize the class during start up
     * @param context : Application context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_STNGS_MGR_INIT, mIsRegisterVolumeListener);
        mVehicleFuncServiceManager.initVfSettings();
        mPersonalAccountManager.initSettings();
        mMediaAudioManager.requestSurroundSoundAvailableListener(mSurroundSettingsCallback);
        if (!mIsRegisterVolumeListener) {
            mMediaAudioManager.registerVolumeChangeLister(mVolumeStateListener);
            mMediaAudioManager.registerMuteStateChangeListener(mMuteStateListener);
            mMediaAudioManager.registerOnAudioSourceStateListener();
            mIsRegisterVolumeListener = true;
        }
        mMediaAudioManager.requestAudioSetting(mAudioSettingsCallback);
        mMediaAudioManager.requestVolume((throwable, volumeInfo) -> {
            if (volumeInfo != null) {
                mPersonalAccountManager.setVolumeAdjustmentFeatures(
                        AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                        volumeInfo.volume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                mPersonalAccountManager.setVolumeAdjustmentFeatures(
                        AudioModeManager.VOLUME_GROUP_NAVIGATION,
                        volumeInfo.volume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                mPersonalAccountManager.setVolumeAdjustmentFeatures(
                        AudioModeManager.VOLUME_GROUP_PHONE,
                        volumeInfo.volume[AudioModeManager.VOLUME_GROUP_PHONE]);
                mPersonalAccountManager.setVolumeAdjustmentFeatures(
                        AudioModeManager.VOLUME_GROUP_VR,
                        volumeInfo.volume[AudioModeManager.VOLUME_GROUP_VR]);
                mPersonalAccountManager.setVolumeAdjustmentFeatures(
                        AudioModeManager.VOLUME_GROUP_RINGTONE,
                        volumeInfo.volume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize AMM audio settings
     */
    public void initAudioSettings() {
        TraceLog.entryLog();
        MediaSettingsValues mediaSettingsValues = getMediaSettingsValues();
        if (mediaSettingsValues != null) {
            initVolume();
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                    mediaSettingsValues.getBalance(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_FADE,
                    mediaSettingsValues.getFade(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_BASS,
                    mediaSettingsValues.getBass(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_MID,
                    mediaSettingsValues.getMiddle(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_TREBLE,
                    mediaSettingsValues.getTreble(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME,
                    mediaSettingsValues.getSpeedAdjVol(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET,
                    mediaSettingsValues.getAuxVolume(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED,
                    mediaSettingsValues.getLoudness(), this);
            mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED,
                    mediaSettingsValues.getSurroundSound(), this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Register the client objects to notify settings related events from player
     * @param hmiAidlObj : HMI AIDL object
     */
    public void registerSettingsSyncConnection(IMediaSettingsListener hmiAidlObj) {
        TraceLog.entryLog();
        mSettingsCallbackList.register(hmiAidlObj);
        TraceLog.exitLog();
    }

    /**
     * @brief Unregister the registered client objects to notify settings related events from player
     * @param hmiAidlObj : HMI AIDL object
     */
    public void unRegisterSettingsSyncConnection(IMediaSettingsListener hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mSettingsCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.INFO, TAG, "AIDL param is not null");
        } else {
            mSettingsCallbackList.kill();
            TraceLog.log(Log.INFO, TAG, "AIDL param is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaSettingsManager unRegisterSettingsSyncConnection hmiAidlObj");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    protected int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mSettingsCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    protected void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mSettingsCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns HMI callback list
     * @return RemoteCallbackList callback list of AIDL subscribers
     */
    protected RemoteCallbackList<IMediaSettingsListener> getCallbackList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsCallbackList;
    }

    /**
     * @brief Method to get media settings values.
     * @return MediaSettingsValues : Media settings values
     */
    public MediaSettingsValues getCurrentSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaSettingsValues();
    }

    /**
     * @brief Gets balance and fade values from DB
     * @return BalanceFadeValues : The balance and fade values obtained from DB
     */
    public BalanceFadeValues getBalanceFadeValues() {
        TraceLog.entryLog();
        MediaSettingsValues mediaSettingsValues = getMediaSettingsValues();
        int balance = mediaSettingsValues.getBalance();
        int fade = mediaSettingsValues.getFade();
        float balancePixelPosition = mediaSettingsValues.getBalancePixelPosition();
        float fadePixelPosition = mediaSettingsValues.getFadePixelPosition();
        BalanceFadeValues balanceFadeValues = new BalanceFadeValues(INVALID_VALUE, balance, fade,
                balancePixelPosition, fadePixelPosition);
        TraceLog.exitLog();
        return balanceFadeValues;
    }

    /**
     * @brief Sets balance and fade settings to Personal Account
     * @param balanceFadeValues : The balance and fade values to be set
     */
    public void setBalanceFadeValues(BalanceFadeValues balanceFadeValues) {
        TraceLog.entryLog();
        if (balanceFadeValues != null) {
            setBalanceValues(balanceFadeValues.getBalance());
            setFadeValues(balanceFadeValues.getFade());
            setBalancePixelPosition(balanceFadeValues.getBalancePixelPosition());
            setFadePixelPosition(balanceFadeValues.getFadePixelPosition());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Obtained BalanceFadeValues corrupted");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set balance settings to Personal Account
     * @param balanceValue : The balance value to be set
     */
    public void setBalanceValues(int balanceValue) {
        TraceLog.entryLog();
        synchronized (this) {
            TraceLog.log(Log.INFO, TAG, "balanceValue : " + balanceValue);
            if (mMediaSettingsValues.getBalance() != balanceValue) {
                if (mBalanceTimer == null) {
                    requestBalanceValue(balanceValue);
                    TraceLog.log(Log.INFO, TAG, "Balance Timer started...");
                    mBalanceTimer = new Timer();
                    TimerTask balanceTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Balance Timer timeout...");
                            if (mLastBalanceValue != mMediaSettingsValues.getBalance()) {
                                requestBalanceValue(mLastBalanceValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in balance value");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_BAL_NO_CHANGE);
                            }
                            mBalanceTimer = null;
                        }
                    };
                    mBalanceTimer.schedule(balanceTimerTask, Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Balance Timer already started");
                }
                mLastBalanceValue = balanceValue;
                TraceLog.log(Log.INFO, TAG, "mLastBalanceValue : " + mLastBalanceValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "No change in balance value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_BAL_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set fade settings to Personal Account
     * @param fadeValue : The fade value to be set
     */
    public void setFadeValues(int fadeValue) {
        TraceLog.entryLog();
        synchronized (this) {
            TraceLog.log(Log.INFO, TAG, "fadeValue : " + fadeValue);
            if (mMediaSettingsValues.getFade() != fadeValue) {
                if (mFadeTimer == null) {
                    requestFadeValue(fadeValue);
                    TraceLog.log(Log.INFO, TAG, "Fade Timer started...");
                    mFadeTimer = new Timer();
                    TimerTask fadeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Fade Timer timeout...");
                            if (mLastFadeValue != mMediaSettingsValues.getFade()) {
                                requestFadeValue(mLastFadeValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in fade value");
                            }
                            mFadeTimer = null;
                        }
                    };
                    mFadeTimer.schedule(fadeTimerTask, Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fade Timer already started");
                }
                mLastFadeValue = fadeValue;
                TraceLog.log(Log.INFO, TAG, "mLastFadeValue : " + mLastFadeValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "No change in fade value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_FADE_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set balance pixel position.
     * @param balancePixelPosition : balance pixel position
     */
    public void setBalancePixelPosition(float balancePixelPosition) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setBalancePixelPosition(balancePixelPosition);
        TraceLog.log(Log.INFO, TAG, "setBalancePixelPosition result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_BAL_PIXEL_FROM_HMI, result);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set fade pixel position.
     * @param fadePixelPosition : fade pixel position
     */
    public void setFadePixelPosition(float fadePixelPosition) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setFadePixelPosition(fadePixelPosition);
        TraceLog.log(Log.INFO, TAG, "setFadePixelPosition result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_FADE_PIXEL_FROM_HMI, result);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto play settings.
     * @param autoPlay : Auto play status
     */
    public void setAutoPlaySettings(@IntRange(from = Constants.AutoPlayStatus.AUTO_PLAY_OFF,
            to = Constants.AutoPlayStatus.AUTO_PLAY_ON) int autoPlay) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setAutoPlay(autoPlay);
        TraceLog.log(Log.INFO, TAG, "setAutoPlaySettings result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_AUTO_PLAY_FROM_HMI, result);
        mSettingsNotifications.notifyAutoPlayStatus(autoPlay);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get auto play status
     * @return int : Auto play status
     */
    public int getAutoPlaySettings() {
        TraceLog.entryLog();
        int autoPlayStatus = getMediaSettingsValues().getAutoPlay();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_AUTO_PLAY_STATUS, autoPlayStatus);
        TraceLog.exitLog();
        return autoPlayStatus;
    }

    /**
     * @brief Method to set Radio Off WithDoor Status.
     * @param status : Radio off status
     */
    public void setRadioOffWithDoorSettings(@IntRange(from = Constants.RadioOffWithDoorStatus
            .RADIO_OFF_WITH_DOOR_OFF, to = Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON) int status) {
        TraceLog.entryLog();
        mVehicleFuncServiceManager.setRadioOffWithDoorSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to gets the Radio Off With DoorStatus.
     * @return int : Radio Off with door status
     */
    public int getRadioOffWithDoorSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mVehicleFuncServiceManager.getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method to notify Radio Off With Door Status from Vf service
     * @param radioOffWithDoorSettings : Radio off with door status
     */
    public void notifyRadioOffWithDoorSettings(int radioOffWithDoorSettings) {
        TraceLog.entryLog();
        mSettingsNotifications.notifyRadioOffWithDoorStatus(radioOffWithDoorSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings.
     * @param status : Radio Auto play status
     */
    public void setAutoOnRadioSettings(@IntRange(from = Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
            to = Constants.AutoRadioStatus.AUTO_RADIO_ON) int status) {
        TraceLog.entryLog();
        mVehicleFuncServiceManager.setAutoOnRadioSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to gets the auto radio settings status.
     * @return int : Radio Auto play status
     */
    public int getAutoOnRadioSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mVehicleFuncServiceManager.getAutoOnRadioSettings();
    }

    /**
     * @brief Method to notify auto radio settings from Vf service
     * @param autoOnRadioSettings : Auto on Radio status
     */
    public void notifyAutoRadioOnSettings(int autoOnRadioSettings) {
        TraceLog.entryLog();
        mSettingsNotifications.notifyAutoOnRadioStatus(autoOnRadioSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set loudness settings.
     * @param loudnessValue : Loudness Settings
     */
    public void setLoudnessSettings(@IntRange(from = Constants.LoudnessStatus.LOUDNESS_SETTING_OFF,
            to = Constants.LoudnessStatus.LOUDNESS_SETTING_ON) int loudnessValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastLoudnessValue(loudnessValue);
        TraceLog.log(Log.INFO, TAG, "setLoudnessSettings result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_LOUD_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager
                .AUDIO_SETTING_LOUDNESS_ENABLED, loudnessValue, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get loudness settings.
     * @return int : Loudness settings
     */
    public int getLoudnessSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaSettingsValues().getLoudness();
    }

    /**
     * @brief Method to get volume adjustment features.
     * @param volumeGroup : volume adjustment kind.
     * @return int : volume adjustment value.
     */
    public int getVolumeAdjustmentFeatures(int volumeGroup) {
        TraceLog.log(Log.INFO, TAG, "getVolumeAdjustmentFeatures volumeGroup : " + volumeGroup);
        int volumeValue = INVALID_VALUE;
        switch (volumeGroup) {
            case AudioModeManager.VOLUME_GROUP_ENTERTAINMENT :
                volumeValue = getMediaSettingsValues().getVolumeAdjustmentEntertainment();
                break;
            case AudioModeManager.VOLUME_GROUP_PHONE :
                volumeValue = getMediaSettingsValues().getVolumeAdjustmentPhone();
                break;
            case AudioModeManager.VOLUME_GROUP_NAVIGATION :
                volumeValue = getMediaSettingsValues().getVolumeAdjustmentNavigation();
                break;
            case AudioModeManager.VOLUME_GROUP_VR :
                volumeValue = getMediaSettingsValues().getVolumeAdjustmentVoiceRecognition();
                break;
            case AudioModeManager.VOLUME_GROUP_RINGTONE :
                volumeValue = getMediaSettingsValues().getVolumeAdjustmentRingtone();
                break;
            default :
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_GET_VOL_ADJ_FEATURES_INVALD_VOL_GRP);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "volumeValue : " + volumeValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_GET_VOL_ADJ_FEATURES_VOL_GRP_AND_VALUE,
                new Integer[]{volumeGroup, volumeValue});
        return volumeValue;
    }

    /**
     * @brief Method to set volume adjustment value.
     * @param volumeGroup : volume adjustment kind.
     * @param value       : volume adjustment value.
     */
    public void setVolumeAdjustmentValue(@IntRange(from = AudioModeManager
            .VOLUME_GROUP_ENTERTAINMENT,
            to = AudioModeManager.VOLUME_GROUP_RINGTONE) int volumeGroup, int value) {
        TraceLog.entryLog();
        mUiVolumeChangeProgress = true;
        mMediaAudioManager.setChangeVolumeSetting(volumeGroup, value);
        mUiVolumeChangeHandler.removeCallbacks(mUiVolumeChangeAction);
        mUiVolumeChangeHandler.postDelayed(mUiVolumeChangeAction, VOLUME_CHANGE_PROGRESS_TIMEOUT);
        mPersonalAccountManager.setVolumeAdjustmentFeatures(volumeGroup, value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set surround sound status.
     * @param status : Surround status
     */
    public void setSurroundSoundSettings(@IntRange(from = Constants.SurroundStatus.NOT_AVAILABLE,
            to = Constants.SurroundStatus.AVAILABLE) int status) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setSurroundSound(status);
        TraceLog.log(Log.INFO, TAG, "setSurroundSoundSettings result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_SUR_SOUND_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager
                .AUDIO_SETTING_SURROUND_SOUND_ENABLED, status, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get surround sound status.
     * @return int : Surround status
     */
    public int getSurroundSoundSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaSettingsValues().getSurroundSound();
    }

    /**
     * @brief Method to set speed adjusted volume.
     * @param volume : speed adjusted volume
     */
    public void setSpeedAdjustedVolumeSettings(@IntRange(from = Constants.SpeedAdjustedVol
            .SPEED_ADJUSTED_VOL_OFF,
            to = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE) int volume) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setSpeedAdjustedVolume(volume);
        TraceLog.log(Log.INFO, TAG, "setSpeedAdjustedVolumeSettings result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_SPEED_ADJ_VOL_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager
                .AUDIO_SETTING_SPEED_ADJ_VOLUME, volume, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get speed adjusted volume.
     * @return int : Speed adjusted volume
     */
    public int getSpeedAdjustedVolumeSettings() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaSettingsValues().getSpeedAdjVol();
    }

    /**
     * @brief Method to set equalizer bass value
     * @param level : Includes key event and equalizer value
     */
    public void setEqualizerBass(SoundSettingAdjust level) {
        TraceLog.entryLog();
        synchronized (this) {
            if (level != null) {
                TraceLog.log(Log.INFO, TAG, "Bass level : " + level.getValue());
                if (mEqualizerBassTimer == null) {
                    requestBassValue(level.getValue());
                    TraceLog.log(Log.INFO, TAG, "Bass Timer started...");
                    mEqualizerBassTimer = new Timer();
                    TimerTask equalizerBassTimerTask = new TimerTask() {
                        /**
                         * @brief Method will execute after 250ms
                         */
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Bass Timer timeout...");
                            int lastUpdatedValue = getMediaSettingsManager().getMediaSettingsValues().getBass();
                            TraceLog.log(Log.INFO, TAG, "setEqualizerBass lastUpdatedValue : " + lastUpdatedValue);
                            TraceLog.log(Log.INFO, TAG, "mLastBassValue : " + mLastBassValue);
                            if (mLastBassValue != lastUpdatedValue) {
                                requestBassValue(mLastBassValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "setEqualizerBass "
                                        + "Last requested value and new value are same...");
                            }
                            mEqualizerBassTimer = null;
                        }
                    };
                    mEqualizerBassTimer.schedule(equalizerBassTimerTask,
                            Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Bass Timer already started");
                }
                mLastBassValue = level.getValue();
                TraceLog.log(Log.INFO, TAG, "mLastBassValue : " + mLastBassValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager setEqualizerBass SoundSettingAdjust");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer middle value
     * @param level : Includes key event and equalizer value
     */
    public void setEqualizerMiddle(SoundSettingAdjust level) {
        TraceLog.entryLog();
        synchronized (this) {
            if (level != null) {
                TraceLog.log(Log.INFO, TAG, "Middle level : " + level.getValue());
                if (mEqualizerMidTimer == null) {
                    requestMidValue(level.getValue());
                    TraceLog.log(Log.INFO, TAG, "Middle Timer started...");
                    mEqualizerMidTimer = new Timer();
                    TimerTask equalizerMidTimerTask = new TimerTask() {
                        /**
                         * @brief Method will execute after 250ms
                         */
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Middle Timer timeout...");
                            int lastUpdatedValue = getMediaSettingsManager().getMediaSettingsValues().getMiddle();
                            TraceLog.log(Log.INFO, TAG, "setEqualizerMiddle lastUpdatedValue : " + lastUpdatedValue);
                            TraceLog.log(Log.INFO, TAG, "mLastMidValue : " + mLastMidValue);
                            if (mLastMidValue != lastUpdatedValue) {
                                requestMidValue(mLastMidValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "setEqualizerMiddle"
                                        + " Last requested value and new value are same...");
                            }
                            mEqualizerMidTimer = null;
                        }
                    };
                    mEqualizerMidTimer.schedule(equalizerMidTimerTask,
                            Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Middle Timer already started");
                }
                mLastMidValue = level.getValue();
                TraceLog.log(Log.INFO, TAG, "mLastMidValue : " + mLastMidValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager setEqualizerMiddle SoundSettingAdjust");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer treble value
     * @param level : Includes key event and equalizer value
     */
    public void setEqualizerTreble(SoundSettingAdjust level) {
        TraceLog.entryLog();
        synchronized (this) {
            if (level != null) {
                TraceLog.log(Log.INFO, TAG, "Treble level : " + level.getValue());
                if (mEqualizerTrebleTimer == null) {
                    requestTrebleValue(level.getValue());
                    TraceLog.log(Log.INFO, TAG, "Treble Timer started...");
                    mEqualizerTrebleTimer = new Timer();
                    TimerTask equalizerTrebleTimerTask = new TimerTask() {
                        /**
                         * @brief Method will execute after 250ms
                         */
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Treble Timer timeout...");
                            int lastUpdatedValue = getMediaSettingsManager().getMediaSettingsValues().getTreble();
                            TraceLog.log(Log.INFO, TAG, "setEqualizerTreble lastUpdatedValue : " + lastUpdatedValue);
                            TraceLog.log(Log.INFO, TAG, "mLastTrebleValue : " + mLastTrebleValue);
                            if (mLastTrebleValue != lastUpdatedValue) {
                                requestTrebleValue(mLastTrebleValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "setEqualizerTreble "
                                        + "Last requested value and new value are same...");
                            }
                            mEqualizerTrebleTimer = null;
                        }
                    };
                    mEqualizerTrebleTimer.schedule(equalizerTrebleTimerTask,
                            Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Treble Timer already started");
                }
                mLastTrebleValue = level.getValue();
                TraceLog.log(Log.INFO, TAG, "mLastTrebleValue : " + mLastTrebleValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager setEqualizerTreble SoundSettingAdjust");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Aux volume offset value
     * @param auxVolOffset : Includes key event and aux volume offset value
     */
    public void setAuxVolumeOffset(SoundSettingAdjust auxVolOffset) {
        TraceLog.entryLog();
        synchronized (this) {
            if (auxVolOffset != null) {
                TraceLog.log(Log.INFO, TAG, "Aux value : " + auxVolOffset.getValue());
                if (mAuxOffsetTimer == null) {
                    requestAuxValue(auxVolOffset.getValue());
                    TraceLog.log(Log.INFO, TAG, "Aux Timer started...");
                    mAuxOffsetTimer = new Timer();
                    TimerTask auxOffsetTimerTask = new TimerTask() {
                        /**
                         * @brief Method will execute after 250ms
                         */
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Aux Timer timeout...");
                            int lastUpdatedValue = getMediaSettingsManager().getMediaSettingsValues().getAuxVolume();
                            TraceLog.log(Log.INFO, TAG, "setAuxVolumeOffset lastUpdatedValue : " + lastUpdatedValue);
                            TraceLog.log(Log.INFO, TAG, "mLastAuxValue : " + mLastAuxValue);
                            if (mLastAuxValue != lastUpdatedValue) {
                                requestAuxValue(mLastAuxValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "setAuxVolumeOffset"
                                        + " Last requested value and new value are same...");
                            }
                            mAuxOffsetTimer = null;
                        }
                    };
                    mAuxOffsetTimer.schedule(auxOffsetTimerTask,
                            Constants.REQUEST_AMM_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Aux Timer already started");
                }
                mLastAuxValue = auxVolOffset.getValue();
                TraceLog.log(Log.INFO, TAG, "mLastAuxValue : " + mLastAuxValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaSettingsManager setAuxVolumeOffset SoundSettingAdjust");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Aux volume offset value
     * @return int : Aux volume offset value
     */
    public int getAuxVolumeOffset() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaSettingsValues().getAuxVolume();
    }

    /**
     * @brief Method to get mute state value
     * @return int : mute state value
     */
    public int getMuteState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMuteState;
    }

    /**
     * @brief Method to get settings list
     * @return HashMap : setting list status
     */
    public HashMap getSettingsPresence() {
        TraceLog.entryLog();
        HashMap list = new HashMap();
        boolean isBalanceFadeAbsent = true;
        boolean isEqualizerAbsent = true;
        boolean isBalanceAbsent = true;
        boolean isFadeAbsent = true;
        boolean isSurSoundAbsent = true;
        boolean isSpeedVolAbsent = true;
        boolean isAuxOffsetAbsent = true;
        boolean isLoudnessAbsent = true;

        if (mAudioSettings != null) {
            isBalanceFadeAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE)
                    && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE);

            isEqualizerAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS)
                    && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID)
                    && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE);

            isBalanceAbsent =  mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE);

            isFadeAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE);

            isSurSoundAbsent = mAudioSettings.isSettingAbsent(AudioModeManager
                    .AUDIO_SETTING_SURROUND_SOUND_ENABLED);

            isSpeedVolAbsent = mAudioSettings.isSettingAbsent(AudioModeManager
                    .AUDIO_SETTING_SPEED_ADJ_VOLUME);

            isAuxOffsetAbsent = mAudioSettings.isSettingAbsent(AudioModeManager
                    .AUDIO_SETTING_AUX_VOL_OFFSET);

            isLoudnessAbsent = mAudioSettings.isSettingAbsent(AudioModeManager
                    .AUDIO_SETTING_LOUDNESS_ENABLED);

        }
        list.put(Constants.SettingsId.BALANCE_AND_FADE, isBalanceFadeAbsent);
        list.put(Constants.SettingsId.EQUALIZER, isEqualizerAbsent);
        list.put(Constants.SettingsId.BALANCE, isBalanceAbsent);
        list.put(Constants.SettingsId.FADE, isFadeAbsent);
        list.put(Constants.SettingsId.SURROUND_SOUND, isSurSoundAbsent);
        list.put(Constants.SettingsId.SPEED_ADJUSTED_VOL, isSpeedVolAbsent);
        list.put(Constants.SettingsId.AUX_VOLUME_OFFSET, isAuxOffsetAbsent);
        list.put(Constants.SettingsId.LOUDNESS, isLoudnessAbsent);
        TraceLog.exitLog();
        return  list;
    }

    /**
     * @brief Method to get audio setting pesent/absent status
     * @param setting : setting item
     * @return boolean : audio setting pesent/absent status
     */
    public boolean isSettingAbsent(int setting) {
        TraceLog.entryLog();
        boolean isAbsent = true;
        if (mAudioSettings != null) {
            switch (setting) {
                case Constants.SettingsId.BALANCE_AND_FADE:
                    isAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE)
                            && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE);
                    break;
                case Constants.SettingsId.BALANCE:
                    isAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_BALANCE);
                    break;
                case Constants.SettingsId.FADE:
                    isAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_FADE);
                    break;
                case Constants.SettingsId.SURROUND_SOUND:
                    isAbsent = mAudioSettings.isSettingAbsent(
                            AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED);
                    break;
                case Constants.SettingsId.SPEED_ADJUSTED_VOL:
                    isAbsent = mAudioSettings.isSettingAbsent(
                            AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME);
                    break;
                case Constants.SettingsId.EQUALIZER:
                    isAbsent = mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_BASS)
                            && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_MID)
                            && mAudioSettings.isSettingAbsent(AudioModeManager.AUDIO_SETTING_EQ_TREBLE);
                    break;
                case Constants.SettingsId.AUX_VOLUME_OFFSET:
                    isAbsent = mAudioSettings.isSettingAbsent(
                            AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET);
                    break;
                case Constants.SettingsId.LOUDNESS:
                    isAbsent = mAudioSettings.isSettingAbsent(
                            AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED);
                    break;
                case Constants.SettingsId.AUTO_ON_RADIO:
                case Constants.SettingsId.RADIO_OFF_WITH_DOOR:
                    VehicleConfig vehicleConfig = MediaConfigManager.getInstance().getVehicleConfiguration();
                    if (vehicleConfig != null) {
                        int canArchitectureStatus = vehicleConfig.getPNetArchStatus();
                        if (canArchitectureStatus != Constants.INVALID_VALUE) {
                            isAbsent = canArchitectureStatus == Constants.ICanArchitecture.P_NET;
                        } else {
                            TraceLog.log(Log.WARN, TAG, " CAN Architecture received as INVALID ");
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "isSettingAbsent : vehicleConfig object is null");
                    }
                    break;
                default:
                    break;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaSettingsManager isSettingAbsent mAudioSettings");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_IS_SETTING_ABSENT, isAbsent);
        TraceLog.exitLog();
        return isAbsent;
    }

    /**
     * @brief Method to set mute state value
     * @param state : mute state value
     */
    public void setMuteState(int state) {
        TraceLog.entryLog();
        if (getMuteState() != state) {
            mMediaAudioManager.requestChangeMuteState(state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return the current values of bass,mid and treble
     * @return EqualizerValues : Values of Equalizer which includes bass,mid and treble
     */
    public EqualizerValues getEqualizerValues() {
        TraceLog.entryLog();
        MediaSettingsValues mediaSettingsValues = getMediaSettingsValues();
        int bass = mediaSettingsValues.getBass();
        int mid = mediaSettingsValues.getMiddle();
        int treble = mediaSettingsValues.getTreble();
        TraceLog.log(Log.INFO, TAG, "bass " + bass + "mid" + mid + "treble" + treble);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_EQ_VAL_FROM_HMI,
                new Integer[]{bass, mid, treble});
        EqualizerValues currentEqualizerValues = new EqualizerValues(bass, mid, treble);
        TraceLog.exitLog();
        return currentEqualizerValues;
    }

    /**
     * @brief Audio Settings change callback method
     * @param category : Audio settings category
     * @param value : Audio settings value of corresponding category
     */
    @Override
    public void onRequestChangeAudioSetting(int category, int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Category = " + category + "Value = " + value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_AUD_SETTINGS,
                new Integer[]{category, value});
        switch (category) {
            case AudioModeManager.AUDIO_SETTING_BALANCE:
                notifyAudioBalance(value);
                break;
            case AudioModeManager.AUDIO_SETTING_FADE:
                notifyAudioFade(value);
                break;
            case AudioModeManager.AUDIO_SETTING_SURROUND_SOUND_ENABLED:
                notifyAudioSurroundSound(value);
                break;
            case AudioModeManager.AUDIO_SETTING_SPEED_ADJ_VOLUME:
                notifyAudioSpeedAdjVolume(value);
                break;
            case AudioModeManager.AUDIO_SETTING_EQ_BASS:
                notifyAudioEqualizerBass(value);
                break;
            case AudioModeManager.AUDIO_SETTING_EQ_MID:
                notifyAudioEqualizerMid(value);
                break;
            case AudioModeManager.AUDIO_SETTING_EQ_TREBLE:
                notifyAudioEqualizerTreble(value);
                break;
            case AudioModeManager.AUDIO_SETTING_AUX_VOL_OFFSET:
                notifyAudioAuxVolume(value);
                break;
            case AudioModeManager.AUDIO_SETTING_LOUDNESS_ENABLED:
                notifyAudioLoudness(value);
                break;
            default:
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_AUD_SETTINGS_INVALID_CAT);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Volume Settings change callback method
     * @param volumeGroup : Volume settings group
     * @param volumeLevel : Volume settings value of corresponding category
     * @param volumeData : volumeData
     */
    public void onRequestChangeVolumeSetting(int volumeGroup, int volumeLevel, VolumeData volumeData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRequestChangeVolumeSetting volumeGroup : " + volumeGroup);
        TraceLog.log(Log.INFO, TAG, "value : " + volumeLevel);
        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_REQ_CHNG_VOL_SETTING_VOL_GRP_AND_LVL,
                new Integer[]{volumeGroup, volumeLevel});
        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_REQ_CHNG_VOL_SETTING_VOL_DATA,
                volumeData.toString());
        notifyVolumeAdjustment(volumeGroup, volumeLevel, volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function returns media settings value
     * @return MediaSettingsValues : returns media settings value
     */
    public MediaSettingsValues getMediaSettingsValues() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsValues;
    }

    /**
     * Method to unregister/De-initialize elements on onAppStop.
     */
    public void unregisterElementsOnStop() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_STNGS_MGR_UNREG_ELMT, mIsRegisterVolumeListener);
        mMediaAudioManager.unregisterMuteStateChangeListener(mMuteStateListener);
        mMediaAudioManager.unregisterVolumeChangeLister(mVolumeStateListener);
        mMediaAudioManager.unregisterOnAudioSourceStateListener();
        mMediaAudioManager.unRegisterSurroundSoundAvailableListener(mSurroundSettingsCallback);
        mVehicleFuncServiceManager.unSubscribeSettingsListeners();
        mIsRegisterVolumeListener = false;
        mIsSurroundSoundAvailable = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get all volume level
     * @param requestId  : requestId
     */
    public void getAllVolumeLevel(int requestId) {
        TraceLog.entryLog();
        mVolumeRequestId = requestId;
        mMediaAudioManager.requestVolume(mAudioVolumeInfoCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume level of volume group
     * @param volumeData : volumeData
     */
    public void setVolumeGroupVolLevel(VolumeData volumeData)  {
        TraceLog.entryLog();
        if (volumeData != null) {
            int volumeGroup = volumeData.getCurrentVolumeGroup();
            int[] groupVolumes = volumeData.getVolume();
            int volumeLevel = groupVolumes[volumeGroup];
            int requestId = volumeData.getRequestId();
            TraceLog.log(Log.INFO, TAG, "setVolumeGroupVolLevel volumeGroup : " + volumeGroup
                    + "volumeLevel" + volumeLevel + "requestId" + requestId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SET_VOL_GRP_LVL, new Integer[]{volumeGroup, volumeLevel});
            switch (volumeGroup) {
                case AudioModeManager.VOLUME_GROUP_ENTERTAINMENT:
                    if (MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
                        MediaServiceManager.getMediaServiceManager().notifyKeySenseMuteStatus(
                                Constants.MuteState.ON, SHOW);
                        int[] lastVolumeValues = getLastVolumes();
                        VolumeData volumeDataReset = new VolumeData(volumeGroup, lastVolumeValues, requestId);
                        onRequestChangeVolumeSetting(volumeGroup, mLastEntertainmentVolumeValue, volumeDataReset);
                    } else {
                        setVolumeEntertainmentGroup(volumeLevel, requestId);
                    }
                    break;
                case AudioModeManager.VOLUME_GROUP_NAVIGATION:
                    setVolumeNavigationGroup(volumeLevel, requestId);
                    break;
                case AudioModeManager.VOLUME_GROUP_PHONE:
                    setVolumePhoneGroup(volumeLevel, requestId);
                    break;
                case AudioModeManager.VOLUME_GROUP_VR:
                    setVolumeVrGroup(volumeLevel, requestId);
                    break;
                case AudioModeManager.VOLUME_GROUP_RINGTONE:
                    setVolumeRingtoneGroup(volumeLevel, requestId);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "default case not handled");
                    break;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaSettingsManager setVolumeGroupVolLevel volumeData");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last volume values
     * @return int[] : last volume values
     */
    public int[] getLastVolumes() {
        TraceLog.entryLog();
        int[] lastVolumes = {
            mMediaSettingsValues.getVolumeAdjustmentEntertainment(),
            mMediaSettingsValues.getVolumeAdjustmentNavigation(),
            mMediaSettingsValues.getVolumeAdjustmentPhone(),
            mMediaSettingsValues.getVolumeAdjustmentVoiceRecognition(),
            mMediaSettingsValues.getVolumeAdjustmentRingtone(),
        };
        TraceLog.exitLog();
        return lastVolumes;
    }

    /**
     * @brief Method to set last entertainment volume level
     * @param volumeLevel : last entertainment volume level
     */
    public void setLastEntertainmentVolumeValue(int volumeLevel) {
        TraceLog.entryLog();
        mLastEntertainmentVolumeValue = volumeLevel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register Mute Listener
     */
    public void registerMuteListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_REGISTER_MUTE_LISTENER_FOR_SIRI);
        mMediaAudioManager.registerMuteStateChangeListener(mMuteStateListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister Mute Listener
     */
    public void unregisterMuteListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_UNREGISTER_MUTE_LISTENER_FOR_SIRI);
        mMediaAudioManager.unregisterMuteStateChangeListener(mMuteStateListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source
     * @param sourceType : new source
     */
    public void notifySourceChange(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_SOURCE_CHANGE, sourceType);
        TraceLog.log(Log.INFO, TAG, "MediaSettingsManager notifySourceChange: " + sourceType);
        mSettingsNotifications.notifySourceChange(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume entertainment group
     * @param volumeLevel : volume level
     * @param requestId : requestId
     */
    private void setVolumeEntertainmentGroup(int volumeLevel, int requestId) {
        TraceLog.entryLog();
        synchronized (this) {
            mVolumeRequestId = requestId;
            TraceLog.log(Log.INFO, TAG, "setVolumeEntertainmentGroup volumeLevel : " + volumeLevel);
            if (getMediaSettingsManager().getMediaSettingsValues().getVolumeAdjustmentEntertainment()
                    != volumeLevel) {
                if (mEntertainmentVolumeTimer == null) {
                    setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumeLevel);
                    TraceLog.log(Log.INFO, TAG, "Entertainment volume Timer started...");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_SET_ENT_VOLUME, volumeLevel);
                    mEntertainmentVolumeTimer = new Timer();
                    TimerTask entertainmentVolumeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Entertainment volume Timer timeout...");
                            if (mLastEntertainmentVolumeValue != getMediaSettingsManager()
                                    .getMediaSettingsValues().getVolumeAdjustmentEntertainment()) {
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_SET_LAST_ENT_VOLUME,
                                        mLastEntertainmentVolumeValue);
                                setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                                        mLastEntertainmentVolumeValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "setVolumeEntertainmentGroup "
                                        + "No change in entertainment volume value");
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_SETTINGS_MGR_VOL_ENTERTAINMENT_NO_CHANGE);
                            }
                            mEntertainmentVolumeTimer = null;
                        }
                    };
                    mEntertainmentVolumeTimer.schedule(entertainmentVolumeTimerTask,
                            GROUP_VOLUME_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Entertainment Timer already started");
                }
                mLastEntertainmentVolumeValue = volumeLevel;
                TraceLog.log(Log.INFO, TAG, "mLastEntertainmentVolumeValue : "
                        + mLastEntertainmentVolumeValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "setVolumeEntertainmentGroup No change in entertainment volume value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_ENTERTAINMENT_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume entertainment group
     * @param volumeLevel : volume level
     * @param requestId : requestId
     */
    private void setVolumeRingtoneGroup(int volumeLevel, int requestId) {
        TraceLog.entryLog();
        synchronized (this) {
            mVolumeRequestId = requestId;
            TraceLog.log(Log.INFO, TAG, "volumeLevel : " + volumeLevel);
            if (getMediaSettingsManager().getMediaSettingsValues().getVolumeAdjustmentRingtone()
                    != volumeLevel) {
                if (mRingtoneVolumeTimer == null) {
                    setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_RINGTONE, volumeLevel);
                    TraceLog.log(Log.INFO, TAG, "Ringtone volume Timer started...");
                    mRingtoneVolumeTimer = new Timer();
                    TimerTask ringtoneVolumeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On ringtone volume Timer timeout...");
                            if (mLastRingtoneVolumeValue != getMediaSettingsManager()
                                    .getMediaSettingsValues().getVolumeAdjustmentRingtone()) {
                                setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_RINGTONE,
                                        mLastRingtoneVolumeValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in ringtone volume value");
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_SETTINGS_MGR_VOL_RINGTONE_NO_CHANGE);
                            }
                            mRingtoneVolumeTimer = null;
                        }
                    };
                    mRingtoneVolumeTimer.schedule(ringtoneVolumeTimerTask,
                            GROUP_VOLUME_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Ringtone Timer already started");
                }
                mLastRingtoneVolumeValue = volumeLevel;
                TraceLog.log(Log.INFO, TAG, "mLastRingtoneVolumeValue : "
                        + mLastRingtoneVolumeValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "No change in ringtone volume value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_RINGTONE_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume navigation group
     * @param volumeLevel : volume level
     * @param requestId : requestId
     */
    private void setVolumeNavigationGroup(int volumeLevel, int requestId) {
        TraceLog.entryLog();
        synchronized (this) {
            mVolumeRequestId = requestId;
            TraceLog.log(Log.INFO, TAG, "setVolumeNavigationGroup volumeLevel : " + volumeLevel);
            if (mMediaSettingsValues.getVolumeAdjustmentNavigation() != volumeLevel) {
                if (mNavigationVolumeTimer == null) {
                    setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_NAVIGATION, volumeLevel);
                    TraceLog.log(Log.INFO, TAG, "Navigation volume Timer started...");
                    mNavigationVolumeTimer = new Timer();
                    TimerTask navigationVolumeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Navigation volume Timer timeout...");
                            if (mLastNavigationVolumeValue != mMediaSettingsValues.getVolumeAdjustmentNavigation()) {
                                setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_NAVIGATION,
                                        mLastNavigationVolumeValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in navigation volume value");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_NAVIGATION_NO_CHANGE);
                            }
                            mNavigationVolumeTimer = null;
                        }
                    };
                    mNavigationVolumeTimer.schedule(navigationVolumeTimerTask,
                            GROUP_VOLUME_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Entertainment Timer already started");
                }
                mLastNavigationVolumeValue = volumeLevel;
                TraceLog.log(Log.INFO, TAG, "mLastNavigationVolumeValue : "
                        + mLastNavigationVolumeValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "setVolumeNavigationGroup No change in entertainment volume value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_NAVIGATION_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume phone group
     * @param volumeLevel : volume level
     * @param requestId : requestId
     */
    private void setVolumePhoneGroup(int volumeLevel, int requestId) {
        TraceLog.entryLog();
        synchronized (this) {
            mVolumeRequestId = requestId;
            TraceLog.log(Log.INFO, TAG, "setVolumePhoneGroup volumeLevel : " + volumeLevel);
            if (getMediaSettingsManager().getMediaSettingsValues().getVolumeAdjustmentPhone()
                    != volumeLevel) {
                if (mPhoneVolumeTimer == null) {
                    setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_PHONE, volumeLevel);
                    TraceLog.log(Log.INFO, TAG, "Phone volume Timer started...");
                    mPhoneVolumeTimer = new Timer();
                    TimerTask phoneVolumeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Phone volume Timer timeout...");
                            if (mLastPhoneVolumeValue != getMediaSettingsManager().getMediaSettingsValues()
                                    .getVolumeAdjustmentPhone()) {
                                setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_PHONE,
                                        mLastPhoneVolumeValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in phone volume value");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_PHONE_NO_CHANGE);
                            }
                            mPhoneVolumeTimer = null;
                        }
                    };
                    mPhoneVolumeTimer.schedule(phoneVolumeTimerTask, GROUP_VOLUME_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Phone Timer already started");
                }
                mLastPhoneVolumeValue = volumeLevel;
                TraceLog.log(Log.INFO, TAG, "mLastPhoneVolumeValue : "
                        + mLastPhoneVolumeValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "No change in phone volume value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_PHONE_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume vr group
     * @param volumeLevel : volume level
     * @param requestId : requestId
     */
    private void setVolumeVrGroup(int volumeLevel, int requestId) {
        TraceLog.entryLog();
        synchronized (this) {
            mVolumeRequestId = requestId;
            TraceLog.log(Log.INFO, TAG, "setVolumeVrGroup volumeLevel : " + volumeLevel);
            if (mMediaSettingsValues.getVolumeAdjustmentVoiceRecognition() != volumeLevel) {
                if (mVrVolumeTimer == null) {
                    setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_VR, volumeLevel);
                    TraceLog.log(Log.INFO, TAG, "Vr volume Timer started...");
                    mVrVolumeTimer = new Timer();
                    TimerTask vrVolumeTimerTask = new TimerTask() {
                        @Override
                        public void run() {
                            TraceLog.log(Log.INFO, TAG, "On Vr volume Timer timeout...");
                            if (mLastVrValue != mMediaSettingsValues.getVolumeAdjustmentVoiceRecognition()) {
                                setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_VR,
                                        mLastVrValue);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "No change in Vr volume value");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_VR_NO_CHANGE);
                            }
                            mVrVolumeTimer = null;
                        }
                    };
                    mVrVolumeTimer.schedule(vrVolumeTimerTask, GROUP_VOLUME_DELAY);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Vr Timer already started");
                }
                mLastVrValue = volumeLevel;
                TraceLog.log(Log.INFO, TAG, "mLastVrValue : "
                        + mLastVrValue);
            } else {
                TraceLog.log(Log.INFO, TAG, "No change in vr volume value");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_VOL_VR_NO_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify balance with AudioModeManager
     * @param balance : callback value from Audio Settings
     */
    private void notifyAudioBalance(int balance) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setBalanceValue(balance);
        TraceLog.log(Log.INFO, TAG, "notifyAudioBalance result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_BAL, result);
        mSettingsNotifications.notifyBalanceFadeStatus(getBalanceFadeValues());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify fade with AudioModeManager
     * @param fadeValue : callback value from Audio Settings
     */
    private void notifyAudioFade(int fadeValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setFadeValue(fadeValue);
        TraceLog.log(Log.INFO, TAG, "notifyAudioFade result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_FADE, result);
        mSettingsNotifications.notifyBalanceFadeStatus(getBalanceFadeValues());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify surround sound with AudioModeManager
     * @param surroundSound : callback value from Audio Settings
     */
    private void notifyAudioSurroundSound(int surroundSound) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setSurroundSound(surroundSound);
        TraceLog.log(Log.INFO, TAG, "notifyAudioSurroundSound result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_SUR_SOUND, result);
        mSettingsNotifications.notifySurroundSoundStatus(surroundSound);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify speed adjusted volume with AudioModeManager
     * @param speedAdjVolume : callback value from Audio Settings
     */
    private void notifyAudioSpeedAdjVolume(int speedAdjVolume) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setSpeedAdjustedVolume(speedAdjVolume);
        TraceLog.log(Log.INFO, TAG, "notifyAudioSpeedAdjVolume result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_SPEED_ADJ_VOL, result);
        mSettingsNotifications.notifySpeedAdjustedVolStatus(speedAdjVolume);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify bass value with AudioModeManager
     * @param bassValue : callback value from Audio Settings
     */
    private void notifyAudioEqualizerBass(int bassValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastBassValue(bassValue);
        TraceLog.log(Log.INFO, TAG, "notifyAudioEqualizerBass result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_BASS, result);
        mSettingsNotifications.notifyEqualizerStatus(getEqualizerValues());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify mid value with AudioModeManager
     * @param midValue : callback value from Audio Settings
     */
    private void notifyAudioEqualizerMid(int midValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastMiddleValue(midValue);
        TraceLog.log(Log.INFO, TAG, "notifyAudioEqualizerMid result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_MID, result);
        mSettingsNotifications.notifyEqualizerStatus(getEqualizerValues());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify treble value with AudioModeManager
     * @param trebleValue : callback value from Audio Settings
     */
    private void notifyAudioEqualizerTreble(int trebleValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastTrebleValue(trebleValue);
        TraceLog.log(Log.INFO, TAG, "notifyAudioEqualizerTreble result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_TREB, result);
        mSettingsNotifications.notifyEqualizerStatus(getEqualizerValues());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify aux volume value with AudioModeManager
     * @param auxVol : callback value from Audio Settings
     */
    private void notifyAudioAuxVolume(int auxVol) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastAuxVolumeOffset(auxVol);
        TraceLog.log(Log.INFO, TAG, "notifyAudioAuxVolume result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_AUX, result);
        mSettingsNotifications.notifyAuxVolOffsetStatus(auxVol);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify loudness value from audio manager
     * @param loudnessValue : Loudness value
     */
    private void notifyAudioLoudness(int loudnessValue) {
        TraceLog.entryLog();
        int result = mPersonalAccountManager.setLastLoudnessValue(loudnessValue);
        TraceLog.log(Log.INFO, TAG, "notifyAudioLoudness result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_LOUD, result);
        mSettingsNotifications.notifyLoudnessStatus(loudnessValue);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify entertainment volume value from audio manager
     * @param volumeGroup : volume group.
     * @param volumeLevel : volume level value.
     * @param volumeData : volumeData
     */
    private void notifyVolumeAdjustment(int volumeGroup, int volumeLevel, VolumeData volumeData) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_VOL_ADJ,
                new Integer[]{volumeGroup, volumeLevel});
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_NOTIFY_VOL_ADJ_VOL_DATA, volumeData.toString());
        mPersonalAccountManager.setVolumeAdjustmentFeatures(volumeGroup, volumeLevel);
        mSettingsNotifications.notifyVolumeAdjustment(volumeGroup, volumeLevel);
        mSettingsNotifications.notifyAllVolumeData(volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to request balance value
     */
    public void requestBalanceValue(int balanceValue) {
        int result = mPersonalAccountManager.setBalanceValue(balanceValue);
        TraceLog.log(Log.INFO, TAG, "requestBalanceValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_BAL_FROM_HMI,
                new Integer[]{balanceValue, result});
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_BALANCE,
                balanceValue, this);
    }

    /**
     * @brief This method is called to request fade value
     */
    public void requestFadeValue(int fadeValue) {
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_FADE,
                fadeValue, this);
        int result = mPersonalAccountManager.setFadeValue(fadeValue);
        TraceLog.log(Log.INFO, TAG, "requestFadeValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_FADE_FROM_HMI,
                new Integer[]{fadeValue, result});
    }

    /**
     * @brief This method is called to request the bass value to AMM
     */
    public void requestBassValue(int bassValue) {
        int result = mPersonalAccountManager.setLastBassValue(bassValue);
        TraceLog.log(Log.INFO, TAG, "requestBassValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_EQ_BASS_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_BASS,
                bassValue, this);
    }

    /**
     * @brief This method is called to request the mid value to AMM
     */
    public void requestMidValue(int midValue) {
        int result = mPersonalAccountManager.setLastMiddleValue(midValue);
        TraceLog.log(Log.INFO, TAG, "requestMidValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_EQ_MID_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_MID,
                midValue, this);
    }

    /**
     * @brief This method is called to request the treble value to AMM
     */
    public void requestTrebleValue(int trebleValue) {
        int result = mPersonalAccountManager.setLastTrebleValue(trebleValue);
        TraceLog.log(Log.INFO, TAG, "requestTrebleValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_EQ_TREB_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager.AUDIO_SETTING_EQ_TREBLE,
                trebleValue, this);
    }

    /**
     * @brief This method is called to request the aux value to AMM
     */
    private void requestAuxValue(int auxValue) {
        int result = mPersonalAccountManager.setLastAuxVolumeOffset(auxValue);
        TraceLog.log(Log.INFO, TAG, "requestAuxValue result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_MGR_AUX_VOL_FROM_HMI, result);
        mMediaAudioManager.requestChangeAudioSetting(AudioModeManager
                .AUDIO_SETTING_AUX_VOL_OFFSET, auxValue, this);
    }

    /**
     * @brief This method is called to initialize volume settings
     */
    private void initVolume() {
        TraceLog.entryLog();
        MediaSettingsValues mediaSettingsValues = getMediaSettingsValues();
        if (mediaSettingsValues != null) {
            mVolumeRequestId = Constants.VolumeRequest.REQ_PROFILE_CHANGE;
            int newVolume;
            newVolume = mediaSettingsValues.getVolumeAdjustmentEntertainment();
            TraceLog.log(Log.INFO, TAG, "Entertainment : newVolume : " + newVolume);
            mediaSettingsValues.setVolumeAdjustmentEntertainment(newVolume);
            setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, newVolume);

            newVolume = mediaSettingsValues.getVolumeAdjustmentPhone();
            TraceLog.log(Log.INFO, TAG, "Phone : newVolume : " + newVolume);
            mediaSettingsValues.setVolumeAdjustmentPhone(newVolume);
            setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_PHONE, newVolume);

            newVolume = mediaSettingsValues.getVolumeAdjustmentNavigation();
            TraceLog.log(Log.INFO, TAG, "Navi : newVolume : " + newVolume);
            mediaSettingsValues.setVolumeAdjustmentNavigation(newVolume);
            setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_NAVIGATION, newVolume);

            newVolume = mediaSettingsValues.getVolumeAdjustmentVoiceRecognition();
            TraceLog.log(Log.INFO, TAG, "VR : newVolume : " + newVolume);
            mediaSettingsValues.setVolumeAdjustmentVoiceRecognition(newVolume);
            setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_VR, newVolume);

            newVolume = mediaSettingsValues.getVolumeAdjustmentRingtone();
            TraceLog.log(Log.INFO, TAG, "PR : newVolume : " + newVolume);
            mediaSettingsValues.setVolumeAdjustmentRingtone(newVolume);
            setVolumeAdjustmentValue(AudioModeManager.VOLUME_GROUP_RINGTONE, newVolume);
        }
        TraceLog.exitLog();
    }

}
