/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EAmmRequest;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IAmmEventListener;

public final class AmmTaskCreator implements IAmmTaskCreator {
    private final IAmmEventListener mAmmEventListener;

    public AmmTaskCreator(IAmmEventListener ammEventListener) {
        mAmmEventListener = ammEventListener;
    }

    @Override
    public Runnable create(EAmmRequest request) {
        return new AmmRequestNotificationTask(mAmmEventListener, request);
    }
}
