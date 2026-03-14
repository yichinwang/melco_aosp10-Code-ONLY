/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

/** Remove iptables entry command executor */
public class RemoveNetFilterCommand implements ICommand {

    private final NetFilterCommand mNetFilter;

    /**
     * Remove iptables entry
     *
     * @param netFilter {@link NetFilterCommand} iptables command
     */
    public RemoveNetFilterCommand(@NonNull NetFilterCommand netFilter) {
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
        manager.removeIpFilter(mNetFilter, cb);
        return cb.getResultCode();
    }

    /**
     * Rollback action, unconditional operation without rollback
     *
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     */
    @Override
    public final int rollback(@NonNull ExtNetworkControllerManager manager) {
        return ResultCode.RC_OK.getCode();
    }

    @Override
    public String toString() {
        return "removeNetFilterCommand( " + mNetFilter.toCommand(false) + " )";
    }
}
