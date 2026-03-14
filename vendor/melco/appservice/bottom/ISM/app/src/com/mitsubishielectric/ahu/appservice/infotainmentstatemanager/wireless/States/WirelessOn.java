/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessAbstractState;
import java.util.Objects;

/** In this state wireless interfaces are enabled. */
public final class WirelessOn extends WirelessAbstractState {
    private static WirelessOn sInstance;

    private final IConnectionManagerAdapter mConnectionManagerAdapter;

    private WirelessOn(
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
        sInstance = new WirelessOn(stateMachine, connectionManagerAdapter);
    }

    public static WirelessOn getInstance() {
        return sInstance;
    }

    @Override
    public void onEnter() {
        mConnectionManagerAdapter.turnOnWireless();
    }

    @Override
    public void onInteractionStatusWirelessOff() {
        final EFotaUpdateState fotaUpdateState = getContext().getFotaUpdateState();
        if (fotaUpdateState == EFotaUpdateState.AVAILABLE_USER_OFF) {
            super.transitionTo(BluetoothOff.getInstance());
        } else {
            super.transitionTo(WirelessOff.getInstance());
        }
    }
}
