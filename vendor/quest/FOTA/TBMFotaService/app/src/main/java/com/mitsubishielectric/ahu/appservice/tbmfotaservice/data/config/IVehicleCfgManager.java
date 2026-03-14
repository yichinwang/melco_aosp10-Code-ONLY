package com.mitsubishielectric.ahu.appservice.tbmfotaservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

public interface IVehicleCfgManager {

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param readerBinder : VehicleConfigServiceReader binder
     */
    void setVehicleConfigReaderBinder(IBinder readerBinder);

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param writerBinder : VehicleConfigServiceWriter binder
     */
    void setVehicleConfigWriterBinder(IBinder writerBinder);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    int getByte(String key, VCByte value);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCString to store the config value.
     * @return int : Error status.
     */
    int getString(String key, VCString value);
}
