/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.EVpsEvent;
import java.util.Objects;

public final class VpsTaskCreator implements IVpsTaskCreator {
    private final IVpsEventListener mVpsEventListener;

    public VpsTaskCreator(IVpsEventListener vpsEventListener) {
        mVpsEventListener =
                Objects.requireNonNull(
                        vpsEventListener, "VpsTaskCreator constructor requires a non null argumet");
    }

    @Override
    public Runnable create(EVpsEvent event) {
        return new VpsEventTask(mVpsEventListener, event);
    }
}
