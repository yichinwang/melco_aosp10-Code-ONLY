/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IEpmsStateMachine state machine interface */
public interface IEpmsStateMachine {
    /**
     * transitionTo - perform transition to target state.
     *
     * @param targetState - target state.
     */
    void transitionTo(Class<? extends IEpmsState> targetState);

    /**
     * getContext - get FSM's context.
     *
     * @return context
     */
    IEpmsFsmContext getContext();
}
