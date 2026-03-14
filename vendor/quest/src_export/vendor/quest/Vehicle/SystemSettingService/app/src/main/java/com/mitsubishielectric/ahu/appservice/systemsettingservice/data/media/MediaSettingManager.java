/**
 * @file MediaSettingManager.java
 * @brief This class interacts with Media Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.media;

import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Arrays;
import java.util.HashMap;

/**
 * @brief MediaSettingManager class interacts with Media Service.
 */
public class MediaSettingManager extends IMediaSettingsListener.Stub implements ServiceConnection {

    /**
     * Member variable to hold the static instance of MediaSettingManager.
     */
    private static final MediaSettingManager MEDIA_SETTING_MANAGER = new MediaSettingManager();

    /**
     * Member variable to hold the Media service package name.
     */
    private static final String MS_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.mediaservice";

    /**
     * Member variable to hold the Media service Class name.
     */
    private static final String MS_SERVICE =
            "com.mitsubishielectric.ahu.appservice.mediaservice.MediaService";

    /**
     * Constant to hold the message Media Service -.
     */
    private static final String MEDIA_SERVICE = "Media Service - ";

    /**
     * Constant to hold the message Volume.
     */
    private static final String VOLUME = "Volume";

    /**
     * Constant to keep KEY_UP value.
     */
    private static final int KEY_UP = 1;

    /**
     * Instance of IMediaSettingsInterface.
     */
    private IMediaSettingsInterface mMediaSettingsInterface = null;

    /**
     * Instance of IMediaSettingsInterface.
     */
    private IMediaServiceInterface mMediaInterface = null;

    /**
     * Variable to store object of IMediaServiceCallback.
     */
    private IMediaServiceCallback mMediaServiceCallback = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of hash map containing kind and value
     */
    private HashMap<Integer, Integer> mProprtyValue = new HashMap<>();

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Default constructor
     */
    private MediaSettingManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of MediaSettingManager.
     * @return MediaSettingManager : Instance of MediaSettingManager.
     */
    public static MediaSettingManager getInstance() {
        entryLog();
        exitLog();
        return MEDIA_SETTING_MANAGER;
    }


