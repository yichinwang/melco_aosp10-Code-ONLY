/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Volume Ignore response
 * Information message for notifying a current Volume Ignore response
 */
public final class VolumeChangeIgnoringResponse extends AbstractCommand {

    /**
     * Ignore State values
     */
    public static final int IGNORE_STATE_OFF = 0x00;
    public static final int IGNORE_STATE_ON = 0x01;

    /**
     * Volume Grope is Entertainment for Volume ignore response
     */
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0x00;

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
     * Default constructor. Enables to subscribe for this response
     */
    public VolumeChangeIgnoringResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE);
    }

    /**
     * Creates VolumeChangeIgnoringResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of Volume Ignore status
     */
    public VolumeChangeIgnoringResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_IGNORING_RESPONSE);
            setVolumeChangeVolumeGroup(command.data[VOLUME_GROUP_PARAMETER] & 0xff);
            setVolumeChangeIgnoringState(command.data[IGNORING_STATUS_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Set Volume Group
     *
     * @param volumeGroup Volume group only {@link #VOLUME_GROUP_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of volumeGroup!={@link #VOLUME_GROUP_ENTERTAINMENT}
     */
    public void setVolumeChangeVolumeGroup(@VolumeGroup int volumeGroup) {
        if (volumeGroup != VOLUME_GROUP_ENTERTAINMENT) {
            throw new IllegalArgumentException(
                    String.format("Volume Group value can not be equal to [%d]",
                            volumeGroup));
        }
        mVolumeGroup = volumeGroup;
    }

    /**
     * Set Status of Volume Ignore
     *
     * @param ignoreState one of {@link #IGNORE_STATE_OFF} and {@link #IGNORE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong Volume Ignore State
     */
    public void setVolumeChangeIgnoringState(@IgnoreState int ignoreState) {
        if ((ignoreState != IGNORE_STATE_ON) && (ignoreState
                != IGNORE_STATE_OFF)) {
            throw new IllegalArgumentException(
                    String.format("Volume Ignore State status value can not be equal to [%d]",
                            ignoreState));
        }
        mIgnoreState = ignoreState;
    }

    /**
     * Get Status of Volume Ignore
     *
     * @return Volume Ignore state
     */
    @IgnoreState
    public int getVolumeChangeIgnoringState() {
        return mIgnoreState;
    }

    /**
     * Get Volume group
     *
     * @return Volume group
     */
    @VolumeGroup
    public int getVolumeChangeVolumeGroup() {
        return mVolumeGroup;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({IGNORE_STATE_ON, IGNORE_STATE_OFF})
    public @interface IgnoreState {

    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT})
    public @interface VolumeGroup {

    }
}
