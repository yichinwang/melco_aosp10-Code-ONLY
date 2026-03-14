/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * AudioModeManager control response
 * Information message for AudioModeManager control response
 */
public final class AudioModeManagerControlResponse extends AbstractVolumeLevelCommand {

    /**
     * Audio mode values
     */
    public static final int AUDIO_MODE_OFF = 0x00;
    public static final int AUDIO_MODE_ON = 0x01;
    public static final int AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT = 0x02;

    /**
     * Mute State ON/OFF values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    /**
     * Signal Source Status
     */
    public static final int SIGNAL_SOURCE_STATUS_NOT_ACTIVE = 0x00;
    public static final int SIGNAL_SOURCE_STATUS_ACTIVE = 0x01;

    /**
     * Index of {@link #mAudioMode} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AUDIO_MODE_PARAMETER = 0;

    /**
     * Index of {@link #mVolumeLevelEntertainment} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_ENTERTAINMENT_PARAMETER = 1;

    /**
     * Index of {@link #mVolumeLevelNavi} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_NAVI_PARAMETER = 2;

    /**
     * Index of {@link #mVolumeLevelTel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_TEL_PARAMETER = 3;

    /**
     * Index of {@link #mVolumeLevelVR} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_VR_PARAMETER = 4;

    /**
     * Index of {@link #mVolumeLevelRingtone} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_RINGTONE_PARAMETER = 5;

    /**
     * Index of {@link #mVolumeGroup} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CURRENT_VOLUME_GROUP_PARAMETER = 6;

    /**
     * Index of {@link #mMuteState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MUTE_STATE_PARAMETER = 7;

    /**
     * Index of {@link #mLastAudioInfo} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int LAST_AUDIO_INFO_PARAMETER = 8;

    /**
     * Index of {@link #mSignalSourceStatus} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SIGNAL_SOURCE_STATUS_PARAMETER = 9;

    /**
     * LastAudio information(AudioSourceID)
     */
    private int mLastAudioInfo;

    /**
     * Status of SignalSource
     * see {@link #SIGNAL_SOURCE_STATUS_NOT_ACTIVE} and {@link #SIGNAL_SOURCE_STATUS_ACTIVE}
     */
    private int mSignalSourceStatus;

    /**
     * Set Audio mode
     * see {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON} and
     * {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     */
    private int mAudioMode;

    /**
     * Set Mute state
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     */
    private int mMuteState;

    /**
     * Enables to subscribe for this response
     */
    public AudioModeManagerControlResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE);
    }

    /**
     * Creates AudioModeManagerControlResponse from
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public AudioModeManagerControlResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE);
            setAudioMode(command.data[AUDIO_MODE_PARAMETER] & 0xff);
            setVolumeLevelEntertainment(command.data[VOLUME_LEVEL_ENTERTAINMENT_PARAMETER] & 0xff);
            setVolumeLevelNavi(command.data[VOLUME_LEVEL_NAVI_PARAMETER] & 0xff);
            setVolumeLevelTel(command.data[VOLUME_LEVEL_TEL_PARAMETER] & 0xff);
            setVolumeLevelVR(command.data[VOLUME_LEVEL_VR_PARAMETER] & 0xff);
            setVolumeLevelRingtone(command.data[VOLUME_LEVEL_RINGTONE_PARAMETER] & 0xff);
            setVolumeGroup(command.data[CURRENT_VOLUME_GROUP_PARAMETER] & 0xff);
            setMuteState(command.data[MUTE_STATE_PARAMETER] & 0xff);
            setLastAudioInfo(command.data[LAST_AUDIO_INFO_PARAMETER] & 0xff);
            setSignalSourceStatus(command.data[SIGNAL_SOURCE_STATUS_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Audio Mode value
     *
     * @return Audio Mode value
     */
    @AudioMode
    public int getAudioMode() {
        return mAudioMode;
    }

    /**
     * Set Audio Mode value
     *
     * @param audioMode see {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON}
     *                  and {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of wrong Audio mode value
     */
    public void setAudioMode(@AudioMode int audioMode) {
        if ((audioMode != AUDIO_MODE_OFF) && (audioMode != AUDIO_MODE_ON)
                && (audioMode != AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT)) {
            throw new IllegalArgumentException(
                    String.format("Audio mode value can not be equal to [%d]",
                            audioMode));
        }
        mAudioMode = audioMode;
    }

    /**
     * Get Mute State value
     *
     * @return Mute State value
     */
    @MuteState
    public int getMuteState() {
        return mMuteState;
    }

    /**
     * Set Mute State value
     *
     * @param muteState one of {@link #MUTE_STATE_OFF} or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong Mute state value
     */
    public void setMuteState(@MuteState int muteState) {
        if ((muteState != MUTE_STATE_OFF) && (muteState != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("Mute state value can not be equal to [%d]",
                            muteState));
        }
        mMuteState = muteState;
    }

    /**
     * Get LastAudio information(AudioSourceID)
     *
     * @return LastAudio information(AudioSourceID)
     */
    public int getLastAudioInfo() {
        return mLastAudioInfo;
    }

    /**
     * Set LastAudio information(AudioSourceID)
     *
     * @param lastAudioInfo AudioSourceID
     */
    public void setLastAudioInfo(int lastAudioInfo) {
        mLastAudioInfo = lastAudioInfo;
    }

    /**
     * Get Status of SignalSource
     *
     * @return Status of SignalSource
     */
    @SignalSourceStatus
    public int getSignalSourceStatus() {
        return mSignalSourceStatus;
    }

    /**
     * Set Status of SignalSource
     *
     * @param signalSourceStatus one of  {@link #SIGNAL_SOURCE_STATUS_NOT_ACTIVE}
     *                           or {@link #SIGNAL_SOURCE_STATUS_ACTIVE}
     * @throws IllegalArgumentException in case of wrong Signal source status value
     */
    public void setSignalSourceStatus(@SignalSourceStatus int signalSourceStatus) {
        if ((signalSourceStatus != SIGNAL_SOURCE_STATUS_NOT_ACTIVE)
                && (signalSourceStatus != SIGNAL_SOURCE_STATUS_ACTIVE)) {
            throw new IllegalArgumentException(
                    String.format("Signal source status value can not be equal to [%d]",
                            signalSourceStatus));
        }
        mSignalSourceStatus = signalSourceStatus;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_MODE_OFF, AUDIO_MODE_ON, AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT})
    public @interface AudioMode {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_OFF, MUTE_STATE_ON})
    public @interface MuteState {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SIGNAL_SOURCE_STATUS_NOT_ACTIVE, SIGNAL_SOURCE_STATUS_ACTIVE})
    public @interface SignalSourceStatus {
    }
}
