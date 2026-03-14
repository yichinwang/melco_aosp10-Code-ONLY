/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

/**
 * This class represents abstract WirelessState. It defines generic behaviour for all
 * WirelessStates.
 */
public abstract class WirelessAbstractState implements IWirelessState {
    private final IWirelessStateMachine mStateMachine;

    public WirelessAbstractState(IWirelessStateMachine stateMachine) {
        mStateMachine = stateMachine;
    }

    protected IWirelessContext getContext() {
        return mStateMachine.getContext();
    }

    protected void transitionTo(IWirelessState wirelessState) {
        mStateMachine.transitionTo(wirelessState);
    }

    @Override
    public void onEnter() {}

    @Override
    public void onExit() {}

    @Override
    public String stateName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onInteractionStatusWirelessOn() {}

    @Override
    public void onInteractionStatusWirelessOff() {}

    @Override
    public void onFotaUpdateStateChanged() {}
}
