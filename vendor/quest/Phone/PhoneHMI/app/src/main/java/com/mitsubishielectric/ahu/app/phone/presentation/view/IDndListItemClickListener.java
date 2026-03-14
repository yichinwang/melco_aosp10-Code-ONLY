/**
 * @file        IDndListItemClickListener.java
 * @brief       Interface class used to communicate DND settings list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;

/**
 * Interface used to communicate DND settings list item clicks to fragment.
 */
public interface IDndListItemClickListener {

    /**
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    void onDndStatusChange(String deviceId, boolean status);

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    void onAutoReplyStatusChange(String deviceId, boolean status);

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    void onAutoReplyOptionChange(String deviceId, int autoReplyOption);

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    void onAutoReplyMsgOptionChange(String deviceId, int autoReplyMsgOption);

    /**
     * @brief This function triggers when custom message item is selected in DND settings
     * @param listData : DND settings list item data.
     */
    void onCustomMsgClick(ListData listData);

    /**
     * @brief This function triggers when AutoReplyText is clicked in DND settings
     */
    void onAutoReplyTextClick();

    /**
     * @brief This function triggers when back button is pressed in DND settings
     */
    void onDndSettingsBackPress();

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);
}
