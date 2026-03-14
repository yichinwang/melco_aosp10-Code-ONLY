/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessAbstractState;

/** Machine will transit to this state after first off request in RejectWirelessOff state. */
public final class AcceptWirelessOff extends WirelessAbstractState {
    private static AcceptWirelessOff sInstance;

    private AcceptWirelessOff(IWirelessStateMachine stateMachine) {
        super(stateMachine);
    }

    public static void initInstance(IWirelessStateMachine stateMachine) {
        sInstance = new AcceptWirelessOff(stateMachine);
    }

    public static AcceptWirelessOff getInstance() {
        return sInstance;
    }

    @Override
    public void onInteractionStatusWirelessOn() {
        super.transitionTo(WirelessOn.getInstance());
    }

    @Override
    public void onInteractionStatusWirelessOff() {
        super.transitionTo(WirelessOff.getInstance());
    }
}
