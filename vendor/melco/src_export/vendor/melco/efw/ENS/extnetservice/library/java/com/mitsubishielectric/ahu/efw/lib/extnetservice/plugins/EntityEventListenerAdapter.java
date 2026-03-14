package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;

/**
 * Default listener for plugins. It is used when plugin does not need to register any listeners.
 * Should be base for all custom EntityEventListener's.
 */
public class EntityEventListenerAdapter extends IEntityEventListener.Stub {

    /**
     * Callback method to process events that new Entity is added to ExtNetworkService
     *
     * @param uuid is an id of the added Entity
     */
    @Override
    public void onAdd(ParcelUuid uuid) {
        // It's default implementation of method onAdd.
        // Must be redefined if needed.
    }

    /**
     * Callback method to process events that Entity is removed from ExtNetworkService
     *
     * @param uuid is an id of the removed Entity
     */
    @Override
    public void onRemove(ParcelUuid uuid) {
        // It's default implementation of method onRemove.
        // Must be redefined if needed.
    }

    /**
     * Callback method to process events that available state of Entity is changed
     *
     * @param uuid is an id of the changed Entity
     * @param event is an event description
     */
    @Override
    public void onAvailableChange(ParcelUuid uuid, ChangeAvailableEvent event) {
        // It's default implementation of method onAvailableChange.
        // Must be redefined if needed.
    }

    /**
     * Callback method to process events that Extra Data of Entity is changed
     *
     * @param uuid is an id of the changed Entity
     * @param event is an event description
     */
    @Override
    public void onExtraDataChange(ParcelUuid uuid, ChangeExtraDataEvent event) {
        // It's default implementation of method onExtraDataChange.
        // Must be redefined if needed.
    }

    /**
     * Callback method to process events that flag of Entity is changed
     *
     * @param uuid is an id of the changed Entity
     * @param event is an event description
     */
    @Override
    public void onFlagChange(ParcelUuid uuid, ChangeFlagEvent event) {
        // It's default implementation of method onFlagChange.
        // Must be redefined if needed.
    }
}
