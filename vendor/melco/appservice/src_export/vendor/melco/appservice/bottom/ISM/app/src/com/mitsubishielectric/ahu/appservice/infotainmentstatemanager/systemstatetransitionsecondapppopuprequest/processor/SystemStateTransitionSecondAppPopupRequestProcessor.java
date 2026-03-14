/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SSTSAPRP_POWER_BUTTON_PRESSED_OR_DOOR_OPENED_IN_TIMED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionSecondAppPopupRequestNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on Power Button press or Door opening in Timed during Second App Popup
 * Request in state Pending/Displayed. and calls listeners which implement
 * ISystemStateTransitionSecondAppPopupRequestProcessorListener interface. Implements
 * ISystemStateTransitionSecondAppPopupRequestNotificationProcessor.
 */
public final class SystemStateTransitionSecondAppPopupRequestProcessor
        implements ISystemStateTransitionSecondAppPopupRequestNotificationProcessor {
    private final List<ISystemStateTransitionSecondAppPopupRequestProcessorListener> mListeners =
            new ArrayList<>();

    public void addListener(ISystemStateTransitionSecondAppPopupRequestProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SystemStateTransitionSecondAppPopupRequestProcessor(): listener is NULL"));
    }

    @Override
    public synchronized void notifyPowerButtonPressedOrDoorOpenedInTimed() {
        MLog.i(ISM_FUNCTION_ID, SSTSAPRP_POWER_BUTTON_PRESSED_OR_DOOR_OPENED_IN_TIMED);

        for (ISystemStateTransitionSecondAppPopupRequestProcessorListener listener : mListeners) {
            listener.notifyPowerButtonPressedOrDoorOpenedInTimed();
        }
    }
}
