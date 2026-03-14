/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.BT_WIFI_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.BT_WIFI_INACTIVE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IBtAndWifiNotificationProcessor;
import java.io.InvalidObjectException;

public class BtAndWifiNotificationReceiver extends AbstractNotificationReceiver {
    private final IBtAndWifiNotificationProcessor mProcessor;

    public BtAndWifiNotificationReceiver(IBtAndWifiNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.BT_WIFI_MODE_INDEX];
        switch (value) {
            case BT_WIFI_INACTIVE:
                mProcessor.onBtAndWifiNotification(false);
                break;
            case BT_WIFI_ACTIVE:
                mProcessor.onBtAndWifiNotification(true);
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. BtAndWifiNotificationReceiver. "
                                + "Incorrect CPU command data: "
                                + value);
        }
    }
}
