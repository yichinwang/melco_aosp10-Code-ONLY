/**
 * @file       IVehicleFcaContainerModel.java
 * @brief      IVehicleFcaContainerModel interface implementation of VehicleFcaContainerModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.fcaapp;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief IVehicleFcaContainerModel interface implementation of VehicleFcaContainerModel.
 */
public interface IVehicleFcaContainerModel {

    /**
     * @brief Interface to open Second party app
     * @param packageNo : Package No
     */
    void openSecondPartyApp(int packageNo);

    /**
     * @brief Interface to get Package list
     * @return ArrayList of SettingsListItem : package list
     */
    ArrayList<SettingsListItem> getPackageList();
}
