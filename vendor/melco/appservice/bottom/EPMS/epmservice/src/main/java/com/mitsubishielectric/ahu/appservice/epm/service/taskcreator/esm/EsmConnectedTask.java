/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.esm;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEsmConnecetedEventListener;

public final class EsmConnectedTask implements Runnable {
    private final IEsmConnecetedEventListener mEsmConnecetedEventListener;

    public EsmConnectedTask(IEsmConnecetedEventListener mEsmConnecetedEventListener) {
        this.mEsmConnecetedEventListener = mEsmConnecetedEventListener;
    }

    @Override
    public void run() {
        mEsmConnecetedEventListener.onEsmConnected();
    }
}
