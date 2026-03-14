/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * LastAudio information getting request
 */
public final class LastAudioInformationGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public LastAudioInformationGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_GETTING_REQUEST);
    }
}
