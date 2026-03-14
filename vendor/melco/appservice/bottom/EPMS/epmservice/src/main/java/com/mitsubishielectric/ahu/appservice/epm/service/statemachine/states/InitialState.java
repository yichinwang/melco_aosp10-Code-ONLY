/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;

public final class InitialState extends AbstractEpmsState {
    public InitialState(
            IEpmsStateMachine stateMachine, IStartStopRequestHandler startStopRequestHandler) {
        super(stateMachine, startStopRequestHandler);
    }

    @Override
    public void onEsmConnected() {
        transitionTo(CheckCarline.class);
    }
}
