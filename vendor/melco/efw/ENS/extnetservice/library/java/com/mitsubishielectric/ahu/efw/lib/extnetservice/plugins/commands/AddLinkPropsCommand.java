/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.net.LinkAddress;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginConfigCmd;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.List;

/** Command which sets {@link LinkProperties } */
public class AddLinkPropsCommand extends BasePluginConfigCmd {

    private LinkProperties mLinkProperties;

    /**
     * Add {@link LinkProperties} by {@link IReader} and custom interface
     *
     * @param config which store all info for {@link LinkProperties}
     * @param iface iface to processing
     */
    public AddLinkPropsCommand(@NonNull IReader config, @NonNull String iface) {
        super(config, iface);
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
        LinkProperties linkProperties = new LinkProperties();
        linkProperties.setInterfaceName(iface);

        config.getChildElements("Entity").stream()
                .filter(e -> "link".equalsIgnoreCase(e.getAttributeValue("type")))
                .findFirst()
                .ifPresent(
                        linkEntity ->
                                linkProperties.setAvailable(
                                        Boolean.parseBoolean(
                                                linkEntity.getAttributeValue("isAvailable"))));
        List<String> ipPrefixes =
                config.getChildElement("NetConfig")
                        .getChildElement("IPConfig")
                        .getTagValues("IPPrefix");
        for (String prefix : ipPrefixes) {
            if (!TextUtils.isEmpty(prefix)) {
                linkProperties.addLinkAddress(new LinkAddress(prefix));
            }
        }
        manager.setLinkProperties(linkProperties, callback);
        mLinkProperties = linkProperties;
    }

    @Override
    public String toString() {
        return "addLinkProps( " + mLinkProperties + " )";
    }
}
