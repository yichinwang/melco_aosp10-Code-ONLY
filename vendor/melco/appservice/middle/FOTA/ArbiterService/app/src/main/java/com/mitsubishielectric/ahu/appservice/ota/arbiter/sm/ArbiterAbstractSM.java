/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;
import android.os.Handler;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;

/**
 * Abstract parent class for Arbiter state machines
 */
public abstract class ArbiterAbstractSM extends StateMachine {
    private final static String TAG = "ArbiterAbstractSM";

    protected Context mContext;
    private OuterFacade mFacade;

    public ArbiterAbstractSM(String machineName, Context c) {
        super(machineName);
        mContext = c;
        mFacade = new OuterFacade(mContext, this);
    }

    @Override
    public void start() {
        super.start();
        getFacade()
                .getInitializer()
                .initUSBListenersControllerIfNeeded()
                .initIsmControllerIfNeeded();
    }

    public void sendSMMessage(ASMMessage what) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(what.val));
    }

    public void sendSMMessageDelayed(ASMMessage what, long delayMillis) {
        super.sendMessageDelayed(what.val, delayMillis);
    }

    public void removeSMMessages(ASMMessage what) {
        super.removeMessages(what.val);
    }

    protected OuterFacade getFacade() {
        return mFacade;
    }

    public void addUSBListener(UPDATE_TYPE type, IUSBListener listener) {
        getFacade().getUSBontroller().addUSBListener(type, listener);
    }

    public boolean installationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        return getFacade().getInstallationController().installationRequest(type, listener);
    }

    public void installationFinished(UPDATE_TYPE type) {
        getFacade().getInstallationController().installationFinished(type);
    }

    public void startSystemUpdate(UPDATE_TYPE type) {
        getFacade().getInstallationController().startSystemUpdate(type);
    }

    public void finishSystemUpdate(UPDATE_TYPE type) {
        getFacade().getInstallationController().finishSystemUpdate(type);
    }

    public void addSystemUpdateListener(ISystemUpdateListener listener) {
        getFacade().getInstallationController().addSystemUpdateListener(listener);
    }

    public void onESMConnectionStateChanged(boolean bConnected) {
        getFacade().getUSBontroller().notifyESMConnectionStateChangeded(bConnected);
    }
}
