/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.ParcelUuid;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;

/**
 * Interface for adding new Entities into ExtNetworkManager
 */
public interface IEntityProcessor {
    /**
     * Adds two entities to IExtNetworkControllerBinder on top of existing entity
     * @param id ID of an existing entity on top of which new ones should be added
     */
    void processEntities(ParcelUuid id);

    /**
     * Sets binder for interacting with ExtNetworkManager
     * @param binder
     */
    void setBinder(IExtNetworkControllerBinder binder);
}
