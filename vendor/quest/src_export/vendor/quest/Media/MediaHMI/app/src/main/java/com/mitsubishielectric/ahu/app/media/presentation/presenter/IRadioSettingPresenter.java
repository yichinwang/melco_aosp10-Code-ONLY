/**
 * @file        IRadioSettingPresenter.java
 * @brief       This file contains the setting presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link IRadioSettingPresenter}
 */
public interface IRadioSettingPresenter extends  IMediaBasePresenter {

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement types.
     */
    List<AnnouncementSettingInfo> getAnnouncementType();

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    int getAfStatus();

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    int setAfType(int afStatus);

    /**
     * @brief  Method used to set announcement type.
     * @param  announcementSettingInfoList  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    int setAnnouncementType(List<AnnouncementSettingInfo> announcementSettingInfoList);

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list to disable on UI.
     */
    void setAnnouncementUpdateOnDisable(List<AnnouncementSettingInfo> announcementSettingInfoList);

    /**
     * @brief This method is to set TA status
     * @param taStatus : Value representing TA (ON/OFF)
     */
    void setTaStatus(boolean taStatus);
}
