/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * Ringtone mute control request
 */
public final class RingtoneMuteControlRequest extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 1;

    /**
     * Index of {@link #mRingtoneMuteState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int RINGTON_MUTE_STATE_PARAMETER = 0;

    /**
     * Ringtone mute state
     * see {@link #MUTE_STATE_ON}, {@link #MUTE_STATE_OFF}
     */
    private int mRingtoneMuteState;

    /**
     * Create new Ringtone mute control request command
     *
     * @param ringtoneMuteState ringtone mute state, one of {@link #MUTE_STATE_OFF, {@link
     *                          #MUTE_STATE_ON}}
     * @throws IllegalArgumentException in case of wrong value of Ringtone mute state
     */
    public RingtoneMuteControlRequest(@RingtoneMuteState int ringtoneMuteState) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_CONTROL_REQUEST);
        setRingtoneMuteState(ringtoneMuteState);
        fillData();
    }

    @RingtoneMuteState
    public int getRingtoneMuteState() {
        return mRingtoneMuteState;
    }

    /**
     * @throws IllegalArgumentException in case of wrong Ringtone mute state value
     */
    public void setRingtoneMuteState(@RingtoneMuteState int ringtoneMuteState) {
        if ((ringtoneMuteState != MUTE_STATE_OFF) && (ringtoneMuteState != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("Ringtone mute state can not be equal to [%d]",
                            ringtoneMuteState));
        }
        mRingtoneMuteState = ringtoneMuteState;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[RINGTON_MUTE_STATE_PARAMETER] = (byte) mRingtoneMuteState;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface RingtoneMuteState {

    }
}
