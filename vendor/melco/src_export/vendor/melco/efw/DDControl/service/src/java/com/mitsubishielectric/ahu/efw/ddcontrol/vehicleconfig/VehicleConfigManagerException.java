/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig;

/**
 * VehicleConfigManagerException.
 *
 * <p>Java exception serve to provide more like java style error handling by using
 * VehicleConfigManager rather than c++ style error handling by return
 */
public class VehicleConfigManagerException extends RuntimeException {
    // Constructor that accepts a message
    /** @throws when we can`t read config data from Vehicle config (file) */
    public VehicleConfigManagerException(String message, Throwable e) {
        super(message, e);
    }

    /** @throws when we can`t read config data from Vehicle config (file) */
    public VehicleConfigManagerException(String message) {
        super(message);
    }
}