    /**
     * @brief Method to Bind with Media service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        entryLog();
        mContext = context;
        if (mMediaServiceCallback == null) {
            setDefaultVolumeLevel();
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(MS_PACKAGE, MS_SERVICE);
            extSrvMngIntent.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                    DEFAULT_BUNDLE_INT_VALUE);
            log("MediaSettingManager class name", MS_PACKAGE + MS_SERVICE);
            if (context.bindService(extSrvMngIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_BINDING_FAILED);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_ALREADY_CONNECTED);
        }
        exitLog();
    }

    /**
     * @brief Method will call Media Service connected.
     * @param componentName : Component Name.
     * @param iBinder : Binder
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        mMediaServiceCallback = IMediaServiceCallback.Stub.asInterface(iBinder);
        try {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .MEDIA_SETTING_MANAGER_ON_SERVICE_CONNECTED);
            mMediaServiceCallback.registerSettingsAsyncConnection(this);
            mMediaSettingsInterface = mMediaServiceCallback.getSettingsSyncConnection();
            mMediaInterface = mMediaServiceCallback.getSyncConnection();
            mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_CONNECTED);
            mMediaSettingsInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_VEH_VOL_ADJ_GET);
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_INTERFACE_NOT_FOUND,
                    remoteException.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Method will call once Media Service disconnected.
     * @param componentName : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        mMediaServiceCallback = null;
        mMediaSettingsInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to set property value to respective property using Media Service.
     */
    public void setDefaultVolumeLevel() {
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                .VOLUME_MEDIA, SystemSettingServiceConstant.INVALID_INT_VALUE);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                .VOLUME_PHONE, SystemSettingServiceConstant.INVALID_INT_VALUE);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                .VOLUME_VOICE, SystemSettingServiceConstant.INVALID_INT_VALUE);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                .VOLUME_NAVIGATION, SystemSettingServiceConstant.INVALID_INT_VALUE);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                .VOLUME_RINGTONE, SystemSettingServiceConstant.INVALID_INT_VALUE);
    }

    /**
     * @brief Method to set property value to respective property using Media Service.
     * @param settingId : Property id.
     * @param settingValue : current value.
     */
    public void setProperty(int settingId, int settingValue) {
        entryLog();
        if (mMediaSettingsInterface == null) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .MEDIA_SETTING_MANAGER_SET_PROPERTY_MEDIA_SETTING_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        if (mMediaSettingsInterface != null) {
            switch (settingId) {
                case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE:
                    try {
                        mMediaSettingsInterface.setBalanceSettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_BALANCE_FADE_BALANCE, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE:
                    try {
                        mMediaSettingsInterface.setFadeSettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_BALANCE_FADE_FADE, remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT:
                    try {
                        mMediaSettingsInterface.setBalancePixelPosition(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                        .MEDIA_SERVICE_SET_BALANCE_FADE_BALANCE_AXIS_POINT,
                                remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT:
                    try {
                        mMediaSettingsInterface.setFadePixelPosition(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                        .MEDIA_SERVICE_SET_BALANCE_FADE_FADE_AXIS_POINT,
                                remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS:
                    try {
                        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(KEY_UP,
                                settingValue);
                        mMediaSettingsInterface.setEqualizerBassSettings(soundSettingAdjust);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_EQUALIZER_BASS, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE:
                    try {
                        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(KEY_UP,
                                settingValue);
                        mMediaSettingsInterface.setEqualizerMiddleSettings(soundSettingAdjust);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_EQUALIZER_MIDDLE, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE:
                    try {
                        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(KEY_UP,
                                settingValue);
                        mMediaSettingsInterface.setEqualizerTrebleSettings(soundSettingAdjust);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_EQUALIZER_TERBLE, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
                    try {
                        mMediaSettingsInterface.setSpeedAdjustedVolumeSettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_SPEED_ADJUSTED_VOLUME, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
                    try {
                        mMediaSettingsInterface.setSurroundSoundSettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_SURROUND_SOUND, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.LOUDNESS:
                    try {
                        mMediaSettingsInterface.setLoudnessSettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_SET_LOUDNESS,
                                remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
                    try {
                        SoundSettingAdjust soundSettingAdjust = new SoundSettingAdjust(KEY_UP,
                                settingValue);
                        mMediaSettingsInterface.setAuxVolumeOffsetSettings(soundSettingAdjust);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_AUX_VOLUME_OFFSET, remoteException.getMessage());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
                    try {
                        mMediaSettingsInterface.setAutoPlaySettings(settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_SET_AUTO_PLAY,
                                remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA:
                    try {
                        int[] mVolume = {settingValue, SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE};
                        VolumeData volumeData = new VolumeData(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
                                mVolume, Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET);
                        mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);
                        TraceLog.log(Log.INFO, "VOLUME", "Set Media Volume" + settingValue);
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_MEDIA_VALUE, settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_MEDIA, remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VOLUME_PHONE:
                    try {
                        int[] mVolume = {SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE, settingValue,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE};
                        VolumeData volumeData = new VolumeData(AudioModeManager.VOLUME_GROUP_PHONE,
                                mVolume, Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET);
                        mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);

                        TraceLog.log(VOLUME, "Set Phone Volume" + settingValue);
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_PHONE_VALUE, settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_PHONE, remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION:
                    try {
                        int[] mVolume = {SystemSettingServiceConstant.INVALID_INT_VALUE, settingValue,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE};
                        VolumeData volumeData = new VolumeData(AudioModeManager.VOLUME_GROUP_NAVIGATION,
                                mVolume, Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET);
                        mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);
                        TraceLog.log(VOLUME, "Set Navi Volume" + settingValue);
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_NAVIGATION_VALUE, settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_NAVIGATION, remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VOLUME_VOICE:
                    try {
                        int[] mVolume = {SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE, settingValue,
                            SystemSettingServiceConstant.INVALID_INT_VALUE};
                        VolumeData volumeData = new VolumeData(AudioModeManager.VOLUME_GROUP_VR,
                                mVolume, Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET);
                        mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);
                        TraceLog.log(VOLUME, "Set Voice Volume" + settingValue);
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_VOICE_VALUE, settingValue);

                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SET_VOLUME_VOICE, remoteException.getMessage());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE:
                    try {
                        int[] mVolume = {SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE,
                            SystemSettingServiceConstant.INVALID_INT_VALUE, settingValue};
                        VolumeData volumeData = new VolumeData(AudioModeManager.VOLUME_GROUP_RINGTONE,
                                mVolume, Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET);
                        mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);
                        TraceLog.log("Volume", "Set Ringtone Volume" + settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_REQ_VEH_VOL_ADJ_SET_REMOTE_EXCEPTION);
                    }
                    break;

                default:
                    break;
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.MEDIA_SERVICE_INTERFACE_NULL);
        }

        exitLog();
    }

    /**
     * @brief Method to get current value for individual property via Media Service.
     * @param settingId : property Id.
     * @return int : current value.
     */
    public int getProperty(int settingId) {
        entryLog();
        if (mMediaSettingsInterface == null) {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .MEDIA_SETTING_MANAGER_GET_PROPERTY_MEDIA_SETTING_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        int currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getBalanceFadeSettings().getBalance();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_BALANCE_FADE_BALANCE, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;

                }
                break;
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getBalanceFadeSettings().getFade();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_BALANCE_FADE_FADE, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;

                }
                break;
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT:

                if (mMediaSettingsInterface != null) {

                    try {
                        currentValue = (int) mMediaSettingsInterface.getBalanceFadeSettings()
                                .getBalancePixelPosition();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                        .MEDIA_SERVICE_GET_BALANCE_FADE_BALANCE_AXIS_POINT,
                                remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;

                }

                break;
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = (int) mMediaSettingsInterface.getBalanceFadeSettings()
                                .getFadePixelPosition();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                        .MEDIA_SERVICE_GET_BALANCE_FADE_FADE_AXIS_POINT,
                                remoteException.getMessage());

                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;

                }
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getEqualizerSettings().getBass();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_EQUALIZER_BASS, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;

                }
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getEqualizerSettings().getMiddle();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_EQUALIZER_MIDDLE, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getEqualizerSettings().getTreble();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_EQUALIZER_TERBLE, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getSpeedAdjustedVolumeSettings();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_SPEED_ADJUSTED_VOLUME, remoteException.getMessage());
                    }
                } else {
                    currentValue = VsmServiceInterfaceConstants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getSurroundSoundSettings();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_SURROUND_SOUND, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ONE_VALUE;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.LOUDNESS:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getLoudnessSettings();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_GET_LOUDNESS,
                                remoteException.getMessage());
                    }
                } else {
                    currentValue = VsmServiceInterfaceConstants.LoudnessStatus.LOUDNESS_OFF;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getAuxVolumeOffsetSettings();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_GET_AUX_VOLUME_OFFSET, remoteException.getMessage());
                    }
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:

                if (mMediaSettingsInterface != null) {
                    try {
                        currentValue = mMediaSettingsInterface.getAutoPlaySettings();
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.MEDIA_SERVICE_GET_AUTO_PLAY,
                                remoteException.getMessage());
                    }
                } else {
                    currentValue = VsmServiceInterfaceConstants.AutoPlayStatus.AUTO_PLAY_ON;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY:

                int currentSource = Constants.SourceType.NONE;
                try {
                    if (mMediaInterface != null) {
                        currentSource = mMediaInterface.getCurrentSource();
                    }
                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .MEDIA_SERVICE_PROXI_AUX_AVAILABILITY, e.getMessage());
                }
                currentValue = VsmServiceInterfaceConstants.CommonProxy.ABSENT;
                if (currentSource == Constants.SourceType.AUX) {
                    currentValue = VsmServiceInterfaceConstants.CommonProxy.PRESENT;
                }

                break;
            case VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA:

                if (mMediaSettingsInterface != null) {
                    currentValue = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA);
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .MEDIA_SERVICE_GET_MEDIA_SETTING_INTERFACE_NULL);
                }

                TraceLog.log(Log.INFO, "VOLUME", "Get Media Volume" + currentValue);
                mLoggerInstance.info(SystemSettingServiceLogId
                        .MEDIA_SERVICE_GET_MEDIA_VOLUME, currentValue);
                break;

            case VsmServiceInterfaceConstants.Kind.VOLUME_PHONE:

                if (mMediaSettingsInterface != null) {
                    currentValue = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE);
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .MEDIA_SERVICE_GET_MEDIA_SETTING_INTERFACE_NULL);
                }
                TraceLog.log(Log.INFO, "VOLUME", "Get Phone Volume" + currentValue);
                mLoggerInstance.info(SystemSettingServiceLogId
                        .MEDIA_SERVICE_GET_PHONE_VOLUME, currentValue);
                break;

            case VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION:

                if (mMediaSettingsInterface != null) {
                    currentValue = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION);
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .MEDIA_SERVICE_GET_MEDIA_SETTING_INTERFACE_NULL);
                }
                TraceLog.log(Log.INFO, "VOLUME", "Get Navi Volume" + currentValue);
                mLoggerInstance.info(SystemSettingServiceLogId
                        .MEDIA_SERVICE_GET_NAVI_VOLUME, currentValue);

                break;

            case VsmServiceInterfaceConstants.Kind.VOLUME_VOICE:

                if (mMediaSettingsInterface != null) {
                    currentValue = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE);
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .MEDIA_SERVICE_GET_MEDIA_SETTING_INTERFACE_NULL);
                }
                TraceLog.log(Log.INFO, "VOLUME", "Get Voice Volume" + currentValue);
                mLoggerInstance.info(SystemSettingServiceLogId
                        .MEDIA_SERVICE_GET_VOICE_VOLUME, currentValue);
                break;

            case VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE:

                if (mMediaSettingsInterface != null) {
                    currentValue = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE);
                } else {
                    currentValue = SystemSettingServiceConstant.DEFAULT_AUDIO_ZERO_VALUE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .MEDIA_SERVICE_GET_MEDIA_SETTING_INTERFACE_NULL);
                }
                TraceLog.log("Volume", "Get Ringtone Volume" + currentValue);
                break;


            case VsmServiceInterfaceConstants.Kind.FADE:
                if (!isOptionAvailable(VsmServiceInterfaceConstants.Kind.FADE)) {
                    currentValue = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE;
                } else {
                    currentValue = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE;
                }
                TraceLog.log(Log.INFO, "STRADA", "Fade value: " + currentValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY:
                if (mMediaSettingsInterface != null) {
                    try {
                        boolean isEnabled = mMediaSettingsInterface.getCurrentSettings()
                                .getSurroundSoundAvailableValue();
                        currentValue = isEnabled ? VsmServiceInterfaceConstants.SurroundStatus
                                .AVAILABLE : VsmServiceInterfaceConstants.SurroundStatus.NOT_AVAILABLE;
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "SS MSM-availability get value"
                                + currentValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .MEDIA_SERVICE_SS_AVAILABILITY_REMOTE_EXCEPTION);
                    }
                } else {
                    currentValue = VsmServiceInterfaceConstants.SurroundStatus.NOT_AVAILABLE;
                }
                break;

            default:
                break;

        }

        exitLog();
        return currentValue;
    }

    /**
     * @brief Notification of balance fade settings change to HMI.
     * @param balanceFadeVal : balanceFade object with values.
     */
    @Override
    public void notifyBalanceFadeStatus(BalanceFadeValues balanceFadeVal) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_BALANCE, balanceFadeVal.getBalance());
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_FADE, balanceFadeVal.getFade());
        exitLog();
    }

    /**
     * @brief Notification of Equalizer settings change to HMI.
     * @param equalizerVal : equalizer object with values.
     */
    @Override
    public void notifyEqualizerStatus(EqualizerValues equalizerVal) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .EQUALIZER_BASS, equalizerVal.getBass());
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .EQUALIZER_MIDDLE, equalizerVal.getMiddle());
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .EQUALIZER_TERBLE, equalizerVal.getTreble());
        exitLog();
    }

    /**
     * @brief Notification of Speed Adjusted Volume setting change to HMI.
     * @param speedAdjustedVol : Speed Adjusted volume.
     */
    @Override
    public void notifySpeedAdjustedVolStatus(int speedAdjustedVol) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .SPEED_ADJUSTED_VOLUME, speedAdjustedVol);
        exitLog();
    }

    /**
     * @brief Notification of Aux Volume Offset setting change to HMI.
     * @param auxVolOffset : AuxVolumeOffset Value.
     */
    @Override
    public void notifyAuxVolOffsetStatus(int auxVolOffset) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .AUX_VOLUME_OFFSET, auxVolOffset);
        exitLog();
    }

    /**
     * @brief Notification of Aux Volume Offset availability change to HMI.
     * @param sourceType : SourceType Value.
     */
    public void notifySourceChange(int sourceType) throws RemoteException {
        entryLog();
        if (sourceType == Constants.SourceType.AUX) {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_AUX_AVAILABILITY, VsmServiceInterfaceConstants.CommonProxy.PRESENT);
            mProprtyValue.put(VsmServiceInterfaceConstants
                    .Kind.PROXI_AUX_AVAILABILITY, VsmServiceInterfaceConstants.CommonProxy.PRESENT);
        } else {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_AUX_AVAILABILITY, VsmServiceInterfaceConstants.CommonProxy.ABSENT);
            mProprtyValue.put(VsmServiceInterfaceConstants
                    .Kind.PROXI_AUX_AVAILABILITY, VsmServiceInterfaceConstants.CommonProxy.ABSENT);
        }
        exitLog();
    }

    /**
     * @brief Notification of Surround Sound setting change to HMI.
     * @param surroundStatus : Surround Sound value.
     */
    @Override
    public void notifySurroundSoundStatus(int surroundStatus) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .SURROUND_SOUND, surroundStatus);
        exitLog();
    }

    /**
     * @brief Notification of Auto Play setting change to HMI.
     * @param autoPlayStatus : Auto Play Status value.
     */
    @Override
    public void notifyAutoPlayStatus(int autoPlayStatus) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .AUTO_PLAY, autoPlayStatus);
        exitLog();
    }

    /**
     * @brief Notification of Radio Off With Door setting change to HMI.
     * @param radioDoorStatus : Radio Door Status Value.
     */
    @Override
    public void notifyRadioOffWithDoorStatus(int radioDoorStatus) throws RemoteException {
        entryLog();
        exitLog();
    }

    /**
     * @brief Notification of auto radio status change to HMI.
     * @param radioStatus : Radio Status Value.
     */
    @Override
    public void notifyAutoOnRadioStatus(int radioStatus) throws RemoteException {
        entryLog();
        exitLog();
    }

    /**
     * @brief Notification of Loudness status change to HMI.
     * @param loudnessStatus : Loudness Status Value.
     */
    @Override
    public void notifyLoudnessStatus(int loudnessStatus) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .LOUDNESS, loudnessStatus);
        exitLog();
    }

    /**
     * @brief Notification of Volume Adjustment change to HMI.
     * @param volumeGroup : VolumeGroup Value
     * @param volumeLevel : VolumeLevel value
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void notifyVolumeAdjustment(int volumeGroup, int volumeLevel) throws RemoteException {
        entryLog();
        exitLog();

    }

    /**
     * @brief Notification of Surround sound availibility to HMI.
     * @param isEnabled : surround sound availability
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void onSurroundSoundAvailabilityChange(boolean isEnabled) throws RemoteException {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .MEDIA_SERVICE_SURROUND_SOUND_AVAILABILITY, isEnabled);
        int surroundSoundAvailability = isEnabled ? VsmServiceInterfaceConstants.CommonProxy
                .PRESENT : VsmServiceInterfaceConstants.CommonProxy.ABSENT;
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .SURROUND_SOUND_AVAILABILITY, surroundSoundAvailability);
        exitLog();
    }

    /**
     * @brief Notification All Volume Level change to HMI.
     * @param volumeData : VolumeData
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void notifyAllVolumeLevel(VolumeData volumeData) throws RemoteException {
        entryLog();
        int mRequestId = volumeData.getRequestId();
        int[] mVolume = volumeData.getVolume();

        mLoggerInstance.info(SystemSettingServiceLogId
                .MEDIA_SERVICE_NOTIFY_VOLUME_LEVEL_REQUESTID, mRequestId);
        mLoggerInstance.info(SystemSettingServiceLogId
                .MEDIA_SERVICE_NOTIFY_VOLUME_LEVEL_VOLUMEGROUP, mRequestId);

        if (mVolume != null) {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .MEDIA_SERVICE_NOTIFY_VOLUME_LEVEL, Arrays.toString(mVolume));

            if (mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_GET) {
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_MEDIA, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_PHONE, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_VOICE, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_NAVIGATION, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_RINGTONE, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
                SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_MEDIA, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_PHONE, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_VOICE, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_NAVIGATION, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .VOLUME_RINGTONE, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
            } else {

                int temp = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_MEDIA, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                if (temp != mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]
                        && mRequestId != Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                } else if (temp != mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA_ACK, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                } else if (temp == mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA, mVolume[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT]);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                int phoneTemp = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_PHONE, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                if (phoneTemp != mVolume[AudioModeManager.VOLUME_GROUP_PHONE]
                        && mRequestId != Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                } else if (phoneTemp != mVolume[AudioModeManager.VOLUME_GROUP_PHONE]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE_ACK, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                } else if (phoneTemp == mVolume[AudioModeManager.VOLUME_GROUP_PHONE]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE, mVolume[AudioModeManager.VOLUME_GROUP_PHONE]);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                int vrTemp = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_VOICE, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                if (vrTemp != mVolume[AudioModeManager.VOLUME_GROUP_VR]
                        && mRequestId != Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                } else if (vrTemp != mVolume[AudioModeManager.VOLUME_GROUP_VR]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE_ACK, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                } else if (vrTemp == mVolume[AudioModeManager.VOLUME_GROUP_VR]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE, mVolume[AudioModeManager.VOLUME_GROUP_VR]);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }

                int navTemp = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_NAVIGATION, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                if (navTemp != mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]
                        && mRequestId != Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                } else if (navTemp != mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION_ACK, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                } else if (navTemp == mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION, mVolume[AudioModeManager.VOLUME_GROUP_NAVIGATION]);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }

                int ringTemp = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE);
                mProprtyValue.put(VsmServiceInterfaceConstants.Kind
                        .VOLUME_RINGTONE, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
                if (ringTemp != mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]
                        && mRequestId != Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
                } else if (ringTemp != mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE_ACK, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
                } else if (ringTemp == mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]
                        && mRequestId == Constants.VolumeRequest.REQ_VEH_VOL_ADJ_SET) {
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE, mVolume[AudioModeManager.VOLUME_GROUP_RINGTONE]);
                } else {
                    TraceLog.log(Log.INFO, "ringTemp", " VALUE : " + ringTemp);
                }
            }
        }

        exitLog();
    }

    /**
     * @brief Method to check whether Audio options are available or not.
     * @param settingsId : Integer type.
     * @return boolean : option available status
     */
    public boolean isOptionAvailable(int settingsId) {
        entryLog();
        boolean status = false;
        if (mMediaSettingsInterface != null) {
            try {
                switch (settingsId) {
                    case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.BALANCE_AND_FADE);
                        break;

                    case VsmServiceInterfaceConstants.Kind.EQUALIZER:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.EQUALIZER);
                        break;

                    case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.SPEED_ADJUSTED_VOL);
                        break;

                    case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.SURROUND_SOUND);
                        break;

                    case VsmServiceInterfaceConstants.Kind.LOUDNESS:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.LOUDNESS);
                        break;

                    case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.AUX_VOLUME_OFFSET);
                        break;

                    case VsmServiceInterfaceConstants.Kind.BALANCE:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.BALANCE);
                        break;

                    case VsmServiceInterfaceConstants.Kind.FADE:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.FADE);
                        break;

                    case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.AUTO_ON_RADIO);
                        break;

                    case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                        status = mMediaSettingsInterface.isSettingAbsent(Constants.SettingsId.RADIO_OFF_WITH_DOOR);
                        break;

                    default:
                        mLoggerInstance.info(SystemSettingServiceLogId.MEDIA_SERVICE_INVALID_VOLUME_GROUP);
                        break;
                }

            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .MEDIA_SERVICE_INVALID_VOLUME_GROUP_REMOTE_EXCEPTION);
            }
        }
        return status;
    }

    /**
     * @brief Method to get all volume level from MediaService.
     */
    public void getAllVolumeLevel() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .MEDIA_SERVICE_GET_ALL_VOLUME_LEVEL);
        try {
            if (mMediaSettingsInterface != null) {
                mMediaSettingsInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_VEH_VOL_ADJ_GET);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "MediaSettingManager mMediaSettingsInterface is null");
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .MEDIA_SERVICE_INTERFACE_NOT_FOUND_EXCEPTION);
        }
        exitLog();
    }


}