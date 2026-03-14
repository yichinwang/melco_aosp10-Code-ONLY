/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Volume getting request
 * Information message for requesting a current volume setting information
 */
public final class VolumeGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public VolumeGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_REQUEST);
    }

}
