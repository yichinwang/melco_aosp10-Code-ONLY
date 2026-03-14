package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * EQ parameter response
 */
public class EqParameterResponse extends AbstractCommand {

    /**
     * Default constructor to enable subscribing to V-CPU messages.
     */
    public EqParameterResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE);
    }

    /**
     * Create EQ Parameter Getting Response
     *
     * @param command Command from V-CPU
     */
    public EqParameterResponse(@NonNull CpuCommand command) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE);
        setEqData(command.data);
    }

    /**
     * Get {@link #data}
     *
     * @return Data for EQTool
     */
    public byte[] getEqData() {
        return this.data;
    }

    /**
     * Set {@link #data}
     *
     * @param data Data for EQTool
     */
    private void setEqData(byte[] data) {
        this.data = data;
    }

}