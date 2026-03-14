/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;

public final class StartAudioStreamResultTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;
    private final EStartStopStreamResult mStatus;

    public StartAudioStreamResultTask(
            IEpmdEventListener epmdEventListener, EStartStopStreamResult status) {
        mEpmdEventListener = epmdEventListener;
        mStatus = status;
    }

    @Override
    public void run() {
        mEpmdEventListener.onStartStreamResult(mStatus);
    }
}
