package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Error;

public final class VehicleConfigManager {

    static VehicleConfigManager mConfigManager = new VehicleConfigManager();

    public static void setReaderBinder(IBinder vehicleConfigBinder) {

    }

    public static VehicleConfigManager getInstance() {
        return mConfigManager;
    }

    public int getString(String key, VCString value) {
        value.value = "Toro";
        return Error.ERR_SUCCESS;
    }

    public int getByte(String key, VCByte vcByte) {
        return Error.ERR_SUCCESS;
    }
}
