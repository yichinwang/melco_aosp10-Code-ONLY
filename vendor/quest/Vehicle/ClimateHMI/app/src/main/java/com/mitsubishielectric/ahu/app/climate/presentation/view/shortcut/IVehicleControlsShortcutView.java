/**
 * @file        IVehicleControlsShortcutView.java
 * @brief       This Class provides Interface details of VehicleControlsShortcutFragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

import java.util.ArrayList;

public interface IVehicleControlsShortcutView {

    /**
     * @brief Interface to update the Shortcut Controls items.
     *        Interface provided by VehicleShortcutControlsFragment Class to update the Shortcut Controls items.
     * @param shortcutControlItems : List of Control items that need to added in VehicleShortcutControlsFragment
     *                    Fragment.
     */
    void updateControlsList(ArrayList<ComfortShortcutListItem> shortcutControlItems);

}
