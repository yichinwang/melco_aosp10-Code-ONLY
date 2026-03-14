/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * AudioModeManager control notification
 * Information message for AudioModeManager control notification
 */
public final class AudioModeManagerControlNotification extends AbstractCommand {

    /**
     * AudioModeManager control notification Start/Stop values
     */
    public static final int AUDIO_MODE_MANAGER_START = 0x01;
    public static final int AUDIO_MODE_MANAGER_STOP = 0x02;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 1;

    /**
     * Index of {@link #mAudioModeManagerInfo} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AMM_INFO_PARAMETER = 0;

    /**
     * Set AudioModeManager control notification
     * see {@link #AUDIO_MODE_MANAGER_START} and {@link #AUDIO_MODE_MANAGER_STOP}
     */
    private int mAudioModeManagerInfo;

    /**
     * Create new AudioModeManager control notification command
     *
     * @param audioModeManagerInfo AudioModeManager Info
     * @throws IllegalArgumentException in case of wrong value of AudioModeManager Info
     */
    public AudioModeManagerControlNotification(@AudioModeManagerState int audioModeManagerInfo) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_MANAGER_CONTROL_NOTIFICATION);
            setAudioModeManagerInfo(audioModeManagerInfo);
            fillData();
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        }
    }

    /**
     * Get AudioModeManager control notification
     *
     * @return AudioModeManager control notification value
     */
    @AudioModeManagerState
    public int getAudioModeManagerInfo() {
        return mAudioModeManagerInfo;
    }

    /**
     * Set AudioModeManager control notification
     *
     * @param audioModeManagerInfo one of  {@link #AUDIO_MODE_MANAGER_START} and
     *                             {@link #AUDIO_MODE_MANAGER_STOP}
     * @throws IllegalArgumentException in case of wrong AudioModeManager Info value
     */
    public void setAudioModeManagerInfo(@AudioModeManagerState int audioModeManagerInfo) {
        if ((audioModeManagerInfo != AUDIO_MODE_MANAGER_START) && (audioModeManagerInfo
                != AUDIO_MODE_MANAGER_STOP)) {
            throw new IllegalArgumentException(
                    String.format("AudioModeManager Info value can not be equal to [%d]",
                            audioModeManagerInfo));
        }
        mAudioModeManagerInfo = audioModeManagerInfo;
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[AMM_INFO_PARAMETER] = (byte) mAudioModeManagerInfo;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUDIO_MODE_MANAGER_START, AUDIO_MODE_MANAGER_STOP})
    public @interface AudioModeManagerState {
    }
}
