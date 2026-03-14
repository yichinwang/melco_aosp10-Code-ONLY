/**
 * @file        IVehicleControlsShortcutView.java
 * @brief       This Class provides Interface details of VehicleControlsShortcutFragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

import java.util.ArrayList;

public interface IVehicleControlsShortcutView {

    /**
     * @brief Interface to update the Shortcut Controls items.
     *        Interface provided by VehicleShortcutControlsFragment Class to update the Shortcut Controls items.
     * @param shortcutControlItems : List of Control items that need to added in VehicleShortcutControlsFragment
     *                    Fragment.
     */
    void updateControlsList(ArrayList<ShortcutControlListItem> shortcutControlItems);

    /**
     * @brief Interface to update the Shortcut Controls items.
     *      *        Interface provided by VehicleShortcutControlsFragment Class to update hard key press
     */
    void onBackButtonPressed();

    /**
     * @brief : This method is used to update.
     */
    void updateDdChangeInShortcut();

    /**
     * @brief : This method for popup close actions.
     */
    void actionOnDdPopupclose();

    /**
     * @brief Method to handle tune knob enter pressed.
     */
    void onTuneKnobEnterPressed();

    /**
     * @brief Method to handle tune knob right scroll.
     */
    void onTuneKnobRightScroll();

    /**
     * @brief Method to handle tune knob left scroll.
     */
    void onTuneKnobLeftScroll();

}
