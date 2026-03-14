/**
 * @file       IVehicleFcaContainerPresenter.java
 * @brief      IVehicleFcaContainerPresenter interface implementation of VehicleFcaContainerPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp;

/**
 * @brief IVehicleFcaContainerPresenter interface implementation of VehicleFcaContainerPresenter.
 */
public interface IVehicleFcaContainerPresenter {

    /**
     * @brief Interface to set second part app package name
     * @param packageName : Package Name
     */
    void setSecondPartyAppPackageName(String packageName);

    /**
     * @brief Interface to open second party app
     */
    void openSecondPartyAppRequest();

    /**
     * @brief Interface to get button status
     * @return boolean : Button status.
     */
    boolean getButtonStatus();
}
