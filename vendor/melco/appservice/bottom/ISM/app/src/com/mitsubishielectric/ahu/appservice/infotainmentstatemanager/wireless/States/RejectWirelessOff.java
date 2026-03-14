/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessAbstractState;

/**
 * In this state WirelessStateMachine rejects first off request. On request is proceeded normally.
 */
public final class RejectWirelessOff extends WirelessAbstractState {
    private static RejectWirelessOff sInstance;

    private RejectWirelessOff(IWirelessStateMachine stateMachine) {
        super(stateMachine);
    }

    public static void initInstance(IWirelessStateMachine stateMachine) {
        sInstance = new RejectWirelessOff(stateMachine);
    }

    public static RejectWirelessOff getInstance() {
        return sInstance;
    }

    @Override
    public void onInteractionStatusWirelessOn() {
        super.transitionTo(WirelessOn.getInstance());
    }

    @Override
    public void onInteractionStatusWirelessOff() {
        super.transitionTo(AcceptWirelessOff.getInstance());
    }
}
