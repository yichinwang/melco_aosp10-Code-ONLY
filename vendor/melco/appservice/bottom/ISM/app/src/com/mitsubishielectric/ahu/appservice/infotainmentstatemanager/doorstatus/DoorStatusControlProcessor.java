/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.DSCP_DRIVER_DOOR_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Notifies internal listeners about driver door status change from Open to Close */
public final class DoorStatusControlProcessor implements IDoorStatusNotificationProcessorListener {
    private IDoorStatusNotificationProcessorListener mListener;
    private EDriverDoorStatus mDoorStatus = EDriverDoorStatus.DEFAULT;

    public DoorStatusControlProcessor(IDoorStatusNotificationProcessorListener listener) {
        mListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. DoorStatusControlProcessor: "
                                + "IDoorStatusNotificationProcessorListener should be not null");
    }

    @Override
    public void onDoorStatusChanged(EDriverDoorStatus status) {
        if (mDoorStatus == EDriverDoorStatus.OPEN && status == EDriverDoorStatus.CLOSED) {
            MLog.i(ISM_FUNCTION_ID, DSCP_DRIVER_DOOR_STATUS);
            mListener.onDoorStatusChanged(status);
        }
        mDoorStatus = status;
    }
}
