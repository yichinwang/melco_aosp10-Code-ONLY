/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LFP_LOGGING_FEASIBILITY_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LFP_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/**
 * This class notifies logging key combination operation feasibility status changing to internal
 * listeners
 */
public final class LoggingFeasibilityProcessor implements ILoggingFeasibilityProcessor {
    private final List<ILoggingFeasibilityProcessorListener> mListeners;
    private ELoggingFeasibilityState mLoggingFeasibilityState = ELoggingFeasibilityState.NOT_VALID;

    public LoggingFeasibilityProcessor(List<ILoggingFeasibilityProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. LoggingFeasibilityProcessor. " + "List of listeners contains null");
        }
    }

    @Override
    public void onLoggingFeasibilityStateChanged(ELoggingFeasibilityState state) {
        if (mLoggingFeasibilityState != state) {
            mLoggingFeasibilityState = state;
            MLog.i(ISM_FUNCTION_ID, LFP_LOGGING_FEASIBILITY_CHANGED, state.toString());
            for (ILoggingFeasibilityProcessorListener listener : mListeners) {
                try {
                    listener.onLoggingFeasibilityStateChanged(state);
                } catch (Exception e) {
                    logException(LFP_NOTIFY_LISTENER_FAIL, e);
                }
            }
        }
    }
}
