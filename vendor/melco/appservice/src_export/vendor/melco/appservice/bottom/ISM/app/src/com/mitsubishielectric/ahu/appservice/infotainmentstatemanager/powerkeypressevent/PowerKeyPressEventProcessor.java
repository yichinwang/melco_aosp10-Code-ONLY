/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PKPEP_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PKPEP_POWER_KEY_PRESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** Class is responsible for notifying internal listeners information about press of Power Key */
public final class PowerKeyPressEventProcessor implements IPowerKeyPressEventProcessor {
    private final List<IPowerKeyPressEventListener> mListeners;
    private EPowerKeyOnPressEvent mLastPowerOnKeyPressEvent = EPowerKeyOnPressEvent.RELEASED;

    public PowerKeyPressEventProcessor(List<IPowerKeyPressEventListener> listeners) {
        mListeners = new ArrayList<>(listeners);

        if (mListeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. PowerKeyPressEventProcessor. " + "List of listeners contains null");
        }
    }

    @Override
    public synchronized void onPowerKeyPressEvent(EPowerKeyOnPressEvent event) {
        if (mLastPowerOnKeyPressEvent != event) {
            mLastPowerOnKeyPressEvent = event;
            MLog.i(ISM_FUNCTION_ID, PKPEP_POWER_KEY_PRESS, event.toString());
            for (IPowerKeyPressEventListener listener : mListeners) {
                try {
                    listener.onPowerOnKeyPressEvent(event);
                } catch (Exception e) {
                    logException(PKPEP_NOTIFY_LISTENER_FAIL, e);
                }
            }
        }
    }
}
