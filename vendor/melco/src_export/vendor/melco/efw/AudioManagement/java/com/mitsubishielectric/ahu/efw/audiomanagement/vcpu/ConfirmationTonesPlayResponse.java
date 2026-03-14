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
 * Confirmation Tones play response
 * Information message for notifying completion of Confirmation Tones playback
 */
public final class ConfirmationTonesPlayResponse extends AbstractSequenceNumberCommand {

    /**
     * Confirmation tone types values
     */
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF1 = 0x00;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF2 = 0x01;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF3 = 0x02;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF4 = 0x03;
    public static final int CONFIRMATION_PLAY_TONES_TYPE_CONF5 = 0x04;

    /**
     * Values of result
     */
    public static final int RESULT_OK = 0x00;
    public static final int RESULT_NG = 0x01;
    public static final int RESULT_ACCEPT = 0x02;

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
     * Index of {@link #mResult} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CONFIRMATION_TONE_RESULT_PARAMETER = 2;

    /**
     * Type of Confirmation Tones
     * see {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF1},
     * {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF2} and {{@link #CONFIRMATION_PLAY_TONES_TYPE_CONF3}
     * {{@link #CONFIRMATION_PLAY_TONES_TYPE_CONF4}
     * {{@link #CONFIRMATION_PLAY_TONES_TYPE_CONF5}
     */
    private int mConfirmationTonesType;

    /**
     * Result
     * see {@link #RESULT_OK}
     * and {@link #RESULT_NG} (Confirmation tones cannot play during playback of Signal Source)
     * and {@link #RESULT_ACCEPT}
     */
    private int mResult;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public ConfirmationTonesPlayResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE);
    }

    /**
     * Creates new ConfirmationTonesPlayResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of sequence number,
     *                                  informationTonesType or result
     */
    public ConfirmationTonesPlayResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE);
            setSequenceNumber(command.data[SEQUENCE_NUM_PARAMETER] & 0xff);
            setConfirmationTonesType(command.data[CONFIRMATION_TONE_TYPE_PARAMETER] & 0xff);
            setResult(command.data[CONFIRMATION_TONE_RESULT_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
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
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF3}
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF4}
     *                              {@link #CONFIRMATION_PLAY_TONES_TYPE_CONF5}
     * @throws IllegalArgumentException in case of wrong Confirmation tones type value
     */
    public void setConfirmationTonesType(@ConfirmationPlayTonesType int confirmationTonesType) {
        if ((confirmationTonesType < CONFIRMATION_PLAY_TONES_TYPE_CONF1) ||
                (confirmationTonesType > CONFIRMATION_PLAY_TONES_TYPE_CONF5)) {
            throw new IllegalArgumentException(
                    String.format("Confirmation tones type value can not be equal to [%d]",
                            confirmationTonesType));
        }
        mConfirmationTonesType = confirmationTonesType;
    }

    /**
     * Get Response result
     *
     * @return Response result
     */
    @Result
    public int getResult() {
        return mResult;
    }

    /**
     * Set Result
     *
     * @param result comes from V-CPU one of {@link #RESULT_OK}, {@link #RESULT_NG}, {@link
     *               #RESULT_ACCEPT}
     * @throws IllegalArgumentException in case of wrong Result value
     */
    public void setResult(@Result int result) {
        if ((result != RESULT_NG) && (result
                != RESULT_OK) && result != RESULT_ACCEPT) {
            throw new IllegalArgumentException(
                    String.format("Result value can not be equal to [%d]",
                            result));
        }
        mResult = result;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CONFIRMATION_PLAY_TONES_TYPE_CONF1, CONFIRMATION_PLAY_TONES_TYPE_CONF2,
            CONFIRMATION_PLAY_TONES_TYPE_CONF3, CONFIRMATION_PLAY_TONES_TYPE_CONF4,
            CONFIRMATION_PLAY_TONES_TYPE_CONF5})
    public @interface ConfirmationPlayTonesType {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({RESULT_NG, RESULT_OK, RESULT_ACCEPT})
    public @interface Result {
    }
}
