/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.EEnsEvent;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IUsbConnectionTimeoutListener;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import java.util.Objects;

public final class EnsEventTaskCreator implements IEnsEventTaskCreator {
    private final IUsbInterfaceEventListener mUsbInterfaceEventListener;
    private final IUsbConnectionTimeoutListener mUsbConnectionTimeoutListener;

    public EnsEventTaskCreator(
            IUsbInterfaceEventListener usbInterfaceEventListener,
            IUsbConnectionTimeoutListener usbConnectionTimeoutListener) {
        mUsbInterfaceEventListener =
                Objects.requireNonNull(
                        usbInterfaceEventListener,
                        "EnsEventTaskCreator constructor requires a non null "
                                + "IUsbInterfaceEventListener argument");
        mUsbConnectionTimeoutListener =
                Objects.requireNonNull(
                        usbConnectionTimeoutListener,
                        "EnsEventTaskCreator constructor requires a non null "
                                + "IUsbConnectionTimeoutListener argument");
    }

    @Override
    public Runnable createUsbConnectionNotificationTask(EEnsEvent event) {
        return new UsbConnectionNotificationTask(mUsbInterfaceEventListener, event);
    }

    @Override
    public Runnable createUsbConnectionTimeoutNotificationTask() {
        return new UsbConnectionTimeoutNotificationTask(mUsbConnectionTimeoutListener);
    }
}
