/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTFUP_POWER_BUTTON_PRESSED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionFotaUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on SystemStateTransition FOTA update and calls listeners which implement
 * ISystemStateTransitionFotaUpdateProcessorListener interface. Implements
 * ISystemStateTransitionFotaUpdateNotificationProcessor.
 */
public final class SystemStateTransitionFotaUpdateProcessor
        implements ISystemStateTransitionFotaUpdateNotificationProcessor {
    private final List<ISystemStateTransitionFotaUpdateProcessorListener> mListeners =
            new ArrayList<>();

    public void addListener(ISystemStateTransitionFotaUpdateProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. " + "SystemStateTransitionFotaUpdateProcessor(): listener is NULL"));
    }

    @Override
    public synchronized void notifyPowerButtonPressedFotaUpdate() {
        MLog.i(ISM_FUNCTION_ID, SSTFUP_POWER_BUTTON_PRESSED);

        for (ISystemStateTransitionFotaUpdateProcessorListener listener : mListeners) {
            listener.notifyPowerButtonPressedFotaUpdate();
        }
    }
}
