/**
 * @file        SettingsNotifications.java
 * @brief       Used to pass the notifications to HMI by handler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.settings;

import android.os.Handler;
import androidx.annotation.IntRange;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Used to pass the notifications to HMI by handler.
 */
public class SettingsNotifications implements ISettingsNotifications {

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mMediaHandler;

    /**
     * @brief constructor to get media handler
     * @param mediaHandler media handler send notification back
     */
    public SettingsNotifications(Handler mediaHandler) {
        mMediaHandler = mediaHandler;
    }

    /**
     * @brief Notification of balance fade settings change to HMI.
     * @param balanceFadeVal : Balance and fade values.
     */
    @Override
    public void notifyBalanceFadeStatus(BalanceFadeValues balanceFadeVal) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.BALANCE_FADE_DATA, balanceFadeVal));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Equalizer settings change to HMI.
     * @param equalizerVal : Equalizer values.
     */
    @Override
    public void notifyEqualizerStatus(EqualizerValues equalizerVal) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.EQUALIZER_STATUS, equalizerVal));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Speed Adjusted Volume setting change to HMI.
     * @param speedAdjustedVol : Speed adjust volume.
     */
    @Override
    public void notifySpeedAdjustedVolStatus(@IntRange(from = Constants.SpeedAdjustedVol
            .SPEED_ADJUSTED_VOL_OFF,
            to = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE) int speedAdjustedVol) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.SPEED_ADJUSTED_VOL_STATUS, speedAdjustedVol));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Aux Volume Offset setting change to HMI.
     * @param auxVolOffset : Aux offset volume.
     */
    @Override
    public void notifyAuxVolOffsetStatus(@IntRange(from = Constants.AuxOffSetStatus.AUX_OFF_SET_OFF,
            to = Constants.AuxOffSetStatus.AUX_OFF_SET_ON) int auxVolOffset) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.AUX_VOLUME_OFFSET_STATUS, auxVolOffset));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Surround Sound setting change to HMI.
     * @param surroundStatus : Surround sound status.
     */
    @Override
    public void notifySurroundSoundStatus(@IntRange(from = Constants.SurroundStatus.NOT_AVAILABLE,
            to = Constants.SurroundStatus.AVAILABLE) int surroundStatus) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.SURROUND_SOUND_STATUS, surroundStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Auto Play setting change to HMI.
     * @param autoPlayStatus : Auto play status.
     */
    @Override
    public void notifyAutoPlayStatus(@IntRange(from = Constants.AutoPlayStatus.AUTO_PLAY_OFF,
            to = Constants.AutoPlayStatus.AUTO_PLAY_ON) int autoPlayStatus) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.AUTO_PLAY_STATUS, autoPlayStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of Radio Off With Door setting change to HMI.
     * @param radioDoorStatus : Radio off with door status value.
     */
    @Override
    public void notifyRadioOffWithDoorStatus(@IntRange(from = Constants.RadioOffWithDoorStatus
            .RADIO_OFF_WITH_DOOR_OFF,
            to = Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON) int radioDoorStatus) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.RADIO_OFF_DOOR_STATUS, radioDoorStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of auto radio status change to HMI.
     * @param radioStatus : auto radio status value.
     */
    @Override
    public void notifyAutoOnRadioStatus(@IntRange(from = Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
            to = Constants.AutoRadioStatus.AUTO_RADIO_ON) int radioStatus) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.AUTO_ON_RADIO_STATUS, radioStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of loudness status change to HMI.
     * @param loudnessValue : loudness status.
     */
    @Override
    public void notifyLoudnessStatus(@IntRange(from = Constants.LoudnessStatus.LOUDNESS_SETTING_OFF,
            to = Constants.LoudnessStatus.LOUDNESS_SETTING_ON) int loudnessValue) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.LOUDNESS_SETTINGS, loudnessValue));
        TraceLog.exitLog();
    }

    /**
     * @brief Notification of entertainment volume status change to HMI.
     * @param volumeGroup : volume group.
     * @param volumeLevel : volume level setting value.
     */
    @Override
    public void notifyVolumeAdjustment(int volumeGroup, int volumeLevel) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.VOLUME_ADJUSTMENT_SETTINGS, volumeGroup, volumeLevel));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify all volume level
     * @param volumeData : Contains volume information
     */
    @Override
    public void notifyAllVolumeData(VolumeData volumeData) {
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.ALL_VOLUME_LEVEL, volumeData));
    }

    /**
     * @brief Method to notify surround sound availability change notification.
     */
    @Override
    public void onSurroundSoundAvailabilityChange(boolean isEnabled) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.SURROUND_SOUND_AVAILABILITY_CHANGE, isEnabled));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceType : new source.
     */
    @Override
    public void notifySourceChange(int sourceType) {
        TraceLog.entryLog();
        mMediaHandler.sendMessage(mMediaHandler.obtainMessage(
                Constants.SettingsAidlTags.SOURCE_CHANGE, sourceType));
        TraceLog.exitLog();
    }
}
