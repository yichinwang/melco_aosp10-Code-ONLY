package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

public interface ISystemStateTransitionBlockProcessorListener {
    /**
     * Action to be performed when transition to new system state is blocked
     *
     * @param state - state transition from is blocked
     */
    void onSystemStateTransitionBlocked(ESystemState state);
}
