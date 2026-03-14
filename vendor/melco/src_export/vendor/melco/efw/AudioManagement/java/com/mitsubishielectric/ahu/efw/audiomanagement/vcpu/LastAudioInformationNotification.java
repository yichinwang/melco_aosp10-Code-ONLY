/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * LastAudio information notification
 */
public final class LastAudioInformationNotification extends AbstractCommand {

    /**
     * Index of {@link #mLastAudioInfo} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int LAST_AUDIO_INFO_PARAMETER = 0;

    /**
     * LastAudio information(AudioSourceID)
     */
    private int mLastAudioInfo;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public LastAudioInformationNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION);
        mLastAudioInfo = 0;
    }

    /**
     * Creates new LastAudioInformationNotification
     *
     * @param command command comes from V-CPU
     */
    public LastAudioInformationNotification(@NonNull CpuCommand command) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_LASTAUDIO_INFORMATION_NOTIFICATION);
        setLastAudioInfo(command.data[LAST_AUDIO_INFO_PARAMETER] & 0xff);
    }

    /**
     * Get LastAudio information(AudioSourceID)
     *
     * @return AudioSourceID
     */
    public int getLastAudioInfo() {
        return mLastAudioInfo;
    }

    /**
     * Set LastAudio information(AudioSourceID)
     *
     * @param lastAudioInfo AudioSourceID
     */
    public void setLastAudioInfo(int lastAudioInfo) {
        mLastAudioInfo = lastAudioInfo;
    }
}
