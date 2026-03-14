/**
 * @file        IRadioSettingsView.java
 * @brief       This file contains the source view methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.RadioSettingsListFragment;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This interface is for {@link RadioSettingsListFragment}
 */
public interface IRadioSettingsView extends IMediaBaseView {

    /**
     * @param settingsListItems : Settings list items
     * @brief Method to switch to previous screen when back button is selected
     * @param type : type of back pressed
     */
    default void onBackButtonSelected(List<SettingsListItem> settingsListItems, boolean type) {
        TraceLog.log("Default method");
    }

    /**
     * @brief Method used to click play sound
     */
    default void onClickDisableItem() {
        TraceLog.log("Default method");
    }

    /**
     * @brief Method used to send response to service
     * @param items  : List item to send
     * @param type   : type of event
     */
    default void sendServiceResponse(List<SettingsListItem> items, boolean type) {
        TraceLog.log("Default method");
    }

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list.
     */
    default void setAnnouncementUpdateOnDisable(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.log("Default method");
    }




}
