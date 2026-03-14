/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.os.Message;

import com.android.internal.util.State;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

/**
 * Abstract parent class of all states of the Arbiter state machine
 */
public abstract class AbstractState extends State {
    private final static String TAG = "AbstractState";
    private String mStateName = null;

    public AbstractState(String name) {
        super();
        mStateName = name;
    }

    protected AbstractState() {
        super();
    }

    @Override
    public void enter() {
        logState("Enter");
    }

    @Override
    public void exit() {
        logState("Exit");
    }

    @Override
    public boolean processMessage(Message msg) {
        logState("Processing message: " + ASMMessage.from(msg.what));
        return super.processMessage(msg);
    }

    public void logState(String s) {
        CommonLog.w(LibOtaCommonLog.LogID.ARBITER_SERVICE_EVENT_MESSAGE, formatLogMessage(s));
    }

    @Override
    public String getName() {
        String name = mStateName;
        if (mStateName == null) {
            name = super.getName();
        }
        return name;
    }

    public String getStateName() {
        return getName();
    }

    private String formatLogMessage(String msg) {
        return getStateName() + ". " + msg;
    }
}
