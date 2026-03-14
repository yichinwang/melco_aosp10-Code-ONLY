/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.esm;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEsmConnecetedEventListener;
import java.util.Objects;

public final class EsmConnectedTaskCreator implements IEsmConnectedTaskCreator {
    private final IEsmConnecetedEventListener mEsmConnecetedEventListener;

    public EsmConnectedTaskCreator(IEsmConnecetedEventListener esmConnecetedEventListener) {
        mEsmConnecetedEventListener =
                Objects.requireNonNull(
                        esmConnecetedEventListener,
                        "EsmConnecntdTaskCreator constructor requires a non null argument");
    }

    @Override
    public Runnable create() {
        return new EsmConnectedTask(mEsmConnecetedEventListener);
    }
}
