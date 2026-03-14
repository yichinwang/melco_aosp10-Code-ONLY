/**
 * @file        RadioSettingsModelImpl.java
 * @brief       This file contains the setting model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IRadioSettingPresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for SettingsModelImpl class.
 */
public class RadioSettingsModelImpl extends MediaBaseModelImpl {

    /**
     * Media HMI trace log tag.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance to store the object of RadioSettingPresenter.
     */
    private IRadioSettingPresenter mSettingPresenter;

    /**
     * @brief SettingsModelImpl constructor
     * @param radioSettingsPresenter : object of ISettingPresenter
     */
    public RadioSettingsModelImpl(IRadioSettingPresenter radioSettingsPresenter) {
        //Initialize media base model class
        mSettingPresenter = radioSettingsPresenter;
        initBaseModel(radioSettingsPresenter);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        registerEvents();
    }

    /**
     * @brief Method to registers required events for HMI on background.
     */
    private void registerEvents() {
        TraceLog.entryLog();
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the service events
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_MODEL_IMP, event);
        TraceLog.log(Log.INFO, TAG, "Radio setting model notifyEvent :" + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED:
                List<AnnouncementSettingInfo> announcementSettingInfoList = (List<AnnouncementSettingInfo>) data;
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_ANNOUNCEMENT_DISABLED"
                        + announcementSettingInfoList);
                mSettingPresenter.setAnnouncementUpdateOnDisable(announcementSettingInfoList);
                break;
            default:
                TraceLog.log(TAG, "notifyEvent default case");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement types.
     */
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getAnnouncementType();
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    public int setAfType(int afStatus) {
        return getRadioHmiServiceInterface().setAfType(afStatus);
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    public int setServiceFollowingType(int serviceFollowingType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().setServiceFollowing(serviceFollowingType);
    }

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    public int getServiceFollowing() {
        return getRadioHmiServiceInterface().getServiceFollowing();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    public int getAfStatus() {
        return getRadioHmiServiceInterface().getAfStatus();
    }

    /**
     * @brief This method is to set TA status
     * @param taStatus : Value representing TA (ON/OFF)
     */
    public void setTaStatus(boolean taStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setTaStatus(taStatus);
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_UPDATE_TA_STATUS, getRadioHmiData().getTaStatus());
        Message msg = getServiceInterfaceManager().getServiceHandler().obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_TA_ICON, getRadioHmiData().getTaStatus());
        getServiceInterfaceManager().getServiceHandler().sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  announcementSettingInfoList  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    public int setAnnouncementType(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        return getRadioHmiServiceInterface().setAnnouncementType(announcementSettingInfoList);
    }
}
