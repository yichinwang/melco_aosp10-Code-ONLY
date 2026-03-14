/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeControlRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

/**
 * Sends {@link VolumeControlRequest} to V-CPU
 *
 * @see AudioModeManager#requestChangeVolume(int, int)
 */
public final class ChangeVolumeRequest implements Runnable {

    private final int mVolumeGroup;
    private final int mVolumeLevel;
    private final CpuComManager mCpuComManager;

    public ChangeVolumeRequest(final @AudioModeManager.VolumeGroup int volumeGroup,
            final int volumeLevel,
            final CpuComManager cpuComManager) {

        mVolumeGroup = volumeGroup;
        mVolumeLevel = volumeLevel;
        mCpuComManager = cpuComManager;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            return;
        }
        /* send VolumeControlRequest */
        VolumeControlRequest request = new VolumeControlRequest(mVolumeGroup, mVolumeLevel);
        request.sendCmd(mCpuComManager);
    }
}
