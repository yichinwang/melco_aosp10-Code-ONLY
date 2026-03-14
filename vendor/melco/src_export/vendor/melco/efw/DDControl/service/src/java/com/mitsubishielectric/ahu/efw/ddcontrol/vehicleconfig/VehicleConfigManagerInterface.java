/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig;

/**
 * VehicleConfigManagerInterface.
 *
 * <p>Java interface, in pair with VehicleConfigAdapter, serve to provide more convenient and java
 * style methods instead VehicleConfigManager class
 */
public interface VehicleConfigManagerInterface {
    /**
     * @param key the key value (map) that represent num value in config
     * @return value that connect to key value above
     */
    int getInt(String key);
    /**
     * @param key the key value (map) that represent num value in config
     * @return value that connect to key value above.
     */
    byte getByte(String key);
}
