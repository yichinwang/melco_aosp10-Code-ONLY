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
 * Ringtone mute state change notification
 */
public final class RingtoneMuteStateChangeNotification extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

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
     * Default constructor. Enables to subscribe for this notification
     */
    public RingtoneMuteStateChangeNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION);
    }

    /**
     * Create new Ringtone Mute State Change Notification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of ringtone mute state
     */
    public RingtoneMuteStateChangeNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION);
            setRingtoneMuteState(command.data[RINGTON_MUTE_STATE_PARAMETER]);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Ringtone mute state
     *
     * @return Ringtone mute state
     */
    @RingtoneMuteState
    public int getRingtoneMuteState() {
        return mRingtoneMuteState;
    }

    /**
     * Set Ringtone mute state
     *
     * @param ringtoneMuteState Ringtone mute state one of {@link #MUTE_STATE_ON},
     *                          {@link #MUTE_STATE_OFF}
     * @throws IllegalArgumentException in case of wrong value of ringtone mute state
     */
    public void setRingtoneMuteState(@RingtoneMuteState int ringtoneMuteState) {
        if ((ringtoneMuteState != MUTE_STATE_OFF) && (ringtoneMuteState != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("Ringtone mute state can not be equal to [%d]",
                            ringtoneMuteState));
        }
        mRingtoneMuteState = ringtoneMuteState;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface RingtoneMuteState {

    }
}
