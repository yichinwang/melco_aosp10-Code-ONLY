/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTTFUP_POWER_BUTTON_PRESSED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionTbmFotaUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on SystemStateTransition TBM FOTA update and calls listeners which
 * implement ISystemStateTransitionTbmFotaUpdateProcessorListener interface. Implements
 * ISystemStateTransitionTbmFotaUpdateNotificationProcessor.
 */
public final class SystemStateTransitionTbmFotaUpdateProcessor
        implements ISystemStateTransitionTbmFotaUpdateNotificationProcessor {
    private final List<ISystemStateTransitionTbmFotaUpdateProcessorListener> mListeners =
            new ArrayList<>();

    public void addListener(ISystemStateTransitionTbmFotaUpdateProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SystemStateTransitionTbmFotaUpdateProcessor(): listener is NULL"));
    }

    @Override
    public synchronized void notifyPowerButtonPressedTbmFotaUpdate() {
        MLog.i(ISM_FUNCTION_ID, SSTTFUP_POWER_BUTTON_PRESSED);

        for (ISystemStateTransitionTbmFotaUpdateProcessorListener listener : mListeners) {
            listener.notifyPowerButtonPressedTbmFotaUpdate();
        }
    }
}
