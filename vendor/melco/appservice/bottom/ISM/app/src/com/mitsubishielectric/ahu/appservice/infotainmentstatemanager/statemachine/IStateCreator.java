/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** IStateCreator - is an interface to create InfotainmentStateManager FSM's states. */
public interface IStateCreator {
    /**
     * create - creates new instance of FSM state.
     *
     * @return - FSM state.
     */
    IIsmFsmState create(IIsmStateMachine stateMachine);
}
