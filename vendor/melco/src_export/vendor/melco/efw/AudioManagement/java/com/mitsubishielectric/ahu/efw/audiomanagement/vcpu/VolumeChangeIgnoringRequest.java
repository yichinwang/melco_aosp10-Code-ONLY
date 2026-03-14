/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;


import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Volume ignore request
 * Ignoring volume change control during Mute
 */
public final class VolumeChangeIgnoringRequest extends AbstractCommand {

    /**
     * Ignore State values
     */
    public static final int IGNORE_STATE_OFF = 0x00;
    public static final int IGNORE_STATE_ON = 0x01;

    /**
     * For Volume ignore request Volume Grope is Entertainment
     */
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0x00;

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
     * Index of {@link #mIgnoreState} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int IGNORING_STATUS_PARAMETER = 1;

    /**
     * Volume group only {@link #VOLUME_GROUP_ENTERTAINMENT}
     */
    private int mVolumeGroup;

    /**
     * Status of Volume Ignore
     * see {@link #IGNORE_STATE_OFF} and {@link #IGNORE_STATE_ON}
     */
    private int mIgnoreState;

    /**
     * Create new Mute ignore control request command
     *
     * @param ignoreState one of {@link #IGNORE_STATE_OFF} and {@link #IGNORE_STATE_ON}
     * @param volumeGroup Volume group only {@link #VOLUME_GROUP_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of wrong Mute status or Volume Group values
     */

    public VolumeChangeIgnoringRequest(@IgnoreState int ignoreState, int volumeGroup) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_REQUEST);
        setVolumeChangeIgnoring(ignoreState);
        setVolumeGroup(volumeGroup);
        fillData();
    }

    /**
     * Get Status of Volume Ignore
     *
     * @return Volume Ignore state
     */
    @IgnoreState
    public int getIntertainmentMuteState() {
        return mIgnoreState;
    }

    /**
     * Set Status of Volume Ignore
     *
     * @param ignoreState one of {@link #IGNORE_STATE_OFF} and {@link #IGNORE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong value Volume Ignore state
     */
    public void setVolumeChangeIgnoring(@IgnoreState int ignoreState) {
        if ((ignoreState != IGNORE_STATE_OFF) && (ignoreState != IGNORE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("Volume Ignore state value can not be equal to [%d]",
                            ignoreState));
        }
        mIgnoreState = ignoreState;
    }

    /**
     * Set Volume Group
     *
     * @param volumeGroup Volume group only {@link #VOLUME_GROUP_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of volumeGroup!={@link #VOLUME_GROUP_ENTERTAINMENT}
     */
    public void setVolumeGroup(@VolumeGroup int volumeGroup) {
        if (volumeGroup != VOLUME_GROUP_ENTERTAINMENT) {
            throw new IllegalArgumentException(
                    String.format("Volume Group value can not be equal to [%d]",
                            volumeGroup));
        }
        mVolumeGroup = volumeGroup;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[VOLUME_GROUP_PARAMETER] = (byte) mVolumeGroup;
        data[IGNORING_STATUS_PARAMETER] = (byte) mIgnoreState;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({IGNORE_STATE_OFF, IGNORE_STATE_ON})
    public @interface IgnoreState {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT})
    public @interface VolumeGroup {
    }
}
