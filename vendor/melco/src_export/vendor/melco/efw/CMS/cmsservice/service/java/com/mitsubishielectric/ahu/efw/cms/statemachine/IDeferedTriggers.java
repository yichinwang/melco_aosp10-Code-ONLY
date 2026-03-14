/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.Nullable;

public interface IDeferedTriggers {

    /**
     * Notifies State Machine about Bt connection of device
     *
     * @param mac is a Bluetooth MAC-address
     * @param deviceId is a projection device id
     */
    void notifyBtDeviceAddForUsbConnectedDevice(@Nullable String mac, int deviceId);
}
