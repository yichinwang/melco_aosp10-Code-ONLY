/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import java.util.Objects;

public final class NoCallHandler {

    private final ICallFinalizer mCallFinalizer;

    public NoCallHandler(ICallFinalizer callFinalizer) {
        mCallFinalizer = Objects.requireNonNull(callFinalizer);
    }

    public void resetCallRequest() {
        mCallFinalizer.onCallEnded();
    }
}
