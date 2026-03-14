/**
 * @file        IRadioBrowseLastMode.java
 * @brief       This file contains the interface methods to keep last browse mode.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief Interface for saving last radio browse fragment in BrowseFragment.
 */
public interface IRadioBrowseLastMode {
    /**
     * @brief Method to set Radio browse last fragment.
     * @param lastFragment : Last fragment.
     */
    void setRadioBrowseLastMode(int lastFragment);

    /**
     * @brief  Method to get Radio browse last fragment.
     * @return int : Last fragment.
     */
    int getRadioBrowseLastMode();
}
