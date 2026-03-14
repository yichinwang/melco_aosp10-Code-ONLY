/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ANP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftNotificationProcessor;
import java.util.ArrayList;
import java.util.List;

/** Notifies listeners about antitheft state change */
public final class AntitheftNotificationProcessor implements IAntitheftNotificationProcessor {
    private final List<IAntitheftProcessorListener> mListeners;
    private boolean mAntitheftState;

    public AntitheftNotificationProcessor(List<IAntitheftProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "AntitheftNotificationProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public void onAntitheftStateChanged(boolean state) {
        if (state != mAntitheftState) {
            mAntitheftState = state;
            for (IAntitheftProcessorListener listener : mListeners) {
                try {
                    listener.onAntitheftStateChanged(state);
                } catch (Exception e) {
                    logException(ANP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }
}
