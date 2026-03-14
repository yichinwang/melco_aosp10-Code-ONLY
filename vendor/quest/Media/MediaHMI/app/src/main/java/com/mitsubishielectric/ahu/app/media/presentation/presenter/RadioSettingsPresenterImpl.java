/**
 * @file        RadioSettingsPresenterImpl.java
 * @brief       This file contains the radio settings presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.RadioSettingsModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioSettingsView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of RadioSettingsPresenterImpl class.
 */
public class RadioSettingsPresenterImpl extends MediaBasePresenterImpl implements IRadioSettingPresenter {
    RadioSettingsModelImpl mSettingsModel;

    /**
     * Object to store the object of IRadioSettingsView;
     */
    IRadioSettingsView mSettingView;

    /**
     * @brief RadioSettingsPresenterImpl constructor
     * @param settingView : object of ISettingsView
     */
    public RadioSettingsPresenterImpl(IRadioSettingsView settingView) {
        TraceLog.entryLog();
        mSettingsModel = new RadioSettingsModelImpl(this);
        mSettingView = settingView;
        initBasePresenter(settingView, mSettingsModel);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement types.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAnnouncementType();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    @Override
    public int getAfStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getAfStatus();
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAfType(int afStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.setAfType(afStatus);
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    public int setServiceFollowingType(int serviceFollowingType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.setServiceFollowingType(serviceFollowingType);
    }

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    public int getServiceFollowing() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.getServiceFollowing();
    }

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list.
     */
    public void setAnnouncementUpdateOnDisable(List<AnnouncementSettingInfo>
                                                       announcementSettingInfoList) {
        TraceLog.entryLog();
        mSettingView.setAnnouncementUpdateOnDisable(announcementSettingInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to set TA status
     * @param taStatus : Value representing TA (ON/OFF)
     */
    @Override
    public void setTaStatus(boolean taStatus) {
        TraceLog.entryLog();
        mSettingsModel.setTaStatus(taStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  announcementSettingInfoList  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    @Override
    public int setAnnouncementType(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSettingsModel.setAnnouncementType(announcementSettingInfoList);
    }
}
