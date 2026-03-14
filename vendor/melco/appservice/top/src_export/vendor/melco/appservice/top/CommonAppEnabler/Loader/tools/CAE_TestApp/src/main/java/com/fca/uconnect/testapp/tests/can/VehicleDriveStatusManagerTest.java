/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests.can;

import com.fca.uconnect.managers.IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback;
import com.fca.uconnect.testapp.FcaCallback;

public class VehicleDriveStatusManagerTest extends CANManagerTest {
    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static CanCallback sCallback =
            new CanCallback(FcaIVehicleDriveStatusManagerCallback.class);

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

        if (cbName.equals("FcaIVehicleDriveStatusManagerCallback")) {
            cb = sCallback.get();
        }
        return cb;
    }
}
