/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.DSNP_DRIVER_DOOR_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.DSNP_SUBSCRIBE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.DSNP_SUBSCRIBE_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Notifies internal listeners about driver door status change */
public final class DoorStatusNotificationProcessor implements IDoorStatusNotificationProcessor {
    private final List<IDoorStatusNotificationProcessorListener> mListeners;
    private EDriverDoorStatus mDoorStatus = EDriverDoorStatus.DEFAULT;

    public DoorStatusNotificationProcessor(
            List<IDoorStatusNotificationProcessorListener> listeners) {
        mListeners =
                new ArrayList<>(
                        Objects.requireNonNull(
                                listeners,
                                "ISM.DoorStatusNotificationProcessor: "
                                        + "IDoorStatusNotificationProcessorListener should be not null"));
    }

    @Override
    public void onDoorStatusNotification(EDriverDoorStatus status) {
        if (mDoorStatus != status) {
            MLog.i(ISM_FUNCTION_ID, DSNP_DRIVER_DOOR_STATUS, status.toString());
            mDoorStatus = status;

            for (IDoorStatusNotificationProcessorListener listener : mListeners) {
                listener.onDoorStatusChanged(status);
            }
        }
    }

    public void subscribe(IDoorStatusNotificationProcessorListener listener) {
        Objects.requireNonNull(
                listener,
                "ISM.DoorStatusNotificationProcessor: "
                        + "IDoorStatusNotificationProcessorListener should be not null");

        if (mListeners.contains(listener)) {
            MLog.w(ISM_FUNCTION_ID, DSNP_SUBSCRIBE_FAIL);
        } else {
            MLog.i(ISM_FUNCTION_ID, DSNP_SUBSCRIBE);
            mListeners.add(listener);
        }
    }
}
