/**
 * @file        IComfortShortcutView.java
 * @brief       IComfortShortcutView interface reference for the Comfort Shortcut view.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

import java.util.ArrayList;

/**
 * @breif IComfortShortcutView interface class for the view.
 */
public interface IComfortShortcutView {

    /**
     * @brief Interface to update the Comfort Shortcut items.
     *        Interface provided by ComfortShortcutFragment Class to update the back button.
     */
    void onBackButtonPressed();

    /**
     * @brief Interface to update the Comfort Shortcut items.
     *        Interface provided by ComfortShortcutFragment Class to update the Comfort Shortcut items.
     * @param comfortShortcutListItems : List of Comfort items that need to added in ComfortShortcutFragment
     *                    Fragment.
     */
    void updateComfortList(ArrayList<ComfortShortcutListItem> comfortShortcutListItems);

    /**
     * @brief Interface to notify driver distraction.
     */
    void notifyDriverDistraction();

}
