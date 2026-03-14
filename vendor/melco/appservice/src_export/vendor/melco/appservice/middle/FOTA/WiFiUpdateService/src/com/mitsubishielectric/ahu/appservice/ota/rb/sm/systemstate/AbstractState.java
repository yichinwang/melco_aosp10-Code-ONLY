/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate;

import android.os.Message;

import com.android.internal.util.State;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

public abstract class AbstractState extends State {
    private String mStateName = null;

    public AbstractState(String name) {
        super();
        mStateName = name;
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
        logState("Processing message: " + msg.obj.toString());
        return super.processMessage(msg);
    }

    public void logState(String s) {
        CommonLog.w(LibOtaCommonLog.LogID.SYSTEM_STATE_GENERAL_MESSAGE, formatLogMessage(s));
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
