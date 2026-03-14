/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Signal Source state getting request
 * Information message for requesting a current Signal Source state
 */
public final class SignalSourceStateGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public SignalSourceStateGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_REQUEST);
    }
}
