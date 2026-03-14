/**
 * @file        IRadioSettingsListItemCheckBoxClickListener.java
 * @brief       Interface class used to communicate Radio setting list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.listener;

/**
 * @brief This is an interface class used to communicate setting list item clicks to fragment.
 */
public interface IRadioSettingsListItemCheckBoxClickListener {

    /**
     * @brief Method to handle radio setting list clicks. On clicking the settings item,
     *        it will be informed to the RadioSettingList fragment to update the screen.
     *
     * @param settingListItemIndex : Index of the setting list item
     * @param state : Checkbox state
     */
    void onClickSettingListItem(int settingListItemIndex, boolean state);
}
