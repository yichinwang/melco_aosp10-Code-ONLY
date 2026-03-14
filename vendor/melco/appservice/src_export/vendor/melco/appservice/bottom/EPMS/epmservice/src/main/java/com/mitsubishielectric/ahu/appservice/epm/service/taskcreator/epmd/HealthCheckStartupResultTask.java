/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;

public final class HealthCheckStartupResultTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;
    private final EStartupResult mStartupResult;
    private final boolean mIsGetStatusSupported;

    public HealthCheckStartupResultTask(
            IEpmdEventListener epmdEventListener,
            EStartupResult result,
            boolean isGetStatusSupported) {
        mEpmdEventListener = epmdEventListener;
        mStartupResult = result;
        mIsGetStatusSupported = isGetStatusSupported;
    }

    @Override
    public void run() {
        mEpmdEventListener.onCheckStartupResult(mStartupResult, mIsGetStatusSupported);
    }
}
