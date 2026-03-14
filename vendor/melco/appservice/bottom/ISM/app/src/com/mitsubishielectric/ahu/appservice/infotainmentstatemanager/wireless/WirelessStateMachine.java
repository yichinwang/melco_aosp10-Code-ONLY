/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.WSM_APP_RESUME_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.WSM_AVAILABILITY_TYPE_CHANGE_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.WSM_FOTA_UPDATE_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.WSM_NULL_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.WSM_TRANSITION_FROM_TO;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.IAvailabilityStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor.IFotaUpdateStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.RejectWirelessOff;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * WirelessStateMachine is intended to switch state of wireless interface depending on current FOTA
 * Update state, availability type and VehiclePowerService state.
 */
public final class WirelessStateMachine
        implements IWirelessStateMachine,
                IAvailabilityStateProcessorListener,
                IVehiclePowerServiceStateListener,
                IFotaUpdateStateProcessorListener {

    private IWirelessState mState;
    private final IWirelessContext mContext;

    public WirelessStateMachine(IWirelessContext context) {
        mContext = context;
        mState = new InitialState(this);
    }

    @Override
    public IWirelessContext getContext() {
        return mContext;
    }

    @Override
    public synchronized void onFotaUpdateStateChanged(EFotaUpdateState fotaUpdateState) {
        MLog.i(ISM_FUNCTION_ID, WSM_FOTA_UPDATE_STATE_CHANGED, fotaUpdateState.toString());
        mContext.setFotaUpdateState(fotaUpdateState);
        mState.onFotaUpdateStateChanged();
    }

    @Override
    public synchronized void onStateChanged(EAvailabilityType availabilityType, boolean state) {
        MLog.i(
                ISM_FUNCTION_ID,
                WSM_AVAILABILITY_TYPE_CHANGE_RECEIVED,
                availabilityType.toString() + " changed to " + state);
        if (availabilityType == EAvailabilityType.BtWifiOnOff) {
            if (state) {
                mState.onInteractionStatusWirelessOn();
            } else {
                mState.onInteractionStatusWirelessOff();
            }
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppStop() {}

    @Override
    public void onAppResume() {
        MLog.i(ISM_FUNCTION_ID, WSM_APP_RESUME_RECEIVED);
        transitionTo(RejectWirelessOff.getInstance());
    }

    @Override
    public void transitionTo(IWirelessState state) {
        if (state == null) {
            MLog.w(ISM_FUNCTION_ID, WSM_NULL_STATE);
            return;
        }

        MLog.i(
                ISM_FUNCTION_ID,
                WSM_TRANSITION_FROM_TO,
                mState.stateName() + " to " + state.stateName());

        mState.onExit();
        mState = state;
        mState.onEnter();
    }

    private static final class InitialState extends WirelessAbstractState {
        InitialState(IWirelessStateMachine stateMachine) {
            super(stateMachine);
        }
    }
}
