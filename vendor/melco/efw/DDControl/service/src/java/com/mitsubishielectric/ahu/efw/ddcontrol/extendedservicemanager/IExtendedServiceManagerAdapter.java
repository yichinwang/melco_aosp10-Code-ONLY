/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/** This interface intended for provide manages for external dependencies */
public interface IExtendedServiceManagerAdapter {

    /** Provide {@link CpuComManager} */
    CpuComManager getCpuComManager();

    /** Provide {@link VehicleConfigManager} */
    VehicleConfigManager getVehicleConfigManager();

    /** Provide {@link VehiclePowerServiceManager} */
    VehiclePowerServiceManager getVehiclePowerServiceManager();
}
