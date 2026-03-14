/**
 * @file        IShortcutSelectionModel.java
 * @brief       Interface for Shortcut Model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu j
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;

import java.util.List;

/**
 * @brief this interface is for {@link ShortcutSelectionModelImpl}
 */
public interface IShortcutSelectionModel extends IMediaBaseModel {

    /**
     * @brief Method to add new shortcut to the list.
     * @param shortcutId : unique id of the shortcut.
     * @param serviceType : service type.
     */
    void addShortcut(String shortcutId, @Constants.SourceType int serviceType, String widgetSize);

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : unique shortcut id
     */
    void removeShortcut(String shortcutId);

    /**
     * @brief Method to get the list of shortcuts for media.
     * @return list if added shortcuts.
     */
    @Nullable
    List<ShortcutData> getShortcuts();
}
