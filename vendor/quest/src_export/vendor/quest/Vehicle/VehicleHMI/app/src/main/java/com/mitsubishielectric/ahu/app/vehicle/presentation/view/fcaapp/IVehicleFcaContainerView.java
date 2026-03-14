/**
 * @file       IVehicleFcaContainerView.java
 * @brief      This Class provides Interface details of VehicleFcaContainerFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.fcaapp;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.FcaAppInfo;

public interface IVehicleFcaContainerView {

    /**
     * @brief Interface to load second party app
     * @param fcaAppInfo : Fca app info
     */
    void loadSecondPartyApp(FcaAppInfo fcaAppInfo);
}
