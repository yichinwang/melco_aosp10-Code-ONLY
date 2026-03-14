/**
 * @file       ISystemSettingsFormatter.java
 * @brief      Interface for ISystemSettingsFormatter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.List;

/**
 * @brief ISystemSettingsFormatter.java: Interface for ISystemSettingsFormatter.
 */
public interface ISystemSettingsFormatter {

    /**
     * @brief Method to get available setting list.
     * @param settingId : int.
     * @return List<SettingsListItem> : List of settings </SettingsListItem>.
     */
    List<SettingsListItem> getAvailableSettings(int settingId);

    /**
     * @brief This method subscribe to the listeners of VehicleCfgManager.
     */
    void subscribeVehicleCfgListener();

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);

}
