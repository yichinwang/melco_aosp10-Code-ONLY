/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

/**
 * Exception to be thrown when error occurs during reading from vehicle config
 */
public class VehicleConfigException extends RuntimeException {
    public VehicleConfigException() {
        super();
    }

    public VehicleConfigException(String message) {
        super(message);
    }

    public VehicleConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
