/**
 * @file        MediaAudioManager.java
 * @brief       Media Audio manager is common interface for all
 *              media sources to do audio related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.Callback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief Media Audio manager is common interface for all
 *        media sources to do audio related tasks.
 */
public class MediaAudioManager   {

    /**
     * Member variable for keeping the instance of MediaAudioManager
     */
    private static MediaAudioManager sInstance;

    /**
     * Member constant for invalid audio source Id
     */
    private static final int AUDIO_SOURCE_ID_INVALID = -1;

    /**
     * Variable for keeping audio mode manager init status
     */
    private static boolean sIsInitialized = false;

    /**
     * Variable for keeping audio focus change listener
     */
    private IAudioFocusChangeListener mAudioFocusChangeListener;

    /**
     * Variable for keeping audio mode manager instance
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Variable for keeping application context
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store the current call active state information.
     */
    private boolean mIsCallActive;

    /**
     * Variable to identify source switch information.
     */
    private boolean mIsForceSourceSwitch;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Variable to store audio mode manager binder runnable.
     */
    private final Runnable mCheckAudioModeManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder audioModeManager = extSrvManager.getService(Const.AUDIO_MODE_SERVICE);
            setBinder(audioModeManager);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager mCheckAudioModeManagerBinderAction");
        }
    };

    /**
     * Variable for keeping Entertainment Action Listener instance
     */
    private AudioModeManager.OnEntertainmentActionListener mEntertainmentActionListener
            = new AudioModeManager.OnEntertainmentActionListener() {
                /**
                 * @brief Audio focus change callback
                 * @param audioSourceIdReceived : focus changed audio source Id
                 * @param action : action
                 * @param reasonInfo : reason
                 */
                @Override
                public void onRequestEntertainmentAction(int audioSourceIdReceived, int action,
                        @NonNull AudioModeManager.ReasonInfo reasonInfo) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "AMM-App Received audio source id : "
                            + audioSourceIdReceived
                            + " action : " + action
                            + " reasonInfo.reason : " + reasonInfo.reason
                            + " reasonInfo.activeEntertainment : "
                            + reasonInfo.activeEntertainment
                            + " reasonInfo.activeInformations : "
                            + Arrays.toString(reasonInfo.activeInformations));
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_AUD_SRC_INFO,
                            new Integer[]{action, reasonInfo.reason, reasonInfo.activeEntertainment});
                    MediaCommonData.getMediaCommonData().setCurrentAudioActiveSourceInfo(reasonInfo.activeEntertainment,
                            action);
                    if (mAudioFocusChangeListener != null) {
                        mAudioFocusChangeListener.onAudioFocusChange(audioSourceIdReceived, action,
                                reasonInfo.activeEntertainment, reasonInfo.reason);
                    }
                    TraceLog.exitLog();
                }
            };

    /**
     * Member variable registering audio source state change callback.
     */
    private AudioModeManager.OnAudioSourceStateListener mOnAudioSourceStateListener = list -> {
        TraceLog.entryLog();
        if (list != null && !list.isEmpty()) {
            for (AudioModeManager.AudioSourceStateInfo audioSourceStateInfo : list) {
                if (audioSourceStateInfo != null) {
                    int audioSourceId = audioSourceStateInfo.audioSourceId;
                    String message = "AudioSourceStateInfo{" + "audioSourceId="
                            + audioSourceId + ", audioSourceState="
                            + audioSourceStateInfo.audioSourceState + ", audioSourceType="
                            + audioSourceStateInfo.audioSourceType + ", reason=" + audioSourceStateInfo.reason
                            + ", priorityType=" + audioSourceStateInfo.priorityType + '}';
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR,
                            message);
                    TraceLog.log(TAG, message);
                    if (audioSourceStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                        TraceLog.log(TAG, "Phone call interrupt received");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_PHONE_CALL,
                                new Integer[]{audioSourceId, audioSourceStateInfo.priorityType});
                        TraceLog.log(TAG, "Phone call status : " + mIsCallActive);
                        if (audioSourceStateInfo.priorityType == AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT
                                && mIsCallActive) {
                            mIsCallActive = Constants.CONST_FALSE;
                            Bundle bundle = new Bundle();
                            bundle.putBoolean(Constants.PHONE_CALL_BUNDLE_KEY, mIsCallActive);
                            MediaUtils.sendBroadcastToHmi(mContext, bundle);
                            mAudioFocusChangeListener.onPhoneCallActive(mIsCallActive);
                        } else if (audioSourceStateInfo.priorityType == AudioModeManager.PRIORITY_TYPE_HFP
                                && !mIsCallActive) {
                            mIsCallActive = Constants.CONST_TRUE;
                            Bundle bundle = new Bundle();
                            bundle.putBoolean(Constants.PHONE_CALL_BUNDLE_KEY, mIsCallActive);
                            MediaUtils.sendBroadcastToHmi(mContext, bundle);
                            mAudioFocusChangeListener.onPhoneCallActive(mIsCallActive);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "OnAudioSourceStateListener invalid priority");
                        }
                        if (audioSourceStateInfo.audioSourceType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT
                                && (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA
                                || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                                || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA
                                || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC
                                || !Constants.ServiceType.INVALID.equals(convertToService(audioSourceId)))) {
                            int action = AudioModeManager.ACTION_STOP;
                            if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA
                                    || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                                    || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA) {
                                action = AudioModeManager.ACTION_START;
                                MediaCommonData.getMediaCommonData().setCurrentAudioActiveSourceInfo(
                                        audioSourceId, action);
                            }
                            TraceLog.log(TAG, "Source change call received for source :"
                                    + audioSourceId + " projection action : " + action);
                            mLogUtility.info(MediaServiceLogIds
                                            .MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_PROJECTION_SOURCE_ACTION,
                                    action);
                            mAudioFocusChangeListener.onProjectionAudioFocusChange(action,
                                    audioSourceId);
                            action = AudioModeManager.ACTION_STOP;
                            if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC) {
                                action = AudioModeManager.ACTION_START;
                                MediaCommonData.getMediaCommonData().setCurrentAudioActiveSourceInfo(
                                        audioSourceId, action);
                            }
                            TraceLog.log(TAG, "Source change call received for source :"
                                    + audioSourceId + " action : " + action);
                            mLogUtility.info(MediaServiceLogIds
                                            .MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_ALEXA_SOURCE_ACTION,
                                    action);
                            mAudioFocusChangeListener.onAlexaAudioFocusChange(action, audioSourceId);
                            break;
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    };

    /**
     * @brief Default constructor
     */
    private MediaAudioManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mHandler = new Handler();
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized MediaAudioManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaAudioManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Audio Manager
     * @param context : Application context
     * @param audioFocusChangeListener : callback listener for audio focus change
     */
    public void init(Context context, IAudioFocusChangeListener audioFocusChangeListener) {
        TraceLog.entryLog();
        if (!sIsInitialized) {
            mContext = context;
            if (mContext != null) {
                mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
            }
            mAudioFocusChangeListener = audioFocusChangeListener;
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder audioModeManager = extSrvManager.getService(Const.AUDIO_MODE_SERVICE);
                setBinder(audioModeManager);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaAudioManager init extSrvManager");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "AMM-App AMM already initialized...");
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_INIT_AMM_ALREADY_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch audio focus to new source
     * @param serviceType : new service type
     */
    public void switchAudioFocus(String serviceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "AMM-App media serviceType : " + serviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_SWITCH_AUDIO_FOCUS_AMM_SRV_TYPE, serviceType);
        int audioSourceIdRequested = convertToAudioSourceId(serviceType);
        if (mAudioModeManager != null && AUDIO_SOURCE_ID_INVALID != audioSourceIdRequested) {
            TraceLog.log(Log.INFO, TAG, "AMM-App Requested audio Source Id : "
                    + audioSourceIdRequested + " isForceSourceSwitch : " + isForceSourceSwitch());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_SWITCH_AUDIO_FOCUS_REQ_AUD_SRC_ID,
                    new Integer[]{audioSourceIdRequested, isForceSourceSwitch() ? 1 : 0});
            if (isForceSourceSwitch()) {
                mAudioModeManager.requestForceSourceChangeStart(audioSourceIdRequested,
                        mEntertainmentActionListener);
                setForceSourceSwitch(false);
            } else {
                mAudioModeManager.requestSourceChangeStart(audioSourceIdRequested,
                        mEntertainmentActionListener);
            }
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_AMM_NO_AUD_SWITCH, serviceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get audio attributes
     * @param muteState : mute state
     * @param volumeGroup : volume group
     */
    public void requestIgnoringVolumeChange(int muteState, int volumeGroup) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(muteState, volumeGroup,
                (throwable, resultIgnoringVolumeChange) -> {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG,
                        "AMM-App ResultIgnoringVolumeChange ResultIgnoringVolumeChange : "
                        + resultIgnoringVolumeChange);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_REQ_IGNR_VOL_CHANGE,
                        resultIgnoringVolumeChange.describeContents());
                    TraceLog.exitLog();
                });
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager requestIgnoringVolumeChange mAudioModeManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get audio attributes
     * @param serviceType : service type
     * @return AudioAttributes : audio attributes
     */
    public AudioAttributes getAudioAttributes(String serviceType) {
        TraceLog.entryLog();
        AudioAttributes audioAttributes = null;
        if (mAudioModeManager != null) {
            audioAttributes
                    = mAudioModeManager.getAudioAttributes(convertToAudioSourceId(serviceType));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager getAudioAttributes mAudioModeManager");
        }
        TraceLog.exitLog();
        return audioAttributes;
    }

    /**
     * @brief Function to request Audio Settings change for AudioModeManager
     * @param category : Audio Settings category
     * @param value : Audio Settings value of corresponding category
     * @param callback : callback instance of IAudioManagerSettingsCallback
     */
    public void requestChangeAudioSetting(final int category, final int value,
                                                 final IAudioManagerSettingsCallback callback) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            TraceLog.log(Log.INFO, TAG, "AMM-App Requested audio Settings : " + category
                    + "Requested value : " + value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_REQ_AUD_SETTINGS,
                    new Integer[]{category, value});
            mAudioModeManager.requestChangeAudioSetting(category, value,
                    new AudioModeManager.Callback<Void>() {
                        @Override
                        public void onResponse(Throwable throwable, Void avoid) {
                            TraceLog.entryLog();
                            TraceLog.log(Log.INFO, TAG, "AMM-App Received Audio Settings : "
                                    + category + "Received value : " + value);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_RECEIVE_AUD_SETTINGS,
                                    new Integer[]{category, value});
                            if (callback != null) {
                                callback.onRequestChangeAudioSetting(category, value);
                            }
                            TraceLog.exitLog();
                        }
                    });
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager requestChangeAudioSetting mAudioModeManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set Audio Settings change for AudioModeManager
     * @param category : Audio Settings category
     * @param value : Audio Settings value of corresponding category
     */
    public void setChangeVolumeSetting(final int category, final int value) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            TraceLog.log(Log.INFO, TAG, "AMM-App Requested volume Settings : " + category
                    + "value : " + value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_SET_AUD_SETTINGS,
                    new Integer[]{category, value});
            mAudioModeManager.requestChangeVolume(category, value);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager setChangeVolumeSetting mAudioModeManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to request current Audio Settings from AudioModeManager
     * @param volumeAdjustmentListener : AudioModeManager.Callback
     */
    public void requestVolume(AudioModeManager.Callback<AudioModeManager.VolumeInfo> volumeAdjustmentListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && volumeAdjustmentListener != null) {
            mAudioModeManager.requestVolume(volumeAdjustmentListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief audioSettingsCallback.
     * @param audioSettingsCallback : audioSettingsCallback.
     */
    public void requestAudioSetting(AudioModeManager.Callback<AudioModeManager.AudioSettings> audioSettingsCallback) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && audioSettingsCallback != null) {
            mAudioModeManager.requestAudioSetting(audioSettingsCallback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_PLAY_CONF_TONE, toneType);
        if (mAudioManager != null) {
            if (toneType == Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2) {
                mAudioManager.playSoundEffect(Constants.FX_KEYPRESS_INVALID);
            } else {
                mAudioManager.playSoundEffect(Constants.FX_KEY_CLICK);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mAudioManager is null!");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AudioManager playConfirmationTone mAudioManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for changing mute state.
     * @param state : mute sate.
     */
    public void requestChangeMuteState(int state) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_REQ_CHNG_MUTE_STATE, state);
        if (mAudioModeManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUDIO_MODE_REQUEST_MUTE_STATE_CHANGE, state);
            mAudioModeManager.requestChangeEntertainmentMute(state);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaAudioManager requestChangeMuteState mAudioModeManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get stream type for AudioModeManager
     * @param serviceType : service Type
     * @return int : audio source id
     */
    public int convertToAudioSourceId(String serviceType) {
        TraceLog.entryLog();
        int audioSourceId = AUDIO_SOURCE_ID_INVALID;
        if (!TextUtils.isEmpty(serviceType)) {
            if (serviceType.contains(Constants.ServiceType.USB_MSC1)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3;
            } else if (serviceType.contains(Constants.ServiceType.USB_MSC2)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2;
            } else if (serviceType.contains(Constants.ServiceType.USB_MTP1)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP;
            } else if (serviceType.contains(Constants.ServiceType.USB_MTP2)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2;
            } else if (serviceType.contains(Constants.ServiceType.IPOD1)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD;
            } else if (serviceType.contains(Constants.ServiceType.IPOD2)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2;
            } else if (serviceType.equals(Constants.ServiceType.BTA)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA;
            } else if (serviceType.equals(Constants.ServiceType.AUX)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO;
            } else if (serviceType.equals(Constants.ServiceType.AM)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM;
            } else if (serviceType.equals(Constants.ServiceType.FM)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM;
            } else if (serviceType.equals(Constants.ServiceType.SIRIUSXM)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS;
            } else if (serviceType.equals(Constants.ServiceType.DAB)) {
                audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB;
            } else if (serviceType.equals(Constants.ServiceType.USB_PROJECTION1)
                    || serviceType.equals(Constants.ServiceType.USB_PROJECTION2)
                    || serviceType.equals(Constants.ServiceType.CP_PROJ_SRV)
                    || serviceType.equals(Constants.ServiceType.AA_PROJ_SRV)
                    || serviceType.equals(Constants.ServiceType.CL_PROJ_SRV)) {
                int activeProjectionDeviceType = MediaServiceManager.getMediaServiceManager()
                        .getActiveProjectionDeviceType();
                if (activeProjectionDeviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                        || activeProjectionDeviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA) {
                    audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA;
                } else if (activeProjectionDeviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                        || activeProjectionDeviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
                    audioSourceId = AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA;
                } else {
                    TraceLog.log(Log.WARN, TAG, "Invalid projection device type");
                }
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_INVALD_MEDIA_SRC);
            }
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_INVALD_MEDIA_SRC);
        }
        TraceLog.log(Log.INFO, TAG, "AMM-App audioSourceId: " + audioSourceId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_AUD_SRC_ID, audioSourceId);
        TraceLog.exitLog();
        return audioSourceId;
    }

    /**
     * @brief Function to get stream type for AudioModeManager
     * @param audioSourceId : audio source Id
     * @return int : service type
     */
    public String convertToService(int audioSourceId) {
        TraceLog.entryLog();
        String serviceType = Constants.ServiceType.INVALID;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.USB_MSC1);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.USB_MTP1);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.USB_MTP2);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.IPOD1);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.IPOD2);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
                serviceType = MediaCommonData.getMediaCommonData()
                        .validateUsbServiceType(Constants.ServiceType.USB_MSC2);
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
                serviceType = Constants.ServiceType.BTA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO:
                serviceType = Constants.ServiceType.AUX;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
                serviceType = Constants.ServiceType.AM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                serviceType = Constants.ServiceType.FM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                serviceType = Constants.ServiceType.SIRIUSXM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
                serviceType = MediaServiceManager.getMediaServiceManager()
                        .getActiveProjectionServiceType();
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                serviceType = Constants.ServiceType.DAB;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC:
                serviceType = Constants.ServiceType.ALEXA;
                break;
            default:
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_INVALD_MEDIA_SRC);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "AMM-App Media service : " + serviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_SWITCH_AUDIO_FOCUS_AMM_SRV_TYPE, serviceType);
        TraceLog.exitLog();
        return serviceType;
    }

    /**
     * @brief Method to register volume change listener
     * @param volumeStateListener : volume state listener
     */
    public void registerVolumeChangeLister(AudioModeManager.OnVolumeStateListener volumeStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && volumeStateListener != null) {
            mAudioModeManager.registerOnVolumeChangeListener(volumeStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register mute change listener
     * @param muteStateListener : mute state listener
     */
    public void registerMuteStateChangeListener(AudioModeManager.OnEntertainmentMuteStateListener muteStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && muteStateListener != null) {
            mAudioModeManager.registerOnEntertainmentMuteStateChangeListener(muteStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register audio state change listener.
     */
    public void registerOnAudioSourceStateListener() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnAudioSourceStateListener(mOnAudioSourceStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to get last audio source
     *  @param lastAudioListener : listener for receiving last audio callback
     */
    public void requestLastAudio(AudioModeManager.Callback<Integer> lastAudioListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && lastAudioListener != null) {
            mAudioModeManager.requestLastAudio(lastAudioListener);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unregister mute state change.
     * @param muteStateListener : mute State change Listener.
     */
    public void unregisterMuteStateChangeListener(AudioModeManager.OnEntertainmentMuteStateListener muteStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && muteStateListener != null) {
            mAudioModeManager.unregisterOnEntertainmentMuteStateChangeListener(muteStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unregister volume state change listener.
     * @param volumeStateListener : volume State change Listener.
     */
    public void unregisterVolumeChangeLister(AudioModeManager.OnVolumeStateListener volumeStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && volumeStateListener != null) {
            mAudioModeManager.unregisterOnVolumeChangeListener(volumeStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister audio state change listener.
     */
    public void unregisterOnAudioSourceStateListener() {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.unregisterOnAudioSourceStateListener(mOnAudioSourceStateListener);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to register ExtendedState change listener
     * @param volumeExtendedStateListener : volume extended state listener
     */
    public void registerVolumeExtendedStateLister(AudioModeManager.OnVolumeExtendedStateListener
                                                          volumeExtendedStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && volumeExtendedStateListener != null) {
            mAudioModeManager.registerOnVolumeChangeListener(volumeExtendedStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister volume ExtendedState change listener.
     * @param volumeExtendedStateListener : volume extended State change Listener.
     */
    public void unregisterVolumeExtendedStateLister(AudioModeManager.OnVolumeExtendedStateListener
                                                            volumeExtendedStateListener) {
        TraceLog.entryLog();
        if (mAudioModeManager != null && volumeExtendedStateListener != null) {
            mAudioModeManager.unregisterOnVolumeChangeListener(volumeExtendedStateListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if phone call is active or not.
     * @return true if phone call is active else false.
     */
    public boolean isPhoneCallActive() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "isPhoneCallActive: " + mIsCallActive);
        TraceLog.exitLog();
        return mIsCallActive;
    }

    /**
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_AUDIO_MODE_MNGR_SET_BINDER_NULL);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK audio mode manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckAudioModeManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.INFO, TAG, "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckAudioModeManagerBinderAction);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK audio mode manager service binder is not null");
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_MEDIA_AUDIO_MODE_MNGR_SET_BINDER);
            AudioModeManager.setBinder(binder);
            mAudioModeManager = AudioModeManager.getInstance();
            sIsInitialized = true;
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUD_MGR_INIT_AMM_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request surround sound available listener.
     * @param settingsCallback : surround sound settings change callback.
     */
    public void requestSurroundSoundAvailableListener(AudioModeManager.Callback<Integer> settingsCallback) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            registerSurroundSoundAvailableListener(settingsCallback);
            mAudioModeManager.requestSurroundSoundAvailable(settingsCallback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register audio settings availability change event.
     * @param settingsCallback : surround sound settings change callback.
     */
    public void registerSurroundSoundAvailableListener(AudioModeManager.Callback<Integer> settingsCallback) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.registerOnSurroundSoundAvailableListener(settingsCallback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un register the surround sound change listener.
     * @param settingsCallback : surround sound settings change callback.
     */
    public void unRegisterSurroundSoundAvailableListener(AudioModeManager.Callback<Integer> settingsCallback) {
        TraceLog.entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager.unregisterOnSurroundSoundAvailableListener(settingsCallback);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set source switch identifier
     * @return  boolean : source switch is forced or not.
     */
    public boolean isForceSourceSwitch() {
        return mIsForceSourceSwitch;
    }

    /**
     * @brief method to set source switch identifier
     * @param isForceSourceSwitch : parameter to identify source switch is forced or not.
     */
    public void setForceSourceSwitch(boolean isForceSourceSwitch) {
        this.mIsForceSourceSwitch = isForceSourceSwitch;
    }

    /**
     * @brief Interface for audio focus change callback methods
     */
    public interface IAudioFocusChangeListener {
        /**
         * @brief Call back event to handle audio focus change
         * @param audioSourceIdReceived : received audio source Id
         * @param action : action
         * @param activeEntertainment : active entertainment source
         * @param reason : active entertainment source
         */
        void onAudioFocusChange(int audioSourceIdReceived, int action,
                                int activeEntertainment, int reason);

        /**
         * @brief Call event to handle audio source focus change.
         * @param action : action
         * @param activeEntertainment : active entertainment source
         */
        void onProjectionAudioFocusChange(int action, int activeEntertainment);

        /**
         * @brief Call event to handle call activation.
         * @param isCallActive : boolean to check call connection.
         */
        void onPhoneCallActive(boolean isCallActive);

        /**
         * @brief Call event to handle audio source focus change for Alexa
         * @param action : action
         * @param activeEntertainment : active entertainment source
         */
        void onAlexaAudioFocusChange(int action, int activeEntertainment);
    }

    /**
     * @brief Interface for audio manager settings callback methods
     */
    public interface IAudioManagerSettingsCallback {
        /**
         * Callback for requesting change in Audio settings
         */
        void onRequestChangeAudioSetting(int category, int value);
    }
}