/**
 * @file       IThemeRootUpdater.java
 * @brief This file contains interface for child fragments to register
 *              {@link com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater}
 *             for theme change events.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief This class contains implantation of for IThemeRootUpdater class
 */
public interface IThemeRootUpdater {
    /**
     * @brief Method to register theme change listener programmatically.
     * @param rootUpdater : interface to update theme in implemented child fragment.
     */
    void setRootUpdater(IRootUpdater rootUpdater);

    /**
     * @brief Method to remove theme change listener programmatically.
     * @param rootUpdater : interface to update theme in implemented child fragment.
     */
    void removeRootUpdater(IRootUpdater rootUpdater);
}
