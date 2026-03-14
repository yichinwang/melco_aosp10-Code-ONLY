/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VehicleConfigManagerExceptionTest {
    @Test
    public void VehicleConfigManagerExceptionWithThrowableTest() {
        final VehicleConfigManagerException cause = new VehicleConfigManagerException("cause");
        final VehicleConfigManagerException e = new VehicleConfigManagerException("message", cause);
        Assert.assertEquals(cause, e.getCause());
    }

    @Test
    public void VehicleConfigManagerExceptionTest() {
        final VehicleConfigManagerException e = new VehicleConfigManagerException("message");
        Assert.assertEquals(e.getMessage(), "message");
    }
}
