/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRP_NORMAL_APP_STARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRP_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRP_NOTIFY_READY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HLMRP_READY_DISPLAY_FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * This class activates Last Mode Ready status after receiving both "OnNormalAppStarted" and
 * "readyToDisplayFullHmi"
 */
public final class HmiLastModeReadyProcessor extends HmiEventListenerStub
        implements INormalAppServicesStartListener {
    private final List<IHmiLastModeReadyProcessorListener> mListeners;
    private AtomicBoolean mFullHmiReady = new AtomicBoolean(false);
    private AtomicBoolean mNormalAppStarted = new AtomicBoolean(false);

    public HmiLastModeReadyProcessor(List<IHmiLastModeReadyProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. HmiLastModeReadyProcessor: list of listeners contains null");
        }
    }

    @Override
    public void onNormalAppServicesStarted() {
        MLog.i(ISM_FUNCTION_ID, HLMRP_NORMAL_APP_STARTED);
        mNormalAppStarted.set(true);
        if (mFullHmiReady.get()) {
            notifyLastModeReady();
        }
    }

    @Override
    public void readyToDisplayFullHmi() {
        MLog.i(ISM_FUNCTION_ID, HLMRP_READY_DISPLAY_FULL_HMI);
        mFullHmiReady.set(true);
        if (mNormalAppStarted.get()) {
            notifyLastModeReady();
        }
    }

    private void notifyLastModeReady() {
        MLog.i(ISM_FUNCTION_ID, HLMRP_NOTIFY_READY);
        for (IHmiLastModeReadyProcessorListener listener : mListeners) {
            try {
                listener.onHmiLastModeReady();
            } catch (Exception e) {
                logException(HLMRP_NOTIFY_LISTENER_FAIL, e);
            }
        }
    }
}
