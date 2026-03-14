/**
 * @file        IBrowseCategoryView.java
 * @brief       This interface for widget source switching
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets;

/**
 * @brief   This interface is for widget source switching
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowseView}
 */
public interface IWidgetSourceSwitch {

    /**
     * @brief Method to switch source
     * @param sourceType : sourceType
     */
    void onWidgetSourceChange(int sourceType);
}
