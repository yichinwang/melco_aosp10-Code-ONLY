/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Mute state getting request
 * Information message for Mute state getting request
 */
public final class MuteStateGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public MuteStateGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MUTE_STATE_GETTING_REQUEST);
    }
}
