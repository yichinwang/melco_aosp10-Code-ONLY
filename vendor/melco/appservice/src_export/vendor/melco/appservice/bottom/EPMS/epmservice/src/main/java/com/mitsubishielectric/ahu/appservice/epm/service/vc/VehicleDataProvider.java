/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vc;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VC_READ;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VC_READ_ERROR;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VC_READ_YEAR;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VC_READ_YEAR_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.Objects;

/** Read vehicle model value from VehicleConfig */
public final class VehicleDataProvider implements IVehicleDataProvider {
    private static final String VEHICLE_MODEL_NAME = "VEHICLE_MODEL";
    private static final String VEHICLE_YEAR_NAME = "PROXI_MODEL_YEAR";
    private final VehicleConfigManager mVehicleConfigManager;

    public VehicleDataProvider(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager =
                Objects.requireNonNull(
                        vehicleConfigManager,
                        "VehicleDataProvider constructor require a non null "
                                + "vehicleConfigManager argument");
    }

    @Override
    public String getVehicleModel() {
        VCString result = new VCString();
        if (mVehicleConfigManager.getString(VEHICLE_MODEL_NAME, result) == ERR_SUCCESS) {
            MLog.i(EPMS_FUNCTION_ID, VC_READ, result.value);
            return result.value;
        }

        MLog.w(EPMS_FUNCTION_ID, VC_READ_ERROR);
        return "";
    }

    @Override
    public Byte getVehicleYear() {
        VCByte result = new VCByte();
        if (mVehicleConfigManager.getByte(VEHICLE_YEAR_NAME, result) == ERR_SUCCESS) {
            MLog.i(EPMS_FUNCTION_ID, VC_READ_YEAR, (int) result.value);
        } else {
            MLog.w(EPMS_FUNCTION_ID, VC_READ_YEAR_ERROR);
        }

        return result.value;
    }
}
