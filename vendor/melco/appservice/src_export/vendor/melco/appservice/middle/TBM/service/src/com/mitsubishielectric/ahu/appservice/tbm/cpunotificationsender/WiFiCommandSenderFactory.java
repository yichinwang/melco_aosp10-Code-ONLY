/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

/**
 * Creates IWiFiCommandSender for various architectures
 */
public final class WiFiCommandSenderFactory {

    private WiFiCommandSenderFactory() {
    }

    /**
     * Static method for creating IWiFiCommandSender object depending on current architecture.
     * @param cpuComSender
     * @param ipcManagerAdapter
     * @param architectureType
     * @return IWiFiCommandSender inherited object
     */
    public static IWiFiCommandSender createWifiCommandSender(ICpuComSender cpuComSender,
                                                             IIpcManagerAdapter ipcManagerAdapter,
                                                             EArchitectureType architectureType) {
        IWiFiCommandSender sender = null;
        switch (architectureType) {
            case ATL_MI:
                sender = new AtlMiWiFiCommandSender(cpuComSender);
                break;
            case PNET:
                sender = new PNetWiFiCommandSender(cpuComSender);
                break;
            case ATL_HI:
                sender = new AtlHiWiFiCommandSender(ipcManagerAdapter);
                break;
            default:
                break;
       }

       return sender;
    }
}
