/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Command 10.5 from FCA_R1L_Inter-CPU_message_IF_design_document
 */
public class AmpSurroundAvailableNotification extends AbstractCommand {

    /**
     * AMP surround available states
     */
    public static final int SURROUND_AVAILABLE_FALSE = AudioModeManager.SURROUND_AVAILABLE_FALSE;
    public static final int SURROUND_AVAILABLE_TRUE = AudioModeManager.SURROUND_AVAILABLE_TRUE;

    /**
     * State of AMP surround availability
     * Can be one of the following: {@link #SURROUND_AVAILABLE_FALSE} or
     * {@link #SURROUND_AVAILABLE_TRUE}
     */
    private int surroundAvailableState;

    /**
     * Constructor to subscribe to CpuComm
     */
    public AmpSurroundAvailableNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_NOTIFICATION);
    }

    /**
     * Constructor to initialize a notification
     *
     * @param cmd Command from V-CPU
     */
    public AmpSurroundAvailableNotification(CpuCommand cmd) {
        final int SURROUND_AVAILABLE_PARAMETER = 0x00;

        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_NOTIFICATION);
        setAmpSurroundAvailable(cmd.data[SURROUND_AVAILABLE_PARAMETER] & 0xff);
    }

    /**
     * Set the value of command to that received from V-CPU
     *
     * @param state State from V-CPU
     */
    private void setAmpSurroundAvailable(@SurroundAvailableState int state) {
        if (state != SURROUND_AVAILABLE_FALSE && state != SURROUND_AVAILABLE_TRUE) {
            throw new IllegalArgumentException(String.format(
                    "AmpSurroundAvailable state cannot be [%d]", state));
        }
        surroundAvailableState = state;
    }

    /**
     * Get current state AMP surround available
     *
     * @return AMP surround available state
     */
    public int getSurroundAvailableState() { return surroundAvailableState; }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SURROUND_AVAILABLE_FALSE, SURROUND_AVAILABLE_TRUE})
    public @interface SurroundAvailableState {
    }
}
