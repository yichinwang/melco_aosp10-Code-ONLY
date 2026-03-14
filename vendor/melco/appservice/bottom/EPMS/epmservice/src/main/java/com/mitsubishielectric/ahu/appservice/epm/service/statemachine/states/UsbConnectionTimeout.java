/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateStatusNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import java.util.Objects;

public final class UsbConnectionTimeout extends AbstractEpmsState {
    private final IUpdateStatusNotifier mUpdateStatusNotifier;
    private final IEpmDaemonAdapter mEpmDaemon;

    public UsbConnectionTimeout(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IUpdateStatusNotifier updateStatusNotifier,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mUpdateStatusNotifier =
                Objects.requireNonNull(
                        updateStatusNotifier,
                        "SwUpdate constructor requires a non null updateStatusNotifier instance");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "UsbConnectionTimeout constructor requires a non null epmDaemon argument");
    }

    @Override
    public void onEnter() {
        // If USB connection timeout happened during updating, update process should be immediately
        // stopped and FOTA should be notified about failure
        if (getContext().getUpdating()) {
            mEpmDaemon.usbConnectionTimeout();
        } else {
            transitionTo(RequestHwReset.class);
        }
    }

    @Override
    public void onUsbConnected() {
        transitionTo(PrepareAvdeccComminication.class);
    }

    @Override
    public void onUsbDisconnected() {
        // there is no need to handle usb disconnection here, so suppress
        // unwanted call by definition of an empty method
    }

    @Override
    public void onUpdateResult(EUpdateStatus updateStatus) {
        mUpdateStatusNotifier.notifyStatus(updateStatus);
        getContext().setUpdating(false);
    }

    @Override
    public void onHwResetRequested() {
        transitionTo(WaitForUsbConnected.class);
    }
}
