/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.EVpsEvent;

public final class VpsEventTask implements Runnable {
    private final IVpsEventListener mVpsEventListener;
    private final EVpsEvent mVpsEvent;

    public VpsEventTask(IVpsEventListener vpsEventListener, EVpsEvent vpsEvent) {
        mVpsEventListener = vpsEventListener;
        this.mVpsEvent = vpsEvent;
    }

    @Override
    public void run() {
        if (mVpsEventListener == null) return;

        if (mVpsEvent == EVpsEvent.APP_START) {
            mVpsEventListener.onAppStart();
        } else if (mVpsEvent == EVpsEvent.APP_STOP) {
            mVpsEventListener.onAppStop();
        } else if (mVpsEvent == EVpsEvent.APP_RESUME) {
            mVpsEventListener.onAppResume();
        } else if (mVpsEvent == EVpsEvent.APP_RESTART) {
            mVpsEventListener.onAppRestart();
        } else {
            throw new IllegalArgumentException("Wrong Vps Event");
        }
    }
}
