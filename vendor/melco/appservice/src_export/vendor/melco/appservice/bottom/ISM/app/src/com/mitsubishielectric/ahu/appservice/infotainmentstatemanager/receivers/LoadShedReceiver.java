/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ILoadShedNotificationProcessor;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class handles Interaction status notification (8580h) from V-CPU, Data9 (Infotainment
 * State[Load Shed])
 */
public final class LoadShedReceiver extends AbstractNotificationReceiver {
    private final ILoadShedNotificationProcessor mProcessor;

    public LoadShedReceiver(ILoadShedNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor,
                        "ISM. LoadShedReceiver. ILoadShedNotificationProcessor argument is null");
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.LOAD_SHED_INDEX];
        boolean loadShedStatus;
        switch (value) {
            case (LOAD_SHED_OFF):
                loadShedStatus = false;
                break;
            case (LOAD_SHED_ON):
                loadShedStatus = true;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. LoadShedReceiver. " + "Incorrect CPU command data: " + value);
        }
        mProcessor.onLoadShedNotification(loadShedStatus);
    }
}
