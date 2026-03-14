/**
 * @file       ILicenseSettingView.java
 * @brief      Interface details of License Settings.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;


/**
 * @brief ILicenseSettingView.java: Interface details of License Settings.
 */
public interface ILicenseSettingView {

    /**
     * @brief Interface updates the value in view.
     * @param id : Property Id.
     * @param value : updated value.
     */
    void updateSettingView(int id, String value);

}
