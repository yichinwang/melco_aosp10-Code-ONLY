/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;

/** Runnable for executing notification from EPMD about requested HW reset. */
public final class HwResetRequestedTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;

    public HwResetRequestedTask(IEpmdEventListener epmdEventListener) {
        this.mEpmdEventListener = epmdEventListener;
    }

    @Override
    public void run() {
        mEpmdEventListener.onHwResetRequested();
    }
}
