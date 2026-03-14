/**
 * @file       IShortcutSelectionPresenter.java
 * @brief      This file contains implementation of IShortcutSelectionPresenter class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;

import java.util.List;

/**
 * @brief The interface for {@link ShortcutSelectionPresenterImpl} class
 */
public interface IShortcutSelectionPresenter extends IMediaBasePresenter {

    /**
     * Method to request source switch
     */
    void switchSource(int sourceType);

    /**
     * @brief Method to request the source order
     */
    int[] getSourceOrder();

    /**
     * @brief Method to add new shortcut to the list.
     * @param shortcutId : unique id of the shortcut.
     * @param serviceType : service type.
     * @param widgetSize : widget size.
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
