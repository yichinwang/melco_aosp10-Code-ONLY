/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddArpEntryCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddLinkPropertiesByEntityCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

public final class PluginUtils {

    private PluginUtils() {}

    public static void configureLinkByEntity(Entity entity) {
        executeCommand(new AddLinkPropertiesByEntityCommand(entity));
        entity.getExtraData(ArpEntry.class)
                .forEach(
                        arp -> {
                            arp.setDev(entity.getExtraData(IFNAME));
                            executeCommand(new AddArpEntryCommand(arp));
                        });
    }

    private static void executeCommand(ICommand command) {
        TransactCommand cmdExecutor = new TransactCommand();
        cmdExecutor.addCmd(command);
        cmdExecutor.execute(ExtNetworkControllerManager.getInstance());
    }
}
