/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.ParcelUuid;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.EntityEventListenerAdapter;

import java.util.Objects;

/**
 * Listener for events related to Entity changes
 */
public final class EntityEventListener extends EntityEventListenerAdapter {

    private final IEntityProcessor mEntityProcessor;
    private final INetworkBindingProcessor mNetworkBindingProcessor;

    EntityEventListener(IEntityProcessor entityProcessor,
            INetworkBindingProcessor networkBindingProcessor) {
        Objects.requireNonNull(entityProcessor, "TBM.EntityEventListener: " +
                               "IEntityProcessor shouldn't be null");
        mEntityProcessor = entityProcessor;
        mNetworkBindingProcessor = networkBindingProcessor;
    }

    @Override
    public void onAdd(ParcelUuid parcelUuid) {
        mNetworkBindingProcessor.updateBindingStatus(false);
        mEntityProcessor.processEntities(parcelUuid);
    }
}
