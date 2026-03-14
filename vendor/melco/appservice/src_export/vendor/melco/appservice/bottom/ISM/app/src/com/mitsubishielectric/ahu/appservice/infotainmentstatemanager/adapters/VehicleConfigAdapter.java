/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VCA_FAILED_READ_SELF_REBOOT_PROPERTY;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.Objects;

public class VehicleConfigAdapter {
    private static final String SELF_REBOOT_LIMIT_PROPERTY_NAME = "ISM.SelfRebootLimit";

    private static final int DEFAULT_SELF_REBOOT_TIMER_LIMIT_VALUE = 69120000; // 8 days

    private VehicleConfigManager mVehicleConfigManager;

    public VehicleConfigAdapter(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager =
                Objects.requireNonNull(
                        vehicleConfigManager,
                        "ISM.VehicleConfigAdapter: VehicleConfigManager should be not null");
    }

    public int readSelfRebootLimitValue() {
        VCInt result = new VCInt();
        if (mVehicleConfigManager.getInt(SELF_REBOOT_LIMIT_PROPERTY_NAME, result) == ERR_SUCCESS) {
            return result.value;
        }

        MLog.w(ISM_FUNCTION_ID, VCA_FAILED_READ_SELF_REBOOT_PROPERTY);

        return DEFAULT_SELF_REBOOT_TIMER_LIMIT_VALUE;
    }
}
