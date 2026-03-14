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
public final class MuteStateGettingResponse extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    /**
     * Index of {@link #mMuteStateGettingStatus} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MUTE_STATE_PARAMETER = 0;

    /**
     * Status of Mute
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     */
    private int mMuteStateGettingStatus;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public MuteStateGettingResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE);
    }

    /**
     * Creates MuteStateGettingResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of status of mute
     */
    public MuteStateGettingResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE);
            setMuteStateGettingStatus(command.data[MUTE_STATE_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Mute state
     *
     * @return Mute state
     */
    @MuteState
    public int getMuteStateGettingStatus() {
        return mMuteStateGettingStatus;
    }

    /**
     * Set Mute state
     *
     * @param muteStateGettingStatus Mute state one of {@link #MUTE_STATE_OFF}
     *                               or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong Mute state value
     */
    public void setMuteStateGettingStatus(@MuteState int muteStateGettingStatus) {
        if ((muteStateGettingStatus != MUTE_STATE_ON) && (muteStateGettingStatus
                != MUTE_STATE_OFF)) {
            throw new IllegalArgumentException(
                    String.format("Mute state value can not be equal to [%d]",
                            muteStateGettingStatus));
        }
        mMuteStateGettingStatus = muteStateGettingStatus;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface MuteState {

    }
}
