/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;

public final class VersionRequestResultTask implements Runnable {
    private final IEpmdEventListener mEpmdEventListener;
    private final FwVersion mFwVersion;

    public VersionRequestResultTask(IEpmdEventListener epmdEventListener, FwVersion fwVersion) {
        mEpmdEventListener = epmdEventListener;
        mFwVersion = fwVersion;
    }

    @Override
    public void run() {
        mEpmdEventListener.onVersionRequestResult(mFwVersion);
    }
}
