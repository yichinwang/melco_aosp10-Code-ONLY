/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import org.junit.Test;

import static org.junit.Assert.*;

public class VehicleConfigExceptionTest {

    @Test
    public void exceptionWithDefaultConstructor() {
        final VehicleConfigException mVehicleConfigException = new VehicleConfigException();

        assertNull(mVehicleConfigException.getMessage());
    }

    @Test
    public void exceptionWithMessage() {
        final String message = "Error";
        final VehicleConfigException mVehicleConfigException = new VehicleConfigException(message);

        assertEquals(message, mVehicleConfigException.getMessage());
    }

    @Test
    public void exceptionWithMessageAndCause() {
        final String message = "Error";
        final Throwable cause = new Throwable("Throwable");

        final VehicleConfigException mVehicleConfigException =
                new VehicleConfigException(message, cause);

        assertEquals(message, mVehicleConfigException.getMessage());
        assertEquals(cause, mVehicleConfigException.getCause());
    }

}
