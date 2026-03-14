/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * VR Blower Setting Response
 * Response message to VR blower setting request
 */
public class VrBlowerSettingResponse extends AbstractCommand {

    /**
     * VR Blower Status values
     */
    public static final int STATUS_NOT_ACTIVE = 0x0;
    public static final int STATUS_ACTIVE = 0x1;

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
     * Default constructor to subscribe to CpuComManager
     */
    public VrBlowerSettingResponse() {
        cmd = VCpuCommands.CMD_VFUNC;
        setSubCmdValue(VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE);
    }

    /**
     * Create new VR Blower Setting Response
     * @param command V-CPU command
     */
    public VrBlowerSettingResponse(@NonNull CpuCommand command) {
        cmd = VCpuCommands.CMD_VFUNC;
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE);
            setStatus(command.data[STATUS_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        }
    }

    /**
     * Get VR Blower Status
     * @return VR Blower Status
     */
    public int getStatus() { return mVrBlowerStatus; }

    /**
     * Set VR Blower Status
     * @param status VR Blower Status
     */
    private void setStatus(int status) {
        if (status != STATUS_NOT_ACTIVE && status != STATUS_ACTIVE) {
            throw new IllegalArgumentException(String.format("Status cannot be [%d]", status));
        }
        mVrBlowerStatus = status;
    }
}
