/**
 * @file       IMeaaThemeManagerService.java
 * @brief      IMeaaThemeManagerService is the interface implementation of MeaaThemeManagerService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     DhanyaT
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import java.util.List;

/**
 * IMeaaThemeManagerService is the interface implementation of MeaaThemeManagerService.
 */
public interface IMeaaThemeManagerService {

    /**
     * @brief Method to enable Theme
     * @param propertyValue  : Property value
     * @param vehicleModelString : Vehicle model config value
     * @param brand : brand config value
     * @param isValid : constant to denote the propertyValue passed is valid or not
     */
    void enableTheme(int propertyValue, String vehicleModelString, int brand, int specialPackage, boolean isValid);

    /**
     * @brief Method to set Theme mode
     * @param propertyValue  : Property value
     */
    void setThemeMode(int propertyValue);

    /**
     * @brief Method to disable Theme
     * @param meaaTheme  : Instance of MeaaTheme
     */
    void disableTheme(MeaaTheme meaaTheme);

    /**
     * @brief Method to get all Themes in the System.
     */
    List<MeaaTheme> getAllThemesInTheSystem();

    /**
     * @brief Method to get all Themes by Brand.
     * @param vehicleModelString : Vehicle line config value
     * @param brand : brand config value
     */
    List<MeaaTheme> getAllThemesForVehicleModel(String vehicleModelString, int brand);

    /**
     *
     * @return Active theme.
     */
    MeaaTheme getActiveTheme();

}
