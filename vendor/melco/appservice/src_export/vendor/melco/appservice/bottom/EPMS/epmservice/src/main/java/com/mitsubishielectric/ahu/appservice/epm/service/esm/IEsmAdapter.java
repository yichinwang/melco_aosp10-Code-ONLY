/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/** Defines interaction with ESM */
public interface IEsmAdapter {
    /**
     * Get instance of VehiclePowerServiceManager
     *
     * @return VehiclePowerServiceManager
     */
    VehiclePowerServiceManager getVehiclePowerServiceManager();

    /**
     * Get instance of VehicleConfigManager
     *
     * @return VehicleConfigManager
     */
    VehicleConfigManager getVehicleConfigManager();

    /** Get instance of ExtNetworkManager */
    ExtNetworkManager getExtNetworkManager();

    /** Get instance of AudioModeManager */
    AudioModeManager getAudioModeManager();
}
