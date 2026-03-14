/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;

public final class HealthCheckFailureTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;

    public HealthCheckFailureTask(IEpmdEventListener mEpmdEventListener) {
        this.mEpmdEventListener = mEpmdEventListener;
    }

    @Override
    public void run() {
        mEpmdEventListener.onHealtCheckFailure();
    }
}
