/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessAbstractState;
import java.util.Objects;

/** In this state Bluetooth is disabled. */
public class BluetoothOff extends WirelessAbstractState {
    private static BluetoothOff sInstance;

    private final IConnectionManagerAdapter mConnectionManagerAdapter;

    private BluetoothOff(
            IWirelessStateMachine stateMachine,
            IConnectionManagerAdapter connectionManagerAdapter) {
        super(stateMachine);
        mConnectionManagerAdapter =
                Objects.requireNonNull(
                        connectionManagerAdapter, "ISM. ConnectionManagerAdapter instance is null");
    }

    public static void initInstance(
            IWirelessStateMachine stateMachine,
            IConnectionManagerAdapter connectionManagerAdapter) {
        sInstance = new BluetoothOff(stateMachine, connectionManagerAdapter);
    }

    public static BluetoothOff getInstance() {
        return sInstance;
    }

    @Override
    public void onEnter() {
        mConnectionManagerAdapter.turnOffBluetooth();
    }

    @Override
    public void onFotaUpdateStateChanged() {
        final EFotaUpdateState fotaUpdateState = getContext().getFotaUpdateState();
        if (fotaUpdateState == EFotaUpdateState.FINISHED
                || fotaUpdateState == EFotaUpdateState.NOT_AVAILABLE) {
            super.transitionTo(WirelessOff.getInstance());
        }
    }

    @Override
    public void onInteractionStatusWirelessOn() {
        super.transitionTo(WirelessOn.getInstance());
    }
}
