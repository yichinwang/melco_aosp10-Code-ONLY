/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import android.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;

/** Command which sets ARP table entry */
public class AddArpEntryCommand implements ICommand {

    private final ArpEntry mArpEntry;

    /**
     * Add ARP entry
     *
     * @param arpEntry {@link ArpEntry} which store all info for route
     */
    public AddArpEntryCommand(@NonNull ArpEntry arpEntry) {
        mArpEntry = arpEntry;
    }

    /**
     * Process action related with config and iface
     *
     * @param manager - {@link ExtNetworkControllerManager} to interaction
     */
    @Override
    public final int execute(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback cb = new PluginCallback();
        manager.addArpEntry(mArpEntry, cb);
        return cb.getResultCode();
    }

    @Override
    public final int rollback(@NonNull ExtNetworkControllerManager manager) {
        PluginCallback callback = new PluginCallback();
        manager.removeArpEntry(mArpEntry, callback);
        return callback.getResultCode();
    }

    @Override
    public String toString() {
        return "addArpEntry( " + mArpEntry + " )";
    }
}
