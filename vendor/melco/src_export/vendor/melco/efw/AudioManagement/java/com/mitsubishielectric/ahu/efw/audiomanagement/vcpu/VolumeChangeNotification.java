/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Volume change notification
 * Information message for Volume change notification
 */
public final class VolumeChangeNotification extends AbstractVolumeGroupCommand {

    /**
     * Volume change Reason value
     */
    public static final int VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST = 0x00;
    public static final int VOLUME_CHANGE_REASON_BY_HW_KEY = 0x01;
    public static final int VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION = 0x02;

    /**
     * Range of volume level
     */
    public static final int VOLUME_LEVEL_TOP_RANGE = 0x26;
    public static final int VOLUME_LEVEL_BOTTOM_RANGE = 0x00;

    /**
     * Status of KeySense Volume Limit.
     * V-CPU notifies 0x01 to M-CPU if volume reaches to <ENT Key Vol> = step 15
     * and continues to try to increase the volume.
     */
    public static final int KEYSENSE_VOLUME_NO_LIMIT = AudioModeManager.KEYSENSE_VOLUME_NO_LIMIT;
    public static final int KEYSENSE_VOLUME_LIMIT = AudioModeManager.KEYSENSE_VOLUME_LIMIT;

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
     * Index of {@link #mReason} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CHANGE_REASON_PARAMETER = 2;

    /**
     * Index of {@link #mKeySenseVolumeLimitStatus} in data field from CpuCommand
     */
    private static final int KEYSENSE_VOLUME_LIMIT_PARAMETER = 3;

    /**
     * Volume level, range 00h - 26h
     */
    private int mVolumeLevel;

    /**
     * Reason for volume change
     * see {@link #VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST},
     * {@link #VOLUME_CHANGE_REASON_BY_HW_KEY},
     * {@link #VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION} (HFT Volume auto correction)
     */
    private int mReason;

    /**
     * Status of KeySense Volume Limit(Target is Entertainment Volume Group)
     * {@link #KEYSENSE_VOLUME_NO_LIMIT}, {@link #KEYSENSE_VOLUME_LIMIT}
     */
    private int mKeySenseVolumeLimitStatus;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public VolumeChangeNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION);
    }

    /**
     * Creates VolumeChangeNotification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of Volume Group, Volume Level,
     *                                  Reason or Volume limit status
     */
    public VolumeChangeNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_VOLUME_CHANGE_NOTIFICATION);
            setVolumeGroup(command.data[VOLUME_GROUP_PARAMETER] & 0xff);
            setVolumeLevel(command.data[VOLUME_LEVEL_PARAMETER] & 0xff);
            setReason(command.data[CHANGE_REASON_PARAMETER] & 0xff);
            setKeySenseVolumeLimitStatus(command.data[KEYSENSE_VOLUME_LIMIT_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Volume level
     *
     * @return Volume level
     */
    public int getVolumeLevel() {
        return mVolumeLevel;
    }

    /**
     * Set Volume level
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
     * Get Reason for volume change
     *
     * @return Reason for volume change
     */
    @VolumeChangeReason
    public int getReason() {
        return mReason;
    }

    /**
     * Set Reason for volume change
     *
     * @param reason one of {@link #VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST},
     *               {@link #VOLUME_CHANGE_REASON_BY_HW_KEY},
     *               {@link #VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION}
     * @throws IllegalArgumentException in case of wrong Volume change reason value
     */
    public void setReason(@VolumeChangeReason int reason) {
        if ((reason != VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION) && (reason
                != VOLUME_CHANGE_REASON_BY_HW_KEY)
                && (reason != VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST)) {
            throw new IllegalArgumentException(
                    String.format("Volume change reason value can not be equal to [%d]",
                            reason));
        }
        mReason = reason;
    }

    /**
     * Get KeySense Volume Limit status
     *
     * @return KeySense Volume Limit status
     */
    public int getKeySenseVolumeLimitStatus() {
        return mKeySenseVolumeLimitStatus;
    }

    /**
     * Set KeySense Volume Limit status
     *
     * @param limitStatus one of {@link #KEYSENSE_VOLUME_NO_LIMIT}, {@link #KEYSENSE_VOLUME_LIMIT}
     */
    public void setKeySenseVolumeLimitStatus(@KeySenseVolumeLimitStatus int limitStatus) {
        if ((limitStatus != KEYSENSE_VOLUME_NO_LIMIT) && (limitStatus != KEYSENSE_VOLUME_LIMIT)) {
            throw new IllegalArgumentException(
                    String.format("Status of KeySense Volume Limit can not be equal to [%d]",
                            limitStatus));
        }
        mKeySenseVolumeLimitStatus = limitStatus;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_CHANGE_REASON_BY_AUTO_CORRECTION, VOLUME_CHANGE_REASON_BY_HW_KEY,
            VOLUME_CHANGE_REASON_BY_VOLUME_REQUEST})
    public @interface VolumeChangeReason {

    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({KEYSENSE_VOLUME_NO_LIMIT,KEYSENSE_VOLUME_LIMIT})
    public @interface KeySenseVolumeLimitStatus {

    }
}
