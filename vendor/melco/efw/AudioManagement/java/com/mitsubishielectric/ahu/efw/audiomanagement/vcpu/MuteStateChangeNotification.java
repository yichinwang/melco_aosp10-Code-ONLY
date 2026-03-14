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
 * Mute state notification
 * Information message for Mute state notification
 */
public final class MuteStateChangeNotification extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    /**
     * Index of {@link #mMuteState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MUTE_STATE_PARAMETER = 0;

    /**
     * Set Mute state
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     */
    private int mMuteState;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public MuteStateChangeNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION);
    }

    /**
     * Creates MuteStateChangeNotification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of Mute state
     */
    public MuteStateChangeNotification(@NonNull CpuCommand command) {
        try {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION);
        setMuteState(command.data[MUTE_STATE_PARAMETER]);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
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
     * Set Mute state
     *
     * @param muteState Mute state one of {@link #MUTE_STATE_OFF}, {@link #MUTE_STATE_ON}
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

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface MuteState {
    }
}
