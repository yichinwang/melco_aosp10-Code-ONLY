/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.AcceptWirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.BluetoothOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.RejectWirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.WirelessOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.WirelessOn;
import java.util.Objects;

/** This class initializes all states of WirelessStateMachine with corresponding dependencies. */
public final class StateInitializer {

    private final IWirelessStateMachine mStateMachine;
    private final IConnectionManagerAdapter mConnectionManagerAdapter;

    public StateInitializer(
            IWirelessStateMachine stateMachine,
            IConnectionManagerAdapter connectionManagerAdapter) {
        mStateMachine = Objects.requireNonNull(stateMachine, "StateMachine instance is null");
        mConnectionManagerAdapter =
                Objects.requireNonNull(
                        connectionManagerAdapter, "ConnectionManagerAdapter instance is null");
    }

    public void initStates() {
        RejectWirelessOff.initInstance(mStateMachine);
        AcceptWirelessOff.initInstance(mStateMachine);
        WirelessOn.initInstance(mStateMachine, mConnectionManagerAdapter);
        WirelessOff.initInstance(mStateMachine, mConnectionManagerAdapter);
        BluetoothOff.initInstance(mStateMachine, mConnectionManagerAdapter);

        mStateMachine.transitionTo(RejectWirelessOff.getInstance());
    }
}
