/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_VCMA_GET_DATA;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static java.util.Locale.ENGLISH;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.Objects;

/**
 * VehicleConfigManagerInterfaceAdapter.
 *
 * <p>Java adapter, in pair with VehicleConfigInterface, serve to provide more convenient and java
 * style methods instead VehicleConfigManager class
 */
public final class VehicleConfigManagerAdapter implements VehicleConfigManagerInterface {
    private VehicleConfigManager mVehicleConfig;

    public VehicleConfigManagerAdapter(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfig = vehicleConfigManager;
    }

    @Override
    public int getInt(String key) throws VehicleConfigManagerException {
        Objects.requireNonNull(
                key, "DDC.VehicleConfigManagerAdapter_getInt: key should be not null");

        VCInt refVCInt = new VCInt();

        if (ERR_FAILED != mVehicleConfig.getInt(key, refVCInt)) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    DDC_VCMA_GET_DATA,
                    String.format(ENGLISH, "[getInt(%s) " + "return: %d]", key, refVCInt.value));

            return refVCInt.value;

        } else {
            throw new VehicleConfigManagerException(
                    "VehicleConfigManager.getInt("
                            + key
                            + ") return VehicleConfigManager"
                            + ".ERR_FAILED");
        }
    }

    @Override
    public byte getByte(String key) throws VehicleConfigManagerException {
        Objects.requireNonNull(
                key, "DDC.VehicleConfigManagerAdapter_getByte: key should be not null");

        VCByte refVCByte = new VCByte();
        if (ERR_FAILED != mVehicleConfig.getByte(key, refVCByte)) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    DDC_VCMA_GET_DATA,
                    String.format(ENGLISH, "[getByte(%s) " + "return: %d]", key, refVCByte.value));

            return refVCByte.value;

        } else {
            throw new VehicleConfigManagerException(
                    "VehicleConfigManager.getByte("
                            + key
                            + ") return VehicleConfigManager"
                            + ".ERR_FAILED");
        }
    }
}
