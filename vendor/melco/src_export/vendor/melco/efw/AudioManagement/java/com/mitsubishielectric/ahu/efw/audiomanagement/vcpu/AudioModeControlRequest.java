/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Audio mode control request
 * Information message for Audio mode control
 */
public final class AudioModeControlRequest extends AbstractSequenceNumberCommand {

    /**
     * Audio mode values
     */
    public static final int AUDIO_MODE_OFF = 0x00;
    public static final int AUDIO_MODE_ON = 0x01;
    public static final int AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT = 0x02;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 2;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of {@link #mAudioMode} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AUDIO_MODE_PARAMETER = 1;

    /**
     * Set Audio mode
     * see {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON} and
     * {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     */
    private int mAudioMode;

    /**
     * Create new Audio mode control request command
     *
     * @param sequenceNumber 01h - FFh
     * @param audioMode      one of {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON} and
     *                       {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of wrong Sequence number or Audio mode value
     */
    public AudioModeControlRequest(int sequenceNumber, @AudioMode int audioMode) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_CONTROL_REQUEST);
        setSequenceNumber(sequenceNumber);
        setAudioMode(audioMode);
        fillData();
    }

    /**
     * Get Audio Mode value
     *
     * @return Audio mode value
     */
    @AudioMode
    public int getAudioMode() {
        return mAudioMode;
    }

    /**
     * Set Audio Mode value
     *
     * @param audioMode one of {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON} and
     *                  {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of wrong Audio mode value
     */
    public void setAudioMode(@AudioMode int audioMode) {
        if ((audioMode != AUDIO_MODE_OFF) && (audioMode != AUDIO_MODE_ON)
                && (audioMode != AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT)) {
            throw new IllegalArgumentException(
                    String.format("Audio mode value can not be equal to [%d]", audioMode));
        }
        mAudioMode = audioMode;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
        data[AUDIO_MODE_PARAMETER] = (byte) getAudioMode();
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_MODE_OFF, AUDIO_MODE_ON, AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT})
    public @interface AudioMode {
    }
}
