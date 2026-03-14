/**
 * @file        MediaHmiSettingsServiceInterface.java
 * @brief       This file contains the media settings service interface method implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Map;

/**
 * @brief   Implementation for MediaHmiSettingsServiceInterface class.
 *          MediaHmiSettingsServiceInterface contains the implementations required for communication
 *          with service.
 */
public class MediaHmiSettingsServiceInterface {
    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IMediaSettingsInterface.
     */
    private IMediaSettingsInterface mMediaSettingsInterface;
    /**
     * Variable to store object of MediaHmiData
     */
    private MediaHmiData mMediaHmiData;

    /**
     * Boolean  is Handler thread Started or not
     */
    private boolean mMediaSettingHandlerStarted = false;

    /**
     * Async task handler to process hmi async requests to service
     */
    private Handler mAsyncTaskHandler;

    /**
     * @brief MediaHmiServiceInterface constructor
     * @param mediaHmiData : object of MediaHmiData
     */
    public MediaHmiSettingsServiceInterface(MediaHmiData mediaHmiData) {
        mMediaHmiData = mediaHmiData;
    }

    /**
     * @brief Method for initialize MediaHmiServiceInterface Object.
     * @param mediaSettingsInterface : Object of IMediaSettingsInterface
     */
    public void initialize(IMediaSettingsInterface mediaSettingsInterface) {
        mMediaSettingsInterface = mediaSettingsInterface;
        if (!mMediaSettingHandlerStarted) {
            startAsyncTaskHandler();
        } else {
            TraceLog.log(Log.WARN, TAG,
                    "initialize : mAsyncTaskHandler already started");
        }
    }

