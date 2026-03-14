/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTUMUP_POWER_BUTTON_PRESSED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionUsbMapUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on SystemStateTransition USB map update and calls listeners which
 * implement ISystemStateTransitionUsbMapUpdateProcessorListener interface. Implements
 * ISystemStateTransitionUsbMapUpdateNotificationProcessor.
 */
public final class SystemStateTransitionUsbMapUpdateProcessor
        implements ISystemStateTransitionUsbMapUpdateNotificationProcessor {
    private final List<ISystemStateTransitionUsbMapUpdateProcessorListener> mListeners =
            new ArrayList<>();

    public void addListener(ISystemStateTransitionUsbMapUpdateProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SystemStateTransitionUsbMapUpdateProcessor(): listener is NULL"));
    }

    @Override
    public synchronized void notifyPowerButtonPressedUsbMapUpdate() {
        MLog.i(ISM_FUNCTION_ID, SSTUMUP_POWER_BUTTON_PRESSED);

        for (ISystemStateTransitionUsbMapUpdateProcessorListener listener : mListeners) {
            listener.notifyPowerButtonPressedUsbMapUpdate();
        }
    }
}
