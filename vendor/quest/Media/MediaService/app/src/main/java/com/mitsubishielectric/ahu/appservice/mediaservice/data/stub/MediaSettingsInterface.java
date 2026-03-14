/**
 * @file        MediaSettingsInterface.java
 * @brief       Interface for HMI to Settings API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.IntRange;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SettingsConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Interface for HMI to Settings API calls.
 */
public class MediaSettingsInterface extends IMediaSettingsInterface.Stub  {

    /**
     * Member variable for keeping the instance of MediaSettingsManager.
     */
    private final MediaSettingsManager mMediaSettingsManager =
            MediaSettingsManager.getMediaSettingsManager();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get context
     */
    MediaSettingsInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get surround sound status.
     * @return int : Surround status
     */
    @Override
    public int getSurroundSoundSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getSurroundSoundSettings();
    }

    /**
     * @brief Method to set surround sound status.
     * @param status : surround status
     */
    @Override
    public void setSurroundSoundSettings(@IntRange(from = Constants.SurroundStatus.NOT_AVAILABLE,
            to = Constants.SurroundStatus.AVAILABLE) int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setSurroundSoundSettings:" + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_SUR_SOUND, status);
        mMediaSettingsManager.setSurroundSoundSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get speed adjusted volume.
     * @return int : Speed adjusted volume
     */
    @Override
    public int getSpeedAdjustedVolumeSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getSpeedAdjustedVolumeSettings();
    }

    /**
     * @brief Method to set speed adjusted volume.
     * @param volume : speed adjusted volume
     */
    @Override
    public void setSpeedAdjustedVolumeSettings(@IntRange(from = Constants.SpeedAdjustedVol
            .SPEED_ADJUSTED_VOL_OFF,
            to = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE) int volume)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setSpeedAdjustedVolumeSettings:" + volume);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_SPEED_ADJ_VOL, volume);
        mMediaSettingsManager.setSpeedAdjustedVolumeSettings(volume);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get auto play settings.
     * @return int : Auto play status.
     */
    @Override
    public int getAutoPlaySettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getAutoPlaySettings();
    }

    /**
     * @brief Method to set auto play settings.
     * @param status : Auto play status
     */
    @Override
    public void setAutoPlaySettings(@IntRange(from = Constants.AutoPlayStatus.AUTO_PLAY_OFF,
            to = Constants.AutoPlayStatus.AUTO_PLAY_ON) int status)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setAutoPlaySettings:" + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_AUTO_PLAY, status);
        mMediaSettingsManager.setAutoPlaySettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer bass.
     * @param level : Bass level
     */
    @Override
    public void setEqualizerBassSettings(SoundSettingAdjust level) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setEqualizerBass(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer middle.
     * @param level : Middle level
     */
    @Override
    public void setEqualizerMiddleSettings(SoundSettingAdjust level) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setEqualizerMiddle(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set equalizer treble.
     * @param level : Treble level
     */
    @Override
    public void setEqualizerTrebleSettings(SoundSettingAdjust level) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setEqualizerTreble(level);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get equalizer values.
     * @return EqualizerValues : Equalizer values.
     */
    @Override
    public EqualizerValues getEqualizerSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getEqualizerValues();
    }

    /**
     * @brief Method to get balance and fade value.
     * @return BalanceFadeValues : Balance and fade values.
     */
    @Override
    public BalanceFadeValues getBalanceFadeSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getBalanceFadeValues();
    }

    /**
     * @brief Method to set balance and fade value.
     * @param balanceFadeValues : Balance and fade values
     */
    @Override
    public void setBalanceFadeSettings(BalanceFadeValues balanceFadeValues) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setBalanceFadeValues(balanceFadeValues);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set balance value.
     * @param balanceValue : Balance value
     */
    @Override
    public void setBalanceSettings(int balanceValue) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setBalanceValues(balanceValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set fade value.
     * @param fadeValue : Fade value
     */
    @Override
    public void setFadeSettings(int fadeValue) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setFadeValues(fadeValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set balance pixel position.
     * @param balancePixelPosition : balance pixel position
     */
    @Override
    public void setBalancePixelPosition(float balancePixelPosition) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setBalancePixelPosition(balancePixelPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set fade pixel position.
     * @param fadePixelPosition : fade pixel position
     */
    @Override
    public void setFadePixelPosition(float fadePixelPosition) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setFadePixelPosition(fadePixelPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get audio setting pesent/absent status
     * @param setting : setting item
     * @return boolean : audio setting pesent/absent status
     */
    @Override
    public boolean isSettingAbsent(int setting) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.isSettingAbsent(setting);
    }

    /**
     * @brief Method to get aux volume offset.
     * @return int : Aux volume offset.
     */
    @Override
    public int getAuxVolumeOffsetSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getAuxVolumeOffset();
    }

    /**
     * @brief Method to set aux volume offset.
     * @param auxVolOffset : Aux volume offset
     */
    @Override
    public void setAuxVolumeOffsetSettings(SoundSettingAdjust auxVolOffset) throws RemoteException {
        TraceLog.entryLog();
        mMediaSettingsManager.setAuxVolumeOffset(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio Off with door status.
     * @return int : Radio Off With Door Status value.
     */
    @Override
    public int getRadioOffWithDoorSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getRadioOffWithDoorSettings();
    }

    /**
     * @brief Method to set radio Off with door status.
     * @param status : Radio Off With Door Status value.
     */
    @Override
    public void setRadioOffWithDoorSettings(@IntRange(from = Constants.RadioOffWithDoorStatus
            .RADIO_OFF_WITH_DOOR_OFF,
            to = Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON) int status)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setRadioOffWithDoorSettings:" + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_RAD_OFF, status);
        mMediaSettingsManager.setRadioOffWithDoorSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get auto radio settings.
     * @return int : Auto radio settings.
     */
    @Override
    public int getAutoOnRadioSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getAutoOnRadioSettings();
    }

    /**
     * @brief Method to set auto radio settings.
     * @param status : Auto Radio Settings
     */
    @Override
    public void setAutoOnRadioSettings(@IntRange(from = Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
            to = Constants.AutoRadioStatus.AUTO_RADIO_ON) int status)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setAutoOnRadioSettings:" + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_AUTO_ON_RAD, status);
        mMediaSettingsManager.setAutoOnRadioSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set loudness status.
     * @param status : loudness value.
     */
    @Override
    public void setLoudnessSettings(@IntRange(from = Constants.LoudnessStatus
            .LOUDNESS_SETTING_OFF,
            to = Constants.LoudnessStatus.LOUDNESS_SETTING_ON) int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setLoudnessSettings:" + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_LOUDNESS, status);
        mMediaSettingsManager.setLoudnessSettings(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get loudness settings.
     * @return int : loudness settings.
     */
    @Override
    public int getLoudnessSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getLoudnessSettings();
    }

    /**
     * @brief Method to set volume adjustment features.
     * @param volumeGroup : volume adjustment kind.
     * @param value : volume adjustment value.
     */
    @Override
    public void setVolumeAdjustmentFeatures(@IntRange(from = AudioModeManager.VOLUME_GROUP_ENTERTAINMENT,
            to = AudioModeManager.VOLUME_GROUP_RINGTONE) int volumeGroup, int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setVolumeAdjustmentFeatures: volumeGroup :"
                + volumeGroup + "value : " + value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SETTINGS_INTERFACE_SET_VOL_ADJUST_FEATURES,
                new Integer[]{volumeGroup, value});
        int[] volumes = mMediaSettingsManager.getLastVolumes();
        volumes[volumeGroup] = value;
        VolumeData volumeData = new VolumeData(volumeGroup, volumes, Constants.VolumeRequest.REQ_UNKNOWN);
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get volume adjustment features.
     * @param volumeGroup : volume adjustment kind.
     * @return int : volume adjustment value.
     */
    @Override
    public int getVolumeAdjustmentFeatures(int volumeGroup) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getVolumeAdjustmentFeatures(volumeGroup);
    }

    /**
     * @brief Method to get settings configuration details.
     * @return SettingsConfig : Settings configurations
     */
    @Override
    public SettingsConfig getSettingsConfig() throws RemoteException {
        return null;
    }

    /**
     * @brief Method to get media settings values
     * @return MediaSettingsvalues : Media settings values
     */
    @Override
    public MediaSettingsValues getCurrentSettings() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getCurrentSettings();
    }

    /**
     * @brief Function to get all volume level
     * @param requestId  : requestId
     * @throws RemoteException : Handles RemoteException
     */
    @Override
    public void getAllVolumeLevel(int requestId) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaSettingsManager.getAllVolumeLevel(requestId);
    }

    /**
     * @brief Method to set volume level of volume group
     * @param volumeData : volumeData
     * @throws RemoteException : Handles RemoteException
     */
    @Override
    public void setVolumeGroupVolLevel(VolumeData volumeData) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMediaSettingsManager.setVolumeGroupVolLevel(volumeData);
    }

    /**
     * @brief Method to get audio settings status
     * @return HashMap : list of audio setting status
     */
    @Override
    public HashMap getSettingsPresence() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaSettingsManager.getSettingsPresence();
    }
}