    /**
     * @brief Method for fetching initial settings data from service
     * @return MediaSettingsValues : current settings values
     * @exception RemoteException : Remote exception from the media service.
     */
    public MediaSettingsValues getCurrentSettings() {
        TraceLog.entryLog();
        MediaSettingsValues mediaSettingsValues = null;
        try {
            if (mMediaSettingsInterface != null) {
                mediaSettingsValues = mMediaSettingsInterface.getCurrentSettings();
                mMediaHmiData.setCurrentSettings(mediaSettingsValues);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getCurrentSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentSettings: ", e);
        }
        TraceLog.exitLog();
        return mediaSettingsValues;
    }

    /**
     * @brief Method to get surround sound settings status
     * @return int : settingsStatus
     */
    public int getSurroundSoundSetting() {
        TraceLog.entryLog();
        int surroundSoundStatus = Constants.SurroundStatus.NOT_AVAILABLE;
        try {
            if (mMediaSettingsInterface != null) {
                surroundSoundStatus = mMediaSettingsInterface.getSurroundSoundSettings();
                mMediaHmiData.setSurroundSoundSettings(surroundSoundStatus);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getSurroundSoundSetting: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSurroundSoundSetting: ", e);
        }
        TraceLog.exitLog();
        return surroundSoundStatus;
    }

    /**
     * @brief Method to change the surround sound settings
     * @param settingsStatus : surround sound settings status
     */
    public void setSurroundSoundSettings(int settingsStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SURROUND_SOUND_SETTINGS,
                settingsStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Speed Adjust Volume settings
     * @return int : settingsStatus
     */
    public int getSpeedAdjustVolSettings() {
        TraceLog.entryLog();
        int speedAdjustedStatus = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF;
        try {
            if (mMediaSettingsInterface != null) {
                speedAdjustedStatus = mMediaSettingsInterface.getSpeedAdjustedVolumeSettings();
                mMediaHmiData.setSpeedAdjustedVolSetting(speedAdjustedStatus);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getSpeedAdjustVolSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSpeedAdjustVolSettings: ", e);
        }
        TraceLog.exitLog();
        return speedAdjustedStatus;
    }

    /**
     * @brief Method to change the Speed Adjust Volume settings
     * @param settingsStatus : Speed Adjust Volume settings
     */
    public void setSpeedAdjustVolSettings(int settingsStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS,
                settingsStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Balance/Fade settings.
     * @return BalanceFadeValues : Balance/Fade values
     * @exception RemoteException  : Remote exception
     */
    public BalanceFadeValues getBalanceFadeSettings() {
        TraceLog.entryLog();
        BalanceFadeValues balanceFadeValues = null;
        try {
            if (mMediaSettingsInterface != null) {
                balanceFadeValues = mMediaSettingsInterface.getBalanceFadeSettings();
                mMediaHmiData.setBalanceFadeSettings(balanceFadeValues);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getBalanceFadeSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getBalanceFadeSettings: ", e);
        }
        TraceLog.exitLog();
        return balanceFadeValues;
    }

    /**
     * @brief Method to set the Balance/Fade settings.
     * @param balanceFadeValue : Balance/Fade values
     */
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValue) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_BALANCE_FADE,
                balanceFadeValue
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get equalizer values
     * @return EqualizerValues : EqualizerValues
     * @exception RemoteException  : remote exception
     */
    public EqualizerValues getEqualizerSettings() {
        TraceLog.entryLog();
        EqualizerValues equalizerValues = null;
        try {
            if (mMediaSettingsInterface != null) {
                equalizerValues = mMediaSettingsInterface.getEqualizerSettings();
                mMediaHmiData.setEqualizerValues(equalizerValues);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getEqualizerSettings : mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getEqualizerSettings : ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "getEqualizerSettings :" + equalizerValues);
        TraceLog.exitLog();
        return equalizerValues;
    }

    /**
     * @brief Method to get current aux volume offset
     * @return int : volume offset
     * @exception RemoteException : remote exception
     */
    public int getAuxVolOffsetSettings() {
        TraceLog.entryLog();
        int auxVolumeOffset = MediaConstants.CONST_ZERO;
        try {
            if (mMediaSettingsInterface != null) {
                auxVolumeOffset = mMediaSettingsInterface.getAuxVolumeOffsetSettings();
                mMediaHmiData.setAuxVolumeOffset(auxVolumeOffset);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getAuxVolOffsetSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAuxVolOffsetSettings: ", e);
        }
        TraceLog.exitLog();
        return auxVolumeOffset;
    }

    /**
     * @brief Method to get audio setting pesent/absent status
     * @param setting : setting item
     * @return boolean : audio setting pesent/absent status
     * @exception RemoteException : remote exception
     */
    public boolean isSettingAbsent(int setting) {
        TraceLog.entryLog();
        boolean isAbsent = true;
        Map settingList;
        try {
            if (mMediaSettingsInterface != null) {
                settingList = mMediaSettingsInterface.getSettingsPresence();
                if (settingList != null && !settingList.isEmpty()) {
                    isAbsent = (boolean) settingList.get(setting);
                    TraceLog.log(Log.INFO, TAG,
                            "settingList isSettingAbsent : " + settingList);
                } else {
                    TraceLog.log(Log.WARN, TAG,
                            "settingList isSettingAbsent is null");
                }
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "isSettingAbsent: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isSettingAbsent: ", e);
        }
        TraceLog.exitLog();
        return isAbsent;
    }

    /**
     * @brief Method to get audio setting presence status
     * @return Map : audio setting presence status
     * @exception RemoteException : remote exception
     */
    public Map getSettingsPresence() {
        TraceLog.entryLog();
        Map settingList = new HashMap();
        try {
            if (mMediaSettingsInterface != null) {
                settingList = mMediaSettingsInterface.getSettingsPresence();
                if (settingList != null && !settingList.isEmpty()) {
                    TraceLog.log(Log.INFO, TAG,
                            "settingList getSettingsPresence : " + settingList);
                } else {
                    TraceLog.log(Log.WARN, TAG,
                            "settingList getSettingsPresence is null");
                }
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "isSettingAbsent: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isSettingAbsent: ", e);
        }
        TraceLog.exitLog();
        return settingList;
    }

    /**
     * @brief Method to set equalizer bass value
     * @param level : current level
     */
    public void setEqualizerBassSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS,
                level);
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer middle value
     * @param level : current level
     */
    public void setEqualizerMiddleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE,
                level);
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer treble value
     * @param level : current level
     */
    public void setEqualizerTrebleSettings(SoundSettingAdjust level) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE,
                level);
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set aux offset values
     * @param auxVolOffset : volume offset
     */
    public void setAuxVolOffsetSettings(SoundSettingAdjust auxVolOffset) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET,
                auxVolOffset);
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings status
     * @param settingsStatus :auto radio settings status
     */
    public void setAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_AUTO_RADIO_ON_SETTINGS,
                settingsStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int :auto radio settings status
     */
    public int getAutoRadioSettings() {
        TraceLog.entryLog();
        int autoRadioValue = Constants.AutoRadioStatus.AUTO_RADIO_OFF;
        try {
            if (mMediaSettingsInterface != null) {
                autoRadioValue = mMediaSettingsInterface.getAutoOnRadioSettings();
                mMediaHmiData.setAutoRadioSettings(autoRadioValue);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getAutoRadioSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAutoRadioSettings: ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "getAutoRadioSettings:" + autoRadioValue);
        TraceLog.exitLog();
        return autoRadioValue;
    }

    /**
     * @brief Method to set volume adjustment value
     * @param volumeData : volume data
     */
    public void setVolumeGroupVolLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_VOLUME_LEVEL,
                volumeData);
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set loudness settings status
     * @param loudnessSettingsStatus :loudness settings status
     */
    public void setLoudnessSettings(int loudnessSettingsStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_LOUDNESS_ON_SETTINGS,
                loudnessSettingsStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the loudness settings status.
     * @return int :loudness settings status
     */
    public int getLoudnessSettings() {
        TraceLog.entryLog();
        int loudnessValue = Constants.LoudnessStatus.LOUDNESS_SETTING_OFF;
        try {
            if (mMediaSettingsInterface != null) {
                loudnessValue = mMediaSettingsInterface.getLoudnessSettings();
                mMediaHmiData.setLoudnessSettings(loudnessValue);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getLoudnessSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getLoudnessSettings: ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "getLoudnessSettings:" + loudnessValue);
        TraceLog.exitLog();
        return loudnessValue;
    }

    /**
     * @brief Method to set radio off with door settings status
     * @param settingsStatus :radio off with door settings status
     */
    public void setRadioOffWithDoorSettings(int settingsStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS,
                settingsStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto radio settings status.
     * @return int :auto radio settings status
     */
    public int getRadioOffWithDoorSettings() {
        TraceLog.entryLog();
        int radioOffWithDoorStatus = Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF;
        try {
            if (mMediaSettingsInterface != null) {
                radioOffWithDoorStatus = mMediaSettingsInterface.getRadioOffWithDoorSettings();
                mMediaHmiData.setRadioOffWithDoorSettings(radioOffWithDoorStatus);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getRadioOffWithDoorSettings: mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRadioOffWithDoorSettings: ", e);
        }
        TraceLog.exitLog();
        return radioOffWithDoorStatus;
    }

    /**
     * @brief Method to get all volume level
     * @param volumeCategory : volume category
     */
    public void getAllVolumeLevel(int volumeCategory) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(MediaConstants.MediaRequest
                .HMI_REQUEST_GET_ALL_VOLUME_LEVEL, volumeCategory);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto play settings status
     * @param autoPlayStatus :auto play settings status
     */
    public void setAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        Message message = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_AUTO_PLAY_SETTINGS,
                autoPlayStatus
        );
        mAsyncTaskHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the auto play settings status.
     * @return int :auto play settings status
     */
    public int getAutoPlaySettings() {
        TraceLog.entryLog();
        int autoPlayStatus = Constants.AutoPlayStatus.AUTO_PLAY_OFF;
        try {
            if (mMediaSettingsInterface != null) {
                autoPlayStatus = mMediaSettingsInterface.getAutoPlaySettings();
                mMediaHmiData.setAutoPlaySettings(autoPlayStatus);
            } else {
                TraceLog.log(Log.ERROR, TAG, "mMediaSettingsInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAutoPlaySettings: ", e);
        }
        TraceLog.exitLog();
        return autoPlayStatus;
    }

    /**
     * @brief Method to handle async tasks
     * @exception RemoteException : Remote exception
     */
    private void startAsyncTaskHandler() {
        TraceLog.entryLog();
        HandlerThread handlerThread = new HandlerThread("AsyncTaskHandler");
        handlerThread.start();
        mMediaSettingHandlerStarted = true;
        mAsyncTaskHandler = new Handler(handlerThread.getLooper()) {
            /**
             * @brief Message handler method
             * @param message : object of Message
             */
            @Override
            public void handleMessage(Message message) {
                TraceLog.entryLog();
                if (mMediaSettingsInterface == null || !mMediaHmiData.isServiceReady()) {
                    TraceLog.log(Log.ERROR, TAG,
                            "mMediaSettingsInterface is null or Service not ready");
                    return;
                }
                switch (message.what) {
                    case MediaConstants.MediaRequest.HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS:
                        int speedAdjustVolumeSettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG,
                                "Sent: HMI_REQUEST_SPEED_ADJUST_VOLUME_SETTINGS");
                        TraceLog.log(Log.INFO, TAG, "settingsStatus :"
                                + speedAdjustVolumeSettingsStatus);
                        try {
                            mMediaSettingsInterface
                                   .setSpeedAdjustedVolumeSettings(speedAdjustVolumeSettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("speedAdjustedVolume: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_SURROUND_SOUND_SETTINGS:
                        int surroundSoundSettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG,
                                "Sent: HMI_REQUEST_SURROUND_SOUND_SETTINGS");
                        TraceLog.log(Log.INFO, TAG, "settingsStatus : "
                                + surroundSoundSettingsStatus);
                        try {
                            mMediaSettingsInterface
                                    .setSurroundSoundSettings(surroundSoundSettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("surroundSound: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_BALANCE_FADE:
                        BalanceFadeValues balanceFadeValues = (BalanceFadeValues) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_SET_BALANCE_FADE");
                        TraceLog.log(Log.INFO, TAG, "BalanceFadeValues: "
                                + balanceFadeValues);
                        try {
                            mMediaSettingsInterface.setBalanceFadeSettings(balanceFadeValues);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("SetBalanceFadeSettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_AUTO_PLAY_SETTINGS:
                        int autoplaySettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_AUTO_PLAY_SETTINGS");
                        TraceLog.log(Log.INFO, TAG, "AutoplayValue : " + autoplaySettingsStatus);
                        try {
                            mMediaSettingsInterface.setAutoPlaySettings(autoplaySettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("SetAutoPlaySettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_AUTO_RADIO_ON_SETTINGS:
                        int autoRadioSettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_AUTO_RADIO_ON_SETTINGS");
                        TraceLog.log(Log.INFO, TAG, "AutoRadioValue : " + autoRadioSettingsStatus);
                        try {
                            mMediaSettingsInterface
                                    .setAutoOnRadioSettings(autoRadioSettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("SetAutoOnRadioSettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_LOUDNESS_ON_SETTINGS:
                        int loudnessSettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_LOUDNESS_ON_SETTINGS");
                        TraceLog.log(Log.INFO, TAG, "loudnessSettingsStatus : " + loudnessSettingsStatus);
                        try {
                            mMediaSettingsInterface
                                    .setLoudnessSettings(loudnessSettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("SetAutoOnRadioSettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS:
                        int radioOffSettingsStatus = (int) message.obj;
                        TraceLog.log(Log.DEBUG, TAG,
                                "Sent: HMI_REQUEST_RADIO_OFF_WITH_DOOR_SETTINGS"
                                        + radioOffSettingsStatus);
                        try {
                            mMediaSettingsInterface
                                    .setRadioOffWithDoorSettings(radioOffSettingsStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("S" + "etRadioOffWithDoorSettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_AUX_VOLUME_OFFSET:
                        SoundSettingAdjust auxVolOffset = (SoundSettingAdjust) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_AUX_VOLUME_OFFSET");
                        TraceLog.log(Log.INFO, TAG, "AuxVolume :" + auxVolOffset);
                        try {
                            mMediaSettingsInterface.setAuxVolumeOffsetSettings(auxVolOffset);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setAuxVolumeOffsetSettings: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_BASS:
                        SoundSettingAdjust equalizerBass = (SoundSettingAdjust) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_EQUALIZER_BASS");
                        TraceLog.log(Log.INFO, TAG, "equalizer_bass :" + equalizerBass);
                        try {
                            mMediaSettingsInterface.setEqualizerBassSettings(equalizerBass);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setEqualizerBass: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_MIDDLE:
                        SoundSettingAdjust equalizerMiddle = (SoundSettingAdjust) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_EQUALIZER_MIDDLE");
                        TraceLog.log(Log.INFO, TAG, "equalizer_middle :" + equalizerMiddle);
                        try {
                            mMediaSettingsInterface.setEqualizerMiddleSettings(equalizerMiddle);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setEqualizerMiddle: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_EQUALIZER_TREBLE:
                        SoundSettingAdjust equalizerTreble = (SoundSettingAdjust) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_EQUALIZER_TREBLE");
                        TraceLog.log(Log.INFO, TAG, "equalizer_treble :" + equalizerTreble);
                        try {
                            mMediaSettingsInterface.setEqualizerTrebleSettings(equalizerTreble);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setEqualizerTreble: ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_GET_ALL_VOLUME_LEVEL:
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_GET_ALL_VOLUME_LEVEL");
                        int volumeCategory = (int) message.obj;
                        try {
                            mMediaSettingsInterface.getAllVolumeLevel(volumeCategory);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("getAllVolumeLevel : ", e);
                        }
                        break;

                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_VOLUME_LEVEL:
                        VolumeData volumeData = (VolumeData) message.obj;
                        TraceLog.log(Log.DEBUG, TAG, "Sent: HMI_REQUEST_SET_VOLUME_LEVEL"
                                + volumeData);
                        try {
                            mMediaSettingsInterface.setVolumeGroupVolLevel(volumeData);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("S" + "etVolumeAdjustmentSettings: ", e);
                        }
                        break;

                    default:
                        TraceLog.log(Log.WARN, TAG, "Event not handled");
                        break;

                }
            }
        };
        TraceLog.exitLog();
    }
}
