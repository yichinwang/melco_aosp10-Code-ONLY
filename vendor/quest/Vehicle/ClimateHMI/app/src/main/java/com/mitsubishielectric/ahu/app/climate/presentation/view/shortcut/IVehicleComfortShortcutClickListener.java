/**
 * @file        IVehicleControlsShortcutView.java
 * @brief       This Class provides Interface details of VehicleControlsShortcutFragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

public interface IVehicleComfortShortcutClickListener {

    /**
     * @brief Method to select shortcut.
     * @param comfortShortcutListItem : Comfort Shortcut item.
     */
    void onSelectShortcutSource(int shortcutId, ComfortShortcutListItem comfortShortcutListItem);

    /**
     * @brief Method to indicate already that shortcut has been already selected.
     * @param shortcutComfortListItem : Comfort Shortcut item.
     */
    void onSelectAlreadyAddedSource(ComfortShortcutListItem shortcutComfortListItem);
}
