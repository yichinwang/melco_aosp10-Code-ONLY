package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.android.internal.util.StateMachine;

/**
 * The interface for save and restore {@link StateMachine} state after reboot
 */
public interface IPersistable {
    /**
     * Restore persisted state
     *
     * @param defaultState will be returned, when persisted state not found
     * @return persisted state
     */
    AbstractState restoreOrDefault(final AbstractState defaultState);

    /**
     * Persist state
     *
     * @param state to be restored
     */
    void persist(AbstractState state);

    /**
     * Reset persisted state
     */
    void reset();
}
