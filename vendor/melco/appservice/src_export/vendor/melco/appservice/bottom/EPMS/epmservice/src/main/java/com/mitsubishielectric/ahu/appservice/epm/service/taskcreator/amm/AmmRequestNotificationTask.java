/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EAmmRequest;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IAmmEventListener;

public final class AmmRequestNotificationTask implements Runnable {
    private final IAmmEventListener mAmmEventListener;
    private final EAmmRequest mAmmRequest;

    public AmmRequestNotificationTask(IAmmEventListener ammEventListener, EAmmRequest ammRequest) {
        mAmmEventListener = ammEventListener;
        mAmmRequest = ammRequest;
    }

    @Override
    public void run() {
        if (mAmmEventListener == null) return;

        if (mAmmRequest == EAmmRequest.START_STREAM) {
            mAmmEventListener.onStartStream();
        } else if (mAmmRequest == EAmmRequest.STOP_STREAM) {
            mAmmEventListener.onStopStream();
        } else {
            throw new IllegalArgumentException("Wrong Amm Request");
        }
    }
}
