/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.statemachine;

import android.support.annotation.NonNull;

public interface IState {

    @NonNull
    FsmResponse handleEvent(
            int eventCode,
            @NonNull IFsmContext fsmContext,
            @NonNull GenericFsmController controller);
}
