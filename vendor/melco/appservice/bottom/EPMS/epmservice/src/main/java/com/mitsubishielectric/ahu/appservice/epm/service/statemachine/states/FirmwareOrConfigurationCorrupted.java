/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;

public final class FirmwareOrConfigurationCorrupted extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;

    public FirmwareOrConfigurationCorrupted(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "FirmwareOrConfigurationCorrupted constructor requires a non null "
                                + "epmDaemon argument");
    }

    @Override
    public void onEnter() {}

    @Override
    public void onFotaUpdate(String path) {
        mEpmDaemon.startUpdate(path);
        getContext().setUpdating(true);
        transitionTo(SwUpdate.class);
    }
}
