/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

public final class UpdateResultTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;
    private final EUpdateStatus mUpdateStatus;

    public UpdateResultTask(IEpmdEventListener epmdEventListener, EUpdateStatus updateStatus) {
        this.mEpmdEventListener = epmdEventListener;
        this.mUpdateStatus = updateStatus;
    }

    @Override
    public void run() {
        mEpmdEventListener.onUpdateResult(mUpdateStatus);
    }
}
