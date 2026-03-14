/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * CANMute state getting request
 * Information message for requesting a current CANMute state
 */
public final class CanMuteStateGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public CanMuteStateGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_REQUEST);
    }
}
