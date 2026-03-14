/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Volume control request
 * Information message for Volume setting request
 */
public final class VolumeControlRequest extends AbstractVolumeGroupCommand {

    /**
     * Range of volume level
     */
    public static final int VOLUME_LEVEL_TOP_RANGE = 0x26;
    public static final int VOLUME_LEVEL_BOTTOM_RANGE = 0x00;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 2;

    /**
     * Index of {@link #mVolumeGroup} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_GROUP_PARAMETER = 0;

    /**
     * Index of {@link #mVolumeLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VOLUME_LEVEL_PARAMETER = 1;

    /**
     * Set Volume level, range 00h - 26h
     */
    private int mVolumeLevel;

    /**
     * Create new Volume control request command
     *
     * @param volumeGroup volume group
     * @param volumeLevel volume level
     * @throws IllegalArgumentException in case of wrong Volume group or Volume level values
     */
    public VolumeControlRequest(@VolumeGroup int volumeGroup, int volumeLevel) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CONTROL_REQUEST);
        setVolumeGroup(volumeGroup);
        setVolumeLevel(volumeLevel);
        fillData();
    }

    /**
     * Get Volume Level
     *
     * @return Volume Level
     */
    public int getVolumeLevel() {
        return mVolumeLevel;
    }

    /**
     * Set Volume Level
     *
     * @param volumeLevel Volume level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong Volume level value
     */
    public void setVolumeLevel(int volumeLevel) {
        if ((volumeLevel < VOLUME_LEVEL_BOTTOM_RANGE) || (volumeLevel > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Volume level value can not be equal to [%d]",
                            volumeLevel));
        }
        mVolumeLevel = volumeLevel;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[VOLUME_GROUP_PARAMETER] = (byte) getVolumeGroup();
        data[VOLUME_LEVEL_PARAMETER] = (byte) mVolumeLevel;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT, VOLUME_GROUP_NAVIGATION, VOLUME_GROUP_TEL,
            VOLUME_GROUP_VR, VOLUME_GROUP_RINGTONE})
    public @interface VolumeGroup {

    }
}
