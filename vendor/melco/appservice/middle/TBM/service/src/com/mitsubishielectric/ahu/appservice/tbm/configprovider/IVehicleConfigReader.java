/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

/**
 * Interface for reading values from VehicleConfig
 */
public interface IVehicleConfigReader {
    /**
     * Read byte value from VehicleConfig
     * @param key - parameter name to be read from VehicleConfig
     * @return value for requested key - byte
     */
    byte getByte(String key);

    /**
     * Read string value from VehicleConfig
     * @param key - parameter name to be read from VehicleConfig
     * @return value for requested key - string
     */
    String getString(String key);
}
