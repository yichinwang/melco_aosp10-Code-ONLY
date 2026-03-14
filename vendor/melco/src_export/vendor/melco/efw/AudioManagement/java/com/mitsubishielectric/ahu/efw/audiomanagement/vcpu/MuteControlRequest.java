/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Mute control request
 * Information message for Mute control request
 */
public final class MuteControlRequest extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;
    public static final int MUTE_STATE_TOGGLE = 0x02;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 1;

    /**
     * Index of {@link #mMuteState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MUTE_STATE_PARAMETER = 0;

    /**
     * Set Mute state
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}, {@link #MUTE_STATE_TOGGLE}
     */
    private int mMuteState;

    /**
     * Create new Mute control request command
     *
     * @param muteState one of {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON},
     *                  {@link #MUTE_STATE_TOGGLE}
     * @throws IllegalArgumentException in case of wrong Mute state value
     */
    public MuteControlRequest(@MuteState int muteState) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_CONTROL_REQUEST);
        setMuteState(muteState);
        fillData();
    }

    /**
     * Get Mute State
     *
     * @return Mute state
     */
    @MuteState
    public int getMuteState() {
        return mMuteState;
    }

    /**
     * Set  Mute state
     *
     * @param muteState Mute state one of {@link #MUTE_STATE_OFF},
     *                  {@link #MUTE_STATE_ON}, {@link #MUTE_STATE_TOGGLE}
     * @throws IllegalArgumentException in case of wrong Mute state value
     */
    public void setMuteState(@MuteState int muteState) {
        if ((muteState != MUTE_STATE_OFF) && (muteState != MUTE_STATE_ON) && (muteState
                != MUTE_STATE_TOGGLE)) {
            throw new IllegalArgumentException(
                    String.format("Mute state value can not be equal to [%d]",
                            muteState));
        }
        mMuteState = muteState;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[MUTE_STATE_PARAMETER] = (byte) mMuteState;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF, MUTE_STATE_TOGGLE})
    public @interface MuteState {
    }
}
