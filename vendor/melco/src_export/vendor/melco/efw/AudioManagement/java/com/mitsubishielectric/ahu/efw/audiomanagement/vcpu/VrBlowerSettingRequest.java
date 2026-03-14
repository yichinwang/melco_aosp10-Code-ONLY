/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * VR Blower Setting Request
 * Request V-CPU to update VR_Blower_Req
 */
public final class VrBlowerSettingRequest extends AbstractCommand {

    /**
     * VR Blower Status values
     */
    public static final int STATUS_NOT_ACTIVE = 0x0;
    public static final int STATUS_ACTIVE = 0x1;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 1;

    /**
     * Index of {@link #mVrBlowerStatus} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int STATUS_PARAMETER = 0;

    /**
     * VR Blower Status
     * Possible values are {@link #STATUS_ACTIVE} and {@link #STATUS_NOT_ACTIVE}
     */
    private int mVrBlowerStatus;

    /**
     * Create new VR Blower Setting Request
     *
     * @param status VR Blower Status
     */
    public VrBlowerSettingRequest(int status) {
        cmd = VCpuCommands.CMD_VFUNC;
        setSubCmdValue(VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_REQUEST);
        setStatus(status);
        fillData();
    }

    /**
     * Get VR Blower Status
     *
     * @return VR Blower Status
     */
    public int getStatus() { return mVrBlowerStatus; }

    /**
     * Set VR Blower Status
     *
     * @param status VR Blower Status
     */
    private void setStatus(int status) {
        if (status != STATUS_NOT_ACTIVE && status != STATUS_ACTIVE) {
            throw new IllegalArgumentException(String.format("Status cannot be [%d]", status));
        }
        mVrBlowerStatus = status;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[STATUS_PARAMETER] = (byte)mVrBlowerStatus;
    }
}
