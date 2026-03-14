/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/** This interface is responsible for provide external dependencies instances */
public interface IExtendedServiceManagerAdapter {

    /** Provide {@link CpuComManager} */
    CpuComManager getCpuComManager();

    /** Provide {@link ExternalInputKeyManager} */
    ExternalInputKeyManager getExternalInputKeyManager();

    /** Provide {@link PopupManager} */
    PopupManager getPopupManager();

    /** Provide {@link ConnectionManagementServiceManager} */
    ConnectionManagementServiceManager getConnectionManagementServiceManager();

    /** Provide {@link VehiclePowerServiceManager} */
    VehiclePowerServiceManager getVehiclePowerServiceManager();

    /** Provide {@link VehicleConfigManager} */
    VehicleConfigManager getVehicleConfigManager();

    /** Provide {@link LogdogLogRequestManager} */
    LogdogLogRequestManager getLogdogLogRequestManager();
}
