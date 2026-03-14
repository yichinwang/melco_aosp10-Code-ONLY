/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RODP_NOTIF_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RODP_RADIO_OFF_DELAY_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/**
 * This class processes notifications about Radio Off Delay value changes and notifies internal
 * listeners
 */
public final class RadioOffDelayProcessor implements IRadioOffDelayProcessor {

    private final List<IRadioOffDelayProcessorListener> mListeners;
    private int mRadioOffDelay;

    public RadioOffDelayProcessor(List<IRadioOffDelayProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. RadioOffDelayProcessor. " + "List of listeners contains null");
        }
    }

    @Override
    public void onRadioOffDelayNotification(int value) {
        if (value != mRadioOffDelay) {
            mRadioOffDelay = value;
            MLog.i(ISM_FUNCTION_ID, RODP_RADIO_OFF_DELAY_CHANGED, value);

            for (IRadioOffDelayProcessorListener listener : mListeners) {
                try {
                    listener.onRadioOffDelayChanged(value);
                } catch (Exception e) {
                    logException(RODP_NOTIF_LISTENER_FAIL, e);
                }
            }
        }
    }
}
