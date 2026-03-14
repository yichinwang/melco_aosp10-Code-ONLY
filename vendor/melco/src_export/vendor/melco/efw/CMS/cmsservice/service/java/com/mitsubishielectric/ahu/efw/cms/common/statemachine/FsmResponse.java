/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.statemachine;

import android.support.annotation.NonNull;
import java.util.Objects;

public class FsmResponse {

    private final boolean mResponse;
    private final IState mState;

    public FsmResponse(@NonNull IState state, boolean response) {
        mState = Objects.requireNonNull(state);
        mResponse = response;
    }

    public boolean getResult() {
        return mResponse;
    }

    @NonNull
    public IState getState() {
        return mState;
    }
}
