/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;

import android.annotation.NonNull;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginEntityCmd;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Command which provides possibility to add {@link Entity} and top {@link Entity} too */
public class AddEntityCommand extends BasePluginEntityCmd {

    private List<ParcelUuid> mLowerIds;
    private IEntityController mController;

    /**
     * Add top {@link Entity }
     *
     * @param entity - entity to add
     * @param lowerIds - list child entities
     * @param controller - controller
     */
    public AddEntityCommand(
            @NonNull Entity entity,
            @NonNull List<ParcelUuid> lowerIds,
            IEntityController controller) {
        super(entity);
        if (!isNonNull(lowerIds)) {
            throw new IllegalArgumentException("Parameter 'lowerIds' can't be null");
        }
        mLowerIds = new ArrayList<>(lowerIds);
        mController = controller;
    }

    /**
     * Add entity(not top)
     *
     * @param entity - entity to add
     * @param controller - controller
     */
    public AddEntityCommand(@NonNull Entity entity, IEntityController controller) {
        this(entity, Collections.emptyList(), controller);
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
        manager.addTopEntity(entity, mLowerIds, mController, callback);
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

        manager.removeEntity(entity.getId(), callback);
    }

    @Override
    public String toString() {
        return "addEntity( " + mEntity + " )";
    }
}
