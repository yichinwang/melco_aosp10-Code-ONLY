/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;


/**
 * Volume getting response
 * Information message for notifying a current volume setting information
 */
public final class VolumeGettingResponse extends AbstractVolumeLevelCommand {

    /**
     * Index of {@link #mVolumeLevelEntertainment} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_ENTERTAINMENT_PARAMETER = 0;

    /**
     * Index of {@link #mVolumeLevelNavi} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_NAVI_PARAMETER = 1;

    /**
     * Index of {@link #mVolumeLevelTel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_TEL_PARAMETER = 2;

    /**
     * Index of {@link #mVolumeLevelVR} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_VR_PARAMETER = 3;

    /**
     * Index of {@link #mVolumeLevelRingtone} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_RINGTONE_PARAMETER = 4;

    /**
     * Index of {@link #mVolumeGroup} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CURRENT_VOLUME_GROUP_PARAMETER = 5;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public VolumeGettingResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE);
    }

    /**
     * Create VolumeGettingResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong parameters
     */
    public VolumeGettingResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_GETTING_RESPONSE);
            setVolumeLevelEntertainment(command.data[VOLUME_LEVEL_ENTERTAINMENT_PARAMETER] & 0xff);
            setVolumeLevelNavi(command.data[VOLUME_LEVEL_NAVI_PARAMETER] & 0xff);
            setVolumeLevelTel(command.data[VOLUME_LEVEL_TEL_PARAMETER] & 0xff);
            setVolumeLevelVR(command.data[VOLUME_LEVEL_VR_PARAMETER] & 0xff);
            setVolumeLevelRingtone(command.data[VOLUME_LEVEL_RINGTONE_PARAMETER] & 0xff);
            setVolumeGroup(command.data[CURRENT_VOLUME_GROUP_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }
}
