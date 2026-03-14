/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.fca.uconnect.managers.IFcaBaseInterface;

public class VehicleWarningManager implements IFcaBaseInterface {

    public VehicleWarningManager(IFcaCarServiceInterface serviceConnection) {
    }

    @Override
    public String getManagerVersion() {
        return "1";
    }
}
