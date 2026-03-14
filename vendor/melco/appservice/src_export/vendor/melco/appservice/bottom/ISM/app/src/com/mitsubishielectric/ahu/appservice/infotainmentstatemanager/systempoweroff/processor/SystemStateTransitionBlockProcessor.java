package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionBlockProcessor;
import java.util.List;
import java.util.Objects;

/**
 * Receives notification about blocking transition to new system state and broadcasts this
 * notification to all the listeners
 */
public final class SystemStateTransitionBlockProcessor
        implements ISystemStateTransitionBlockProcessor {
    private List<ISystemStateTransitionBlockProcessorListener> mListeners;

    public SystemStateTransitionBlockProcessor(
            List<ISystemStateTransitionBlockProcessorListener> listeners) {
        mListeners = Objects.requireNonNull(listeners, "List of listeners is null");

        if (mListeners.contains(null)) {
            throw new NullPointerException("List of listeners contains null");
        }
    }

    @Override
    public void onSystemStateTransitionBlocked(ESystemState state) {
        for (ISystemStateTransitionBlockProcessorListener listener : mListeners) {
            if (listener != null) {
                listener.onSystemStateTransitionBlocked(state);
            }
        }
    }
}
