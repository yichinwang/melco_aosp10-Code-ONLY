/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;

/** Parent class for all command which interact with {@link Entity} */
public abstract class BasePluginEntityCmd implements ICommand {

    protected Entity mEntity;

    protected BasePluginEntityCmd(@NonNull Entity entity) {
        if (!isNonNull(entity)) {
            throw new IllegalArgumentException("Parameter 'entity' can't be a null");
        }
        mEntity = entity;
    }

    /** {@link ICommand#execute(ExtNetworkControllerManager)} */
    public final int execute(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback callback = new PluginCallback();
        processAction(mEntity, manager, callback);
        return callback.getResultCode();
    }

    /** {@link ICommand#rollback(ExtNetworkControllerManager)} */
    @Override
    public final int rollback(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback callback = new PluginCallback();
        revertAction(mEntity, manager, callback);
        return callback.getResultCode();
    }

    /**
     * Process action related with entity
     *
     * @param entity - {@link Entity} to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to getting status
     */
    protected abstract void processAction(
            @NonNull Entity entity,
            @NonNull ExtNetworkControllerManager manager,
            @NonNull PluginCallback callback);

    /**
     * Revert action related with entity Default implementation Should be override if you need to
     * roll back your action
     *
     * @param entity - {@link Entity} to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to getting status
     */
    protected void revertAction(
            @NonNull Entity entity,
            @NonNull ExtNetworkControllerManager manager,
            @NonNull PluginCallback callback) {
        callback.onFinish(ResultCode.RC_OK.getCode(), "");
    }
}
