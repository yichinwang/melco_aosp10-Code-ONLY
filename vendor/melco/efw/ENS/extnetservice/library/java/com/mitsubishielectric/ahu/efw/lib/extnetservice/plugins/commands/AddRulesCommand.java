/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginConfigCmd;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;

/** Command which sets {@link NetFilterCommand} */
public class AddRulesCommand extends BasePluginConfigCmd {

    public AddRulesCommand(IReader config, String ifaceName) {
        super(config, ifaceName);
    }

    /**
     * Process action related with config and iface
     *
     * @param config - {@link IReader} to processing
     * @param iface - iface to processing
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     * @param callback - {@link PluginCallback} to get action result
     */
    @Override
    protected void processAction(
            IReader config,
            String iface,
            ExtNetworkControllerManager manager,
            PluginCallback callback) {
        callback.onFinish(ResultCode.RC_OK.getCode(), "Not implemented");
    }

    @Override
    public String toString() {
        return "addRules() not implemented";
    }
}
