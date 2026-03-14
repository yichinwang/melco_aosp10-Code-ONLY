/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Command 10.4 from FCA_R1L_Inter-CPU_message_IF_design_document
 */
public class AmpSurroundAvailableGettingRequest extends AbstractCommand {

    /**
     * Constructor to initialize a request
     */
    public AmpSurroundAvailableGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_GETTING_REQUEST);
    }
}
