/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.fca.uconnect.managers.IFcaBaseInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleACNManager implements IFcaBaseInterface {

    public VehicleACNManager(IFcaCarServiceInterface serviceConnection) {
    }

    @Override
    public String getManagerVersion() {
        return "1";
    }
}
