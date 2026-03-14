/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import java.util.Objects;

public final class VehicleConfigReaderAdapter implements IVehicleConfigReader {

    private VehicleConfigManager mVehicleConfigManager;

    public VehicleConfigReaderAdapter(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager = Objects.requireNonNull(vehicleConfigManager,
                "VehicleConfigReaderAdapter: vehicleConfigManager is null");
    }

    @Override
    public byte getByte(String key) throws VehicleConfigException {
        VCByte result = new VCByte();
        if (mVehicleConfigManager.getByte(key, result) != ERR_SUCCESS) {
            throw new VehicleConfigException("Failed to read value for key: " + key);
        }
        return result.value;
    }

    @Override
    public String getString(String key) throws VehicleConfigException {
        VCString result = new VCString();
        if (mVehicleConfigManager.getString(key, result) != ERR_SUCCESS) {
            throw new VehicleConfigException("Failed to read value for key: " + key);
        }
        return result.value;
    }
}
