/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HVAC_PROCESSOR_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HVAC_PROCESSOR_NOTIFY_LISTENER_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** This is an implementation of IHvacPopupStatusProcessor */
public final class HvacPopupStatusProcessor implements IHvacPopupStatusProcessor {
    private EHvacPopupStatus mHvacPopupStatus = EHvacPopupStatus.HIDE;
    private final List<IHvacPopupStatusProcessorListener> mListeners;

    public HvacPopupStatusProcessor(List<IHvacPopupStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "HvacPopupStatusProcessor. List of listeners " + "contains null");
        }
    }

    @Override
    public void onHvacPopupStatusChanged(EHvacPopupStatus status) {
        if (status != mHvacPopupStatus) {
            MLog.i(ISM_FUNCTION_ID, HVAC_PROCESSOR_NEW_STATUS, status.toString());
            mHvacPopupStatus = status;
            for (IHvacPopupStatusProcessorListener listener : mListeners) {
                try {
                    listener.hvacPopupStatusNotification(status);
                } catch (Exception e) {
                    logException(HVAC_PROCESSOR_NOTIFY_LISTENER_FAIL, e);
                }
            }
        }
    }
}
