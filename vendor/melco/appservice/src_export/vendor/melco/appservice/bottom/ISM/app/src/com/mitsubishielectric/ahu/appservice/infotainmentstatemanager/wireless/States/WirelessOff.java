/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessAbstractState;
import java.util.Objects;

/** In this state wireless interfaces are disabled. */
public class WirelessOff extends WirelessAbstractState {
    private static WirelessOff sInstance;

    private final IConnectionManagerAdapter mConnectionManagerAdapter;

    private WirelessOff(
            IWirelessStateMachine stateMachine,
            IConnectionManagerAdapter connectionManagerAdapter) {
        super(stateMachine);
        mConnectionManagerAdapter =
                Objects.requireNonNull(
                        connectionManagerAdapter, "ConnectionManagerAdapter instance is null");
    }

    public static void initInstance(
            IWirelessStateMachine stateMachine,
            IConnectionManagerAdapter connectionManagerAdapter) {
        sInstance = new WirelessOff(stateMachine, connectionManagerAdapter);
    }

    public static WirelessOff getInstance() {
        return sInstance;
    }

    @Override
    public void onEnter() {
        mConnectionManagerAdapter.turnOffWireless();
    }

    @Override
    public void onInteractionStatusWirelessOn() {
        super.transitionTo(WirelessOn.getInstance());
    }
}
