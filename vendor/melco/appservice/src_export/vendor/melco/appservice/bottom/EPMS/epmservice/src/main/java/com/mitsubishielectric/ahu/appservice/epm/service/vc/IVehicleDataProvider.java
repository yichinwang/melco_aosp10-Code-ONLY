/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vc;

/** IVehicleDataProvider an interface to provide vehicle model information */
public interface IVehicleDataProvider {
    /**
     * Get vehicle model information
     *
     * @return vehicle model string
     */
    String getVehicleModel();

    /**
     * Get vehicle's year
     *
     * @return vehicle year integer
     */
    Byte getVehicleYear();
}
