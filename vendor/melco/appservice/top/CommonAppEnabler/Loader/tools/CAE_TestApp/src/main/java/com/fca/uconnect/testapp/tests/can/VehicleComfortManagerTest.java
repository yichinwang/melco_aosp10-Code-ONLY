/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests.can;

import com.fca.uconnect.managers.IVehicleComfortManager.FcaIVehicleComfortManagerCallback;
import com.fca.uconnect.testapp.FcaCallback;

public class VehicleComfortManagerTest extends CANManagerTest {
    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static final CanCallback sCallback =
            new CanCallback(FcaIVehicleComfortManagerCallback.class);

    @Override
    public FcaCallback getFcaCallback() {
        if (!isFcaCallbackInteractedWith) {
            return null;
        } else {
            return sCallback;
        }
    }

    @Override
    protected Object parseCallbackArgument(String cbName) {
        Object cb = null;

        if (cbName.equals("FcaIVehicleComfortManagerCallback")) {
            cb = sCallback.get();
        }
        return cb;
    }
}
