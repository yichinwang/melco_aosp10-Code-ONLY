/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;

/** Parent class for all command which interact with {@link IReader} */
public abstract class BasePluginConfigCmd implements ICommand {

    private IReader mConfig;
    private String mIface;

    public BasePluginConfigCmd(@NonNull IReader config, @NonNull String iface) {
        if (config == null || iface == null) {
            throw new IllegalArgumentException("Parameter 'config' or 'iface' can't be null");
        }
        mConfig = config;
        mIface = iface;
    }

    /**
     * Execute current command
     *
     * @param manager - {@link ExtNetworkControllerManager}
     * @return result code {@link ResultCode}
     */
    @Override
    public final int execute(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback callback = new PluginCallback();
        processAction(mConfig, mIface, manager, callback);
        return callback.getResultCode();
    }

    /**
     * Revert all changes if command executions doesn't successful
     *
     * @param manager {@link ExtNetworkControllerManager}
     * @return result code {@link ResultCode}
     */
    @Override
    public final int rollback(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback callback = new PluginCallback();
        revertAction(mConfig, mIface, manager, callback);
        return callback.getResultCode();
    }

    /**
     * Process action related with config and iface
     *
     * @param config - {@link IReader} to processing
     * @param iface - iface to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to getting status
     */
    protected abstract void processAction(
            @NonNull IReader config,
            @NonNull String iface,
            @NonNull ExtNetworkControllerManager manager,
            @NonNull PluginCallback callback);

    /**
     * Revert action related with config and iface
     *
     * @param config - {@link IReader} to processing
     * @param iface - iface to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to getting status
     */
    protected void revertAction(
            @NonNull IReader config,
            @NonNull String iface,
            @NonNull ExtNetworkControllerManager manager,
            @NonNull PluginCallback callback) {
        callback.onFinish(ResultCode.RC_OK.getCode(), "");
    }
}
