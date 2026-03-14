package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * EQ parameter request
 */
public class EqParameterRequest extends AbstractCommand {

    /**
     * Data size according to EQTool Inter-CPU cmd-95
     */
    private static final int DATA_SIZE = 248;

    /**
     * Create new EQ Parameter Setting Request
     *
     * @param data of size {@link #DATA_SIZE}
     */
    public EqParameterRequest(byte[] data) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_EQ_PARAMETER_REQUEST);
        fillData(data);
    }

    /**
     * Get EQTool data
     *
     * @return EQTool data
     */
    public byte[] getEqData() {
        return this.data;
    }

    /**
     * Fiil data from CpuCommand
     *
     * @param data of size {@link #DATA_SIZE}
     */
    private void fillData(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        } else if (data.length != DATA_SIZE) {
            throw new IllegalArgumentException(String.format
                    ("Data cannot be of size [%d]", data.length));
        } else {
            this.data = data;
        }
    }
}