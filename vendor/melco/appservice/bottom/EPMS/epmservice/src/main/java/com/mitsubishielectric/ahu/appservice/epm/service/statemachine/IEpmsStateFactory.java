/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IEpmsStateFactory - is an interface of states factory for EpmsStateMachine. */
public interface IEpmsStateFactory {
    /**
     * getState - returns LssStateMachine's state.
     *
     * @param stateClass - class of the state to create.
     * @param stateMachine - instance of state machine.
     * @return - instance of state.
     */
    IEpmsState getState(Class<? extends IEpmsState> stateClass, IEpmsStateMachine stateMachine);
}
