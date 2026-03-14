/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * According to FCA_R1L_Inter-CPU_message_IF_design_document_R4_2-A.xlsx
 */
public final class VCpuCommands {

    /**
     * Command Audio
     */
    public static final int CMD_AUDIO = 0x95;

    /**
     * Command VFunc
     */
    public static final int CMD_VFUNC = 0xB5;


    /**
     * Subcommands for CMD_AUDIO
     *
     * Audio Source change subcommands
     */
    public static final int SUBCMD_AUDIO_SOURCE_CHANGE_REQUEST = 0x01;
    public static final int SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION = 0x82;
    public static final int SUBCMD_AUDIO_SOURCE_CHANGE_END_NOTIFICATION = 0x83;

    /**
     * Audio Mode subcommands
     */
    public static final int SUBCMD_AUDIO_MODE_CONTROL_REQUEST = 0x04;
    public static final int SUBCMD_AUDIO_MODE_STATE_GETTING_REQUEST = 0x05;
    public static final int SUBCMD_AUDIO_MODE_STATE_NOTIFICATION = 0x86;

    /**
     * Audio Mute subcommands
     */
    public static final int SUBCMD_AUDIO_MUTE_CONTROL_REQUEST = 0x07;
    public static final int SUBCMD_AUDIO_MUTE_STATE_GETTING_REQUEST = 0x08;
    public static final int SUBCMD_AUDIO_MUTE_STATE_GETTING_RESPONSE = 0x88;
    public static final int SUBCMD_AUDIO_MUTE_STATE_NOTIFICATION = 0x89;

    /**
     * Audio Mode Manager subcommands
     */
    public static final int SUBCMD_AUDIO_MODE_MANAGER_CONTROL_NOTIFICATION = 0x8A;
    public static final int SUBCMD_AUDIO_MODE_MANAGER_CONTROL_RESPONSE = 0x8B;

    /**
     * Last Audio Information subcommands
     */
    public static final int SUBCMD_AUDIO_LASTAUDIO_INFORMATION_GETTING_REQUEST = 0x0C;
    public static final int SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION = 0x8D;

    /**
     * Information Interrupt subcommands
     */
    public static final int SUBCMD_AUDIO_INFORMATION_INTERRUPT_REQUEST = 0x0E;
    public static final int SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE = 0x8E;

    /**
     * Audio volume subcommands
     */
    public static final int SUBCMD_AUDIO_VOLUME_GETTING_REQUEST = 0x0F;
    public static final int SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE = 0x8F;
    public static final int SUBCMD_AUDIO_VOLUME_CONTROL_REQUEST = 0x10;
    public static final int SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION = 0x91;

    /**
     * Audio CAN Mute subcommands
     */
    public static final int SUBCMD_AUDIO_CANMUTE_STATE_GETTING_REQUEST = 0x12;
    public static final int SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE = 0x92;
    public static final int SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION = 0x93;

    /**
     * Audio Signal Source subcommands
     */
    public static final int SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_REQUEST = 0x14;
    public static final int SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE = 0x94;
    public static final int SUBCMD_AUDIO_SIGNAL_SOURCE_CHANGE_NOTIFICATION = 0x95;

    /**
     * Audio Confirmation Tones subcommands
     */
    public static final int SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_REQUEST = 0x16;
    public static final int SUBCMD_AUDIO_CONFIRMATION_TONES_PLAY_RESPONSE = 0x96;

    /**
     * Audio Alerts Play subcommands
     */
    public static final int SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_REQUEST = 0x17;
    public static final int SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE = 0x97;

    /**
     * Audio Setting subcommands
     */
    public static final int SUBCMD_AUDIO_SETTING_CONTROL_REQUEST = 0x18;
    public static final int SUBCMD_AUDIO_SETTING_GETTING_REQUEST = 0x19;
    public static final int SUBCMD_AUDIO_SETTING_NOTIFICATION = 0x1A;
    public static final int SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_GETTING_REQUEST = 0x23;
    public static final int SUBCMD_AUDIO_AMP_SURROUND_AVAILABLE_NOTIFICATION = 0xA5;

    /**
     * Audio Function State Getting subcommands
     */
    public static final int SUBCMD_AUDIO_FUNCTION_STATE_GETTING_REQUEST = 0x1B;
    public static final int SUBCMD_AUDIO_FUNCTION_STATE_GETTING_RESPONSE = 0x9B;

    /**
     * Audio AUX Detection Info subcommands
     */
    public static final int SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION = 0x9C;
    public static final int SUBCMD_AUDIO_AUX_DETECTION_INFO_REQUEST = 0x1D;
    public static final int SUBCMD_AUDIO_AUX_DETECTION_INFO_STATUS = 0x9D;

    /**
     * Audio Ringtone Mute subcommands
     */
    public static final int SUBCMD_AUDIO_RINGTONE_MUTE_CONTROL_REQUEST = 0x20;
    public static final int SUBCMD_AUDIO_RINGTONE_MUTE_STATE_CHANGE_NOTIFICATION = 0xA1;

    /**
     * Audio Volume Change subcommands
     */
    public static final int SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_REQUEST = 0x22;
    public static final int SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE = 0xA2;

    /**
     * In call mute HW Key press notification
     */
    public static final int SUBCMD_AUDIO_IN_CALL_MUTE_HW_KEY_PRESS_NOTIFICATION = 0xA4;

    /**
     * EQTool subcommands
     */
    public static final int SUBCMD_AUDIO_EQ_PARAMETER_REQUEST = 0x30;
    public static final int SUBCMD_AUDIO_EQ_PARAMETER_RESPONSE = 0xB0;

    /**
     * VFunc PersonalSettings subcommands
     */
    public static final int SUBCMD_VFUNC_VR_BLOWER_SETTING_REQUEST = 0x2C;
    public static final int SUBCMD_VFUNC_VR_BLOWER_SETTING_RESPONSE = 0xAC;

    private VCpuCommands() {
    }

    /**
     * Format CpuCommand command to String with hex command
     *
     * @param command CpuCommand command
     * @return String with commands in hex
     */
    public static String toHexString(CpuCommand command) {
        return String.format("%02X%02X", command.cmd, command.subCmd);
    }
}
