package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;

/**
 * This interface is intended to separate logic of triggering infotainment states from decision
 * logic (what state should be active based on priority of states)
 */
public interface IInfotainmentStateControl {
    /**
     * Add active infotainment state in list of active states
     *
     * @param infotainmentState EISState, enum representing infotainment states
     */
    void addState(EISState infotainmentState);

    /**
     * Remove inactive infotainment state from list of active states
     *
     * @param infotainmentState EISState, enum representing infotainment states
     */
    void removeState(EISState infotainmentState);
}
