/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * AudioSetting getting request
 * Information message for requesting a current Audio Setting
 */
public final class AudioSettingGettingRequest extends AbstractCommand {

    /**
     * Default constructor. Is used for setting SubCmd Value
     */
    public AudioSettingGettingRequest() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SETTING_GETTING_REQUEST);
    }
}
