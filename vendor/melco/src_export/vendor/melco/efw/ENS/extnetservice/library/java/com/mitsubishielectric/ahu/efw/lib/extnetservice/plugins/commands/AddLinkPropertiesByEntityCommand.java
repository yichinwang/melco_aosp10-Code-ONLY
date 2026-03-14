/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.net.LinkAddress;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.BasePluginEntityCmd;

public class AddLinkPropertiesByEntityCommand extends BasePluginEntityCmd {

    private LinkProperties mLinkProperties;

    public AddLinkPropertiesByEntityCommand(@NonNull Entity entity) {
        super(entity);
    }

    @Override
    protected void processAction(
            @NonNull Entity entity,
            @NonNull ExtNetworkControllerManager manager,
            @NonNull PluginCallback callback) {
        LinkProperties linkProperties = new LinkProperties();
        linkProperties.setInterfaceName(entity.getExtraData(Constants.ExtraData.IFNAME));
        linkProperties.setAvailable(entity.isAvailable());
        String ipPrefixes = entity.getExtraData(Constants.ExtraData.IP_PREFIX);
        if (!TextUtils.isEmpty(ipPrefixes)) {
            for (String prefix : ipPrefixes.split(" ")) {
                linkProperties.addLinkAddress(new LinkAddress(prefix));
            }
        }
        manager.setLinkProperties(linkProperties, callback);
        mLinkProperties = linkProperties;
    }

    @Override
    public String toString() {
        return "AddLinkPropertiesByEntity( " + mLinkProperties + " )";
    }
}
