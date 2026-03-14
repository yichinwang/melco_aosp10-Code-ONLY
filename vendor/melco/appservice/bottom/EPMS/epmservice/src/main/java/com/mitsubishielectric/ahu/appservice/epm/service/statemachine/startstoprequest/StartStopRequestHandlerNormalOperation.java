/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import java.util.Objects;

/**
 * StartStopRequestHandlerNormalOperation initially must be used with {@link
 * com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.NormalOperation} state on
 * start/stop stream event
 */
public final class StartStopRequestHandlerNormalOperation implements IStartStopRequestHandler {
    private final IEpmDaemonAdapter mEpmDaemon;

    public StartStopRequestHandlerNormalOperation(IEpmDaemonAdapter epmDaemon) {
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "NormalOperation constructor requires a non null epmDaemon argument");
    }

    @Override
    public void startStream() {
        mEpmDaemon.startAudioStream();
    }

    @Override
    public void stopStream() {
        mEpmDaemon.stopAudioStream();
    }
}
