/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

/**
 * Interface for a callback function in TbmNetworkPlugin
 */
@FunctionalInterface
public interface IPluginRegisteredNotifier {

    /**
     * Method should be triggered once the plugin is registered in ExtNetworkManager
     */
    void onPluginRegistered();
}
