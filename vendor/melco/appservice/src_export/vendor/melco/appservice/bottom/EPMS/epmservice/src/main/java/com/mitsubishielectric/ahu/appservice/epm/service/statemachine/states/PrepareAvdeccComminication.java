/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceNameProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;
import java.util.Optional;

public final class PrepareAvdeccComminication extends AbstractEpmsState {
    private final IAvbInterfaceNameProvider mUsbInterfaceInfoProvider;
    private final IEpmDaemonAdapter mEpmDaemon;

    public PrepareAvdeccComminication(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IAvbInterfaceNameProvider avbInterfaceNameProvider,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mUsbInterfaceInfoProvider =
                Objects.requireNonNull(
                        avbInterfaceNameProvider,
                        "PrepareAvdeccComminication constructor requires a non null "
                                + "avbInterfaceNameProvider argument");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "PrepareAvdeccComminication constructor requires a non null "
                                + "epmDaemon argument");
    }

    @Override
    public void onEnter() {
        final Optional<String> interfaceName = mUsbInterfaceInfoProvider.getEavbInterfaceName();

        if (interfaceName.isPresent()) {
            connect(interfaceName.get());
        } else {
            transitionTo(WaitForUsbConnected.class);
        }
    }

    private void connect(String ifName) {
        transitionTo(
                mEpmDaemon.connect(ifName)
                        ? CheckIfEndpointStartedUpCorrectly.class
                        : StartupFailed.class);
    }
}
