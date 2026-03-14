/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * AUX detection info request
 * This command is requested to get the current AUX Jack status (Connected/Disconnnected).
 */
public final class AuxDetectionInfoRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public AuxDetectionInfoRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_REQUEST);
    }
}
