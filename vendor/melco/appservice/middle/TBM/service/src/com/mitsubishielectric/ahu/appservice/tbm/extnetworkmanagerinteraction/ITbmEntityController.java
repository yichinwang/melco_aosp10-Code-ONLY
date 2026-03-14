/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;

/**
 * Interface for changing availability for specified Entity in ExtNetworkManager.
 * Binder and uuid should be set at first.
 */
public interface ITbmEntityController {
    /**
     * Sets availability for Entity in ExtNetworkController.
     * Supposed to be set depending on SignalStrength or onAppStop signal.
     * @param available - TBM entity availability
     */
    void setEntityAvailable(boolean available);

    /**
     * Sets binder to ExtNetworkController when TbmNetworkPlugin is registered.
     * @param binder - ExtNetworkControllerBinder binder for TbmNetworkPlugin
     */
    void setBinder(IExtNetworkControllerBinder binder);
}
