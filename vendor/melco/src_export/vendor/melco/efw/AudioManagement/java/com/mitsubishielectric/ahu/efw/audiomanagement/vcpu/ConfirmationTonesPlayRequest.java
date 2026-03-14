/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Confirmation Tones play request
 * Information message for requesting Confirmation Tones playback
 */
public final class ConfirmationTonesPlayRequest extends AbstractSequenceNumberCommand {

    /**
     * Confirmation tone types values
     */
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF1 = 0x00;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF2 = 0x01;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF3 = 0x02;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF4 = 0x03;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF5 = 0x04;

    /**
     * Confirmation tone subtype, which means that tone is played by V-CPU
     */
    public static final int CONFIRMATION_TONE_SUBTYPE_EXTERNAL = 0x00;
    /**
     * Confirmation tone subtype, which means that tone is played by M-CPU
     */
    public static final int CONFIRMATION_TONE_SUBTYPE_PRE_RECORDED = 0x01;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 3;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of {@link #mConfirmationTonesType} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CONFIRMATION_TONE_TYPE_PARAMETER = 1;

    /**
     * Index of subtype of ConfiramtionTone in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CONFIRMATION_TONE_SYBTYPE_PARAMETER = 2;

    /**
     * Type of Confirmation Tones
     * see {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF1},
     * {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF2}, {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF3}
     * {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF4}, {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF5}
     */
    private int mConfirmationTonesType;

    /**
     * Create new Confirmation Tones play request command
     *
     * @param sequenceNumber 01h - FFh
     * @param confirmationTonesType one of {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF1},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF2},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF3},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF4},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF5}
     * @throws IllegalArgumentException in case of wrong value of sequence number or
     *                                  ConfirmationTonesType
     */
    public ConfirmationTonesPlayRequest(int sequenceNumber,
            @ConfirmationPlayTonesType int confirmationTonesType) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_REQUEST);
        setSequenceNumber(sequenceNumber);
        setConfirmationTonesType(confirmationTonesType);
        fillData();
    }

    /**
     * Get Type of Confirmation Tones
     *
     * @return Type of Confirmation Tones
     */
    @ConfirmationPlayTonesType
    public int getConfirmationTonesType() {
        return mConfirmationTonesType;
    }

    /**
     * Set Type of Confirmation Tones
     *
     * @param confirmationTonesType Type of Confirmation Tones one of:
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF1},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF2},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF3},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF4},
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF5}
     * @throws IllegalArgumentException in case of wrong Confirmation tones type value
     */
    public void setConfirmationTonesType(@ConfirmationPlayTonesType int confirmationTonesType) {
        if (confirmationTonesType < CONFIRMATION_PLAY_TONES_TYPE_CONF1 ||
                confirmationTonesType > CONFIRMATION_PLAY_TONES_TYPE_CONF5) {
            throw new IllegalArgumentException(
                    String.format("Confirmation tones type value can not be equal to [%d]",
                            confirmationTonesType));
        }
        mConfirmationTonesType = confirmationTonesType;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
        data[CONFIRMATION_TONE_TYPE_PARAMETER] = (byte) mConfirmationTonesType;
        data[CONFIRMATION_TONE_SYBTYPE_PARAMETER] = (byte) CONFIRMATION_TONE_SUBTYPE_PRE_RECORDED;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CONFIRMATION_PLAY_TONES_TYPE_CONF1, CONFIRMATION_PLAY_TONES_TYPE_CONF2,
            CONFIRMATION_PLAY_TONES_TYPE_CONF3, CONFIRMATION_PLAY_TONES_TYPE_CONF4,
            CONFIRMATION_PLAY_TONES_TYPE_CONF5})
    public @interface ConfirmationPlayTonesType {
    }
}
