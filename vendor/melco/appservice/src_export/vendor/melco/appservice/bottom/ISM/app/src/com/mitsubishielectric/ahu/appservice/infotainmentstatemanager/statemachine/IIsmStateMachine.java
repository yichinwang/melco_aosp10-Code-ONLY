/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** IIsmStateMachine - is and interface of InfotainmentStateManager's FSM. */
public interface IIsmStateMachine {
    /**
     * transitionTo - perform transition to target state.
     *
     * @param targetState - target state.
     */
    void transitionTo(Class<? extends IIsmFsmState> targetState);

    /**
     * getContext - get FSM's context.
     *
     * @return context
     */
    IIsmFsmContext getContext();
}
