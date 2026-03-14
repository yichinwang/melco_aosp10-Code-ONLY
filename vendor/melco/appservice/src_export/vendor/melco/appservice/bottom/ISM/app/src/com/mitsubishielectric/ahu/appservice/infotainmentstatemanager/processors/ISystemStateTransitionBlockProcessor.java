package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

public interface ISystemStateTransitionBlockProcessor {
    /**
     * Method to be called on notification from VCPU about blocking transition to new system state
     *
     * @param state
     */
    void onSystemStateTransitionBlocked(ESystemState state);
}
