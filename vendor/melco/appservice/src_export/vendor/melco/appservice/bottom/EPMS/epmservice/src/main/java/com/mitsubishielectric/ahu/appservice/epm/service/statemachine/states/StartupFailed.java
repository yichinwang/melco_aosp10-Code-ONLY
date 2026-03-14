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

public final class StartupFailed extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IUpdateStatusNotifier mUpdateStatusNotifier;

    public StartupFailed(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon,
            IUpdateStatusNotifier updateStatusNotifier) {
        super(stateMachine, startStopRequestHandler);

        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "DisableEndPoint constructor requires a non null  epmDaemon argument");
        mUpdateStatusNotifier =
                Objects.requireNonNull(
                        updateStatusNotifier,
                        "SwUpdate constructor requires a non null updateStatusNotifier instance");
    }

    @Override
    public void onEnter() {
        if (getContext().getUpdating()) {
            mEpmDaemon.stopUpdate();
            mUpdateStatusNotifier.notifyStatus(EUpdateStatus.ENDPOINT_REBOOT_FAILED);
        }
    }
}
