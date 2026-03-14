/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AUNP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftUserOnNotificationProcessor;
import java.util.ArrayList;
import java.util.List;

/** Notifies internal listeners about antitheft and UserOnOff state change */
public final class AntitheftUserNotificationProcessor
        implements IAntitheftUserOnNotificationProcessor {
    private final List<IAntitheftUserProcessorListener> mListeners;

    public AntitheftUserNotificationProcessor(List<IAntitheftUserProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. AntitheftUserNotificationProcessor: "
                            + "list of listeners contains null");
        }
    }

    @Override
    public void onAntitheftUserOnStateChanged(boolean antitheftState, boolean userState) {
        for (IAntitheftUserProcessorListener listener : mListeners) {
            try {
                listener.onAntitheftUserOnStateChanged(antitheftState, userState);
            } catch (Exception e) {
                logException(AUNP_NOTIF_LISTENER_FAIL, e);
            }
        }
    }
}
