/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GLP_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GLP_NOTIFY_LISTENERS_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;

/** This class processes incoming notification about geolocation popup status change */
public final class GeolocationPopupStatusProcessor implements IGeolocationPopupStatusProcessor {
    private final List<IGeolocationPopupStatusProcessorListener> mListeners;
    private EGeolocationPopupStatus mGeolocationPopupStatus = EGeolocationPopupStatus.HIDE;

    public GeolocationPopupStatusProcessor(
            List<IGeolocationPopupStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
        if (listeners.contains(null)) {
            throw new IllegalArgumentException(
                    "GeolocationPopupStatusProcessor: " + "list of listeners contains null");
        }
    }

    @Override
    public synchronized void onGeolocationPopupStatusNotification(EGeolocationPopupStatus status) {
        if (status != mGeolocationPopupStatus) {
            mGeolocationPopupStatus = status;
            MLog.i(ISM_FUNCTION_ID, GLP_NEW_STATUS, status.toString());

            for (IGeolocationPopupStatusProcessorListener listener : mListeners) {
                try {
                    listener.onGeolocationPopupStatusChanged(status);
                } catch (Exception e) {
                    logException(GLP_NOTIFY_LISTENERS_FAIL, e);
                }
            }
        }
    }
}
