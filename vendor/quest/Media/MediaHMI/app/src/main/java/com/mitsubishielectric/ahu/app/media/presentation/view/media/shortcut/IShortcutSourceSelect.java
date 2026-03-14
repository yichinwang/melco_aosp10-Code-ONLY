/**
 * @file       IShortcutSourceSelect.java
 * @brief      This interface for shortcut source selection
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut;


/**
 * @brief   This interface is for shortcut source selection
 *          {@link ShortcutSelectionActionFragment}
 */
public interface IShortcutSourceSelect {

    /**
     * @brief Method to select shortcut source
     * @param sourceType : sourceType
     */
    void onSelectShortcutSource(int sourceType, int projectionType);

    /**
     * @brief Method to indicate already selected source has been selected for the source.
     * @param sourceType : source type.
     */
    void onSelectAlreadyAddedSource(int sourceType);
}
