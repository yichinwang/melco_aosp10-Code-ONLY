/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginEntityCmd;

/**
 * Command which provides possibility to start monitoring required Link Entity by LinkMonitor.
 * Entity type should be {@link Entity.EntityType#LINK}
 */
public class AddLinkCommand extends BasePluginEntityCmd {

    public AddLinkCommand(@NonNull Entity entity) {
        super(entity);
    }

    /**
     * Process action related with entity
     *
     * @param entity - {@link Entity} to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to getting status
     */
    @Override
    protected void processAction(
            Entity entity, ExtNetworkControllerManager manager, PluginCallback callback) {
        manager.addLinkMonitoringTarget(mEntity.getId(), callback);
    }

    /**
     * Revert action related with entity
     *
     * @param entity - {@link Entity} to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to get action result
     */
    @Override
    protected void revertAction(
            Entity entity, ExtNetworkControllerManager manager, PluginCallback callback) {
        manager.removeLinkMonitoringTarget(mEntity.getId(), callback);
    }

    @Override
    public String toString() {
        return "addLinkCommand( " + mEntity + " )";
    }
}
