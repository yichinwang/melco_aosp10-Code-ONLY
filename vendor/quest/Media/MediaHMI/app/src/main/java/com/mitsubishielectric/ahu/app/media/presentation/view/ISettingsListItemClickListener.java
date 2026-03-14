/**
 * @file        ISettingsListItemClickListener.java
 * @brief       Interface class used to communicate Setting list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief This is an interface class used to communicate setting list item clicks to fragment.
 */
public interface ISettingsListItemClickListener {

    /**
     * @brief Method to handle setting list function icon clicks. On clicking the settings item,
     *        it will be informed to the SettingList fragment to update the screen.
     *
     * @param settingListItemName : Name of the setting list item
     */
    void onClickSettingList(int settingListItemName);
}
