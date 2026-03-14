/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class InCallMuteHwKeyPressNotification extends AbstractCommand {

    public InCallMuteHwKeyPressNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_IN_CALL_MUTE_HW_KEY_PRESS_NOTIFICATION);
    }

    public InCallMuteHwKeyPressNotification(@NonNull CpuCommand command) {
        setSubCmdValue(command.subCmd);
    }
}
