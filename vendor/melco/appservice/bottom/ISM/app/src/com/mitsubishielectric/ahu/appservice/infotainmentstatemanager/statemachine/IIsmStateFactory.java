/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** IIsmStateFactory - is an interface of states factory for IsmStateMachine. */
public interface IIsmStateFactory {

    /**
     * getState - returns IsmStateMachine's state
     *
     * @param stateClass - class of the state to create.
     * @param stateMachine - instance of state machine.
     * @return - instance of state.
     */
    IIsmFsmState getState(Class<? extends IIsmFsmState> stateClass, IIsmStateMachine stateMachine);
}
