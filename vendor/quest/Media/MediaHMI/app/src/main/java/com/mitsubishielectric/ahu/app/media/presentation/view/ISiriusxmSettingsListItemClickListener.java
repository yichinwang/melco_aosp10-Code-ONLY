/**
 * @file        ISiriusxmSettingsListItemClickListener.java
 * @brief       Interface class used to communicate siriusxm settings list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief This is an interface class used to communicate siriusxm settings list item clicks to fragment.
 */
public interface ISiriusxmSettingsListItemClickListener {
    /**
     * @brief Method to handle setting list function icon clicks. On clicking the settings item,
     *        it will be informed to the SettingList fragment to update the screen.
     * @param settingListItemIndex : Index of the siriusxm setting list item.
     */
    void onClickSettingListItem(int settingListItemIndex);

    /**
     * @brief Method to handle the settings list items ON/OFF action.
     * @param settingListItemIndex : Index of the list item.
     * @param isChecked : True if ON or false if OFF.
     */
    void onListItemChecked(int settingListItemIndex, boolean isChecked);

    /**
     * @brief Listener of onTouch.
     * @param highlightPosition : Position of highlighted item.
     */
    void onTouch(int highlightPosition);
}
