/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IStartStopStreamResultNotifier;
import java.util.Objects;

/**
 * StartStopRequestHandlerUsbDisconnected initially must be used with other states except
 * NormalOperation {@link com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states}.
 */
public final class StartStopRequestHandlerUsbDisconnected implements IStartStopRequestHandler {
    private final IStartStopStreamResultNotifier mStartStopStreamResultNotifier;

    public StartStopRequestHandlerUsbDisconnected(
            IStartStopStreamResultNotifier startStopStreamResultNotifier) {
        mStartStopStreamResultNotifier =
                Objects.requireNonNull(
                        startStopStreamResultNotifier,
                        "NormalOperation constructor requires a non null startStopStreamResultNotifier "
                                + "argument");
    }

    @Override
    public void startStream() {
        mStartStopStreamResultNotifier.notifyStartResult(EStartStopStreamResult.USB_DISCONNECTED);
    }

    @Override
    public void stopStream() {
        mStartStopStreamResultNotifier.notifyStopResult(EStartStopStreamResult.USB_DISCONNECTED);
    }
}
