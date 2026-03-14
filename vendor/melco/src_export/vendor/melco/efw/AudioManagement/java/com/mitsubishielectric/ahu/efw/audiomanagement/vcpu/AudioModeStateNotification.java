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
 * Audio mode state notification
 * Information message for Audio mode state notification
 */
public final class AudioModeStateNotification extends AbstractCommand {

    /**
     * Audio mode values
     */
    public static final int AUDIO_MODE_OFF = 0x00;
    public static final int AUDIO_MODE_ON = 0x01;
    public static final int AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT = 0x02;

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
     * Sequence number when V-CPU sends notification voluntarily.
     * According to document FCA_R1L_Inter-CPU_message_IF_design_document_6-C
     */
    public static final int SEQUENCE_NUMBER_NOTIFICATION = 0x00;

    /**
     * Sequence number, range 00h - FFh
     */
    private int mSequenceNumber;

    /**
     * Set Audio mode
     * see {@link #AUDIO_MODE_OFF}, {@link #AUDIO_MODE_ON} and
     * {@link #AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT}
     */
    private int mAudioMode;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public AudioModeStateNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION);
    }

    /**
     * Creates AudioModeStateNotification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of sequence number or audio mode
     */
    public AudioModeStateNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_STATE_NOTIFICATION);
            setSequenceNumber(command.data[SEQUENCE_NUM_PARAMETER] & 0xff);
            setAudioMode(command.data[AUDIO_MODE_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Sequence number
     *
     * @return Sequence number
     */
    public int getSequenceNumber() {
        return mSequenceNumber;
    }

    /**
     * Set Sequence number
     *
     * @param sequenceNumber Sequence number, range 01h - FFh
     * @throws IllegalArgumentException in case of wrong Sequence number
     */
    public void setSequenceNumber(int sequenceNumber) {
        if ((sequenceNumber < SEQUENCE_NUMBER_NOTIFICATION)
                || (sequenceNumber > SEQUENCE_NUMBER_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Sequence number value can not be [%d]", sequenceNumber));
        }
        mSequenceNumber = sequenceNumber;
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

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_MODE_OFF, AUDIO_MODE_ON, AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT})
    public @interface AudioMode {
    }
}
