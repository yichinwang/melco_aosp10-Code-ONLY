package com.mitsubishielectric.ahu.efw.cms.service;

import android.support.annotation.NonNull;

/** Interface VehicleConfig wrapper. */
public interface IVehicleInfoProvider {
    /** Returns Vehicle line. */
    @NonNull
    VehicleLine getVehicleLine();

    /** Returns manufacturer of the vehicle. */
    @NonNull
    String getVehicleManufacturer();

    /** Returns country code byte */
    byte getCountryCode();
}
