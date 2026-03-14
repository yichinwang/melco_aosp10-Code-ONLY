/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IStateCreator - is an interface to create EpmsStateMachine FSM's states. */
public interface IStateCreator {
    /**
     * create - creates new instance of FSM state.
     *
     * @return - FSM state.
     */
    IEpmsState create(IEpmsStateMachine stateMachine);
}
