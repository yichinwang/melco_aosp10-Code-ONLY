/**
 * @file       ISettingDataSource.java
 * @brief      Interface for ISettingDataSource.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.List;

/**
 * @brief ISettingDataSource.java: Interface for ISettingDataSource.
 */
public interface ISettingDataSource {

    /**
     * @brief Method to get available setting list.
     * @param settingId : int.
     * @return List<SettingsListItem> : List of settings </SettingsListItem>.
     */
    List<SettingsListItem> getAvailableSettings(int settingId);

}
