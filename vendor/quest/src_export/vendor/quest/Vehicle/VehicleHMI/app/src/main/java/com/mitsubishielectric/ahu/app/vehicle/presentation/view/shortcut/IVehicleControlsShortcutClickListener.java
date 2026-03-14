/**
 * @file        IVehicleControlsShortcutView.java
 * @brief       This Class provides Interface details of VehicleControlsShortcutFragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

public interface IVehicleControlsShortcutClickListener {

    /**
     * @brief Method to select shortcut.
     * @param shortcutControlListItem : Control item.
     */
    void onSelectShortcutSource(int shortCutId, ShortcutControlListItem shortcutControlListItem);

    /**
     * @brief Method to indicate already that shortcut has been already selected.
     * @param shortcutControlListItem : Control item.
     */
    void onSelectAlreadyAddedSource(ShortcutControlListItem shortcutControlListItem);

    /**
     * @brief Method to play confirmation/rejection tone
     */
    void playRejectionTone();
}
