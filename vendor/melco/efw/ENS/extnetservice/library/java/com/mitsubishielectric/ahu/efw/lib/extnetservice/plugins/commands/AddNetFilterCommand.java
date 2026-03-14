/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

/** Add iptables entry command executor */
public class AddNetFilterCommand implements ICommand {

    private final NetFilterCommand mNetFilter;

    /**
     * Add iptables entry
     *
     * @param netFilter {@link NetFilterCommand} iptables command
     */
    public AddNetFilterCommand(@NonNull NetFilterCommand netFilter) {
        mNetFilter = netFilter;
    }

    /**
     * Process action
     *
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     */
    @Override
    public final int execute(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback cb = new PluginCallback();
        manager.addIpFilter(mNetFilter, cb);
        return cb.getResultCode();
    }

    /**
     * Rollback action
     *
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     */
    @Override
    public final int rollback(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback cb = new PluginCallback();
        manager.removeIpFilter(mNetFilter, cb);
        return cb.getResultCode();
    }

    @Override
    public String toString() {
        return "addNetFilterCommand( " + mNetFilter + " )";
    }
}
