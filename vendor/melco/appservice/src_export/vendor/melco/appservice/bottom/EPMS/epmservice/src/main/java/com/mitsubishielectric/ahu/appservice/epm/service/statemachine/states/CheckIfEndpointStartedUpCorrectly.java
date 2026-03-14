/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import java.util.Objects;

public final class CheckIfEndpointStartedUpCorrectly extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IEndPointStatusHolder mEndPointStatusHolder;

    public CheckIfEndpointStartedUpCorrectly(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon,
            IEndPointStatusHolder endPointStatusHolder) {
        super(stateMachine, startStopRequestHandler);
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "EPMS. CheckIfEndpointStartedUpCorrectly constructor requires a non null "
                                + "epmDaemon argument");
        mEndPointStatusHolder =
                Objects.requireNonNull(
                        endPointStatusHolder,
                        "EPMS. CheckIfEndpointStartedUpCorrectly constructor requires a non null "
                                + "endPointStatusHolder argument");
    }

    @Override
    public void onEnter() {
        if (!mEpmDaemon.checkStartup()) {
            transitionTo(StartupFailed.class);
        }
    }

    @Override
    public void onCheckStartupResult(EStartupResult result, boolean isGetStatusSupported) {
        mEndPointStatusHolder.setEndPointStatus(result);
        getContext().setStartupResult(result);
        getContext().setGetSupportedFlag(isGetStatusSupported);

        if (result == EStartupResult.NO_ERROR_NORMAL_OPERATION
                || result == EStartupResult.NO_ERROR_UNDER_UPDATE) {
            transitionTo(GetCurrentVersion.class);
        } else {
            if (!getContext().getHwResetRequested()) {
                if (getContext().getUpdating()) {
                    transitionTo(GetCurrentVersion.class);
                } else {
                    transitionTo(RequestHwReset.class);
                }
            } else {
                if (result == EStartupResult.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED) {
                    transitionTo(GetCurrentVersion.class);
                } else {
                    transitionTo(StartupFailed.class);
                }
            }
        }
    }
}
