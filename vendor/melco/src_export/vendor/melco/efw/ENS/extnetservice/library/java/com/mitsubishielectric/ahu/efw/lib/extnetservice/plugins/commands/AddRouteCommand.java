/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginConfigCmd;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;

/** Command which sets routes */
public class AddRouteCommand extends BasePluginConfigCmd {

    private LinuxRoute mRoute;

    /**
     * Add route by {@link IReader} and custom interface
     *
     * @param route {@link LinuxRoute} which store all info for route
     */
    public AddRouteCommand(
            @NonNull LinuxRoute route, @NonNull IReader config, @NonNull String iface) {
        super(config, iface);
        mRoute = route;
    }

    /**
     * Process action related with config and iface
     *
     * @param config - {@link IReader} not used
     * @param iface - iface not used
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to get action result
     */
    @Override
    protected void processAction(
            IReader config,
            String iface,
            ExtNetworkControllerManager manager,
            PluginCallback callback) {
        manager.addRoute(mRoute, callback);
    }

    @Override
    public String toString() {
        return "addRoute( " + mRoute + " )";
    }
}
