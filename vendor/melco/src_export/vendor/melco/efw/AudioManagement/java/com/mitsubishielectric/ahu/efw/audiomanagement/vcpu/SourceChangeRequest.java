/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * Source change request
 */
public final class SourceChangeRequest extends AbstractSequenceNumberCommand {
    /**
     * Fadeout time values
     */
    public static final int FADEOUT_DEFAULT_TIME = 0xff;
    public static final int FADEOUT_MINIMUM_TIME = 0x00;

    /**
     * Enable/disable Back up values
     */
    public static final int BACKUP_DISABLE = 0x00;
    public static final int BACKUP_ENABLE = 0x01;

    /**
     * isKeepMuteState values
     */
    public static final int IS_KEEP_MUTE_STATE_FALSE = 0x00;
    public static final int IS_KEEP_MUTE_STATE_TRUE = 0x01;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 5;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of {@link #mAudioSourceId} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AUDIO_SOURCE_ID_PARAMETER = 1;

    /**
     * Index of {@link #mFadeoutTime} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int FADEOUT_TIME_PARAMETER = 2;

    /**
     * Index of {@link #mBackup} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int BACKUP_PARAMETER = 3;

    /**
     * Index of {@link #mIsKeepMuteState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int IS_KEEP_MUTE_STATE_PARAMETER = 4;

    /**
     * Refer to the following appendix on AudioSourceID
     * CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioSequence).xlsx
     */
    private int mAudioSourceId;

    /**
     * Set fadeout time
     * see {@link #FADEOUT_DEFAULT_TIME} and {@link #FADEOUT_MINIMUM_TIME}
     */
    private int mFadeoutTime;

    /**
     * Set enable/disable back up of LastAudio information
     * see {@link #BACKUP_DISABLE} and {@link #BACKUP_ENABLE}
     */
    private int mBackup;

    /**
     * Should keep current mute state
     * see {@link #IS_KEEP_MUTE_STATE_FALSE} and {@link #IS_KEEP_MUTE_STATE_TRUE}
     */
    private int mIsKeepMuteState;

    /**
     * Create new Source change request command
     *
     * @param sequenceNumber 01h - FFh
     * @param audioSourceId  AudioSourceID
     * @param fadeoutTime    one of {@link #FADEOUT_DEFAULT_TIME} and {@link #FADEOUT_MINIMUM_TIME}
     * @param backup         one of {@link #BACKUP_DISABLE} and {@link #BACKUP_ENABLE}
     * @throws IllegalArgumentException in case of wrong parameters values
     */
    public SourceChangeRequest(int sequenceNumber, int audioSourceId, @FadeoutTime int fadeoutTime,
            @Backup int backup, @KeepMuteState int isKeepMuteState) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_REQUEST);
        setSequenceNumber(sequenceNumber);
        setAudioSourceId(audioSourceId);
        setFadeoutTime(fadeoutTime);
        setBackup(backup);
        setIsKeepMuteState(isKeepMuteState);
        fillData();
    }

    /**
     * Get Audio Source ID
     *
     * @return Audio Source ID
     */
    public int getAudioSourceId() {
        return mAudioSourceId;
    }

    /**
     * Set Audio Source ID
     *
     * @param audioSourceId Audio Source ID
     */
    public void setAudioSourceId(int audioSourceId) {
        mAudioSourceId = audioSourceId;
    }

    /**
     * Get fadeout time
     *
     * @return fadeout time
     */
    public int getFadeoutTime() {
        return mFadeoutTime;
    }

    /**
     * Set fadeout time
     *
     * @param fadeoutTime fadeout time one of {@link #FADEOUT_DEFAULT_TIME}
     *                    or {@link #FADEOUT_MINIMUM_TIME}
     * @throws IllegalArgumentException in case of wrong Fadeout time value
     */
    public void setFadeoutTime(int fadeoutTime) {
        if ((fadeoutTime != FADEOUT_DEFAULT_TIME) && (fadeoutTime != FADEOUT_MINIMUM_TIME)) {
            throw new IllegalArgumentException(
                    String.format("Fadeout time value can not be equal to [%d]",
                            fadeoutTime));
        }
        mFadeoutTime = fadeoutTime;
    }

    /**
     * Get state of back up of LastAudio information
     *
     * @return Back up state
     */
    @Backup
    public int getBackup() {
        return mBackup;
    }

    /**
     * Set enable/disable back up of LastAudio information
     *
     * @param backup state of back up one of {@link #BACKUP_DISABLE} and {@link #BACKUP_ENABLE}
     * @throws IllegalArgumentException in case of wrong Backup value
     */
    public void setBackup(@Backup int backup) {
        if ((backup != BACKUP_DISABLE) && (backup != BACKUP_ENABLE)) {
            throw new IllegalArgumentException(
                    String.format("Backup value can not be equal to [%d]",
                            backup));
        }
        mBackup = backup;
    }

    /**
     * Get whether current mute state should be kept or not
     * @return Whether VCPU should keep current mute state or not
     */
    @KeepMuteState
    public int getIsKeepMuteState() { return mIsKeepMuteState; }

    /**
     * Set whether current mute state should be kept or not
     * @param isKeepMuteState Whether VCPU should keep current mute state or not
     * @throws IllegalArgumentException in case of an incorrect isKeepMuteState value
     */
    public void setIsKeepMuteState(@KeepMuteState int isKeepMuteState)
            throws IllegalArgumentException {
        if ((isKeepMuteState != IS_KEEP_MUTE_STATE_FALSE)
                && (isKeepMuteState != IS_KEEP_MUTE_STATE_TRUE)) {
            throw new IllegalArgumentException(
                    String.format("isKeepStateMute value cannot be equal to [%d]",
                            isKeepMuteState));
        }
        mIsKeepMuteState = isKeepMuteState;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
        data[AUDIO_SOURCE_ID_PARAMETER] = (byte) mAudioSourceId;
        data[FADEOUT_TIME_PARAMETER] = (byte) mFadeoutTime;
        data[BACKUP_PARAMETER] = (byte) mBackup;
        data[IS_KEEP_MUTE_STATE_PARAMETER] = (byte) mIsKeepMuteState;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({FADEOUT_DEFAULT_TIME, FADEOUT_MINIMUM_TIME})
    public @interface FadeoutTime {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({BACKUP_DISABLE, BACKUP_ENABLE})
    public @interface Backup {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({IS_KEEP_MUTE_STATE_FALSE, IS_KEEP_MUTE_STATE_TRUE})
    public @interface KeepMuteState {
    }
}

