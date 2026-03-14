/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.NOT_DISPLAYED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraNotificationProcessor;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * Calls corresponding processor when receiving command from V-CPU, which contains rear camera info
 */
public final class RearCameraStateReceiver extends AbstractNotificationReceiver {
    private final IRearCameraNotificationProcessor mProcessor;

    public RearCameraStateReceiver(IRearCameraNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor, "RearCameraNotificationProcessor argument is null");
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.REAR_CAMERA_INDEX];
        ERearCameraDisplayState cameraDisplayState;
        switch (value) {
            case (DISPLAYED):
                cameraDisplayState = ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
                break;
            case (NOT_DISPLAYED):
                cameraDisplayState = ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. RearCameraStateReceiver. " + "Incorrect CPU command data: " + value);
        }
        mProcessor.onRearCameraStateChanged(cameraDisplayState);
    }
}
