/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.RingtoneMuteControlRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

public final class ChangeRingtoneMuteRequest implements Runnable {

    private final int mRingtoneMuteState;
    private final CpuComManager mCpuComManager;

    public ChangeRingtoneMuteRequest(
            final @AudioModeManager.RingtoneMuteState int ringtoneMuteState,
            final CpuComManager cpuComManager) {
        mRingtoneMuteState = ringtoneMuteState;
        mCpuComManager = cpuComManager;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            return;
        }
        RingtoneMuteControlRequest ringtoneMuteControlRequest =
                new RingtoneMuteControlRequest(mRingtoneMuteState);
        ringtoneMuteControlRequest.sendCmd(mCpuComManager);

    }
}
