/**
 * @file       VehicleSettingsPropertyPool.java
 * @brief      VehicleSettingsPropertyPool class keep all the vehicle Settings properties and
 *             broadcast the changes to all observer classes
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.JudgmentState;

import java.util.ArrayList;

/**
 * @brief VehicleSettingsPropertyPool class keep all the vehicle Settings properties and
 *        broadcast the changes to all observer classes.
 */
public class VehicleSettingsPropertyPool {

    /**
     * Instance of VehiclePropertyPool Class.
     */
    private static VehicleSettingsPropertyPool sInstance;

    /**
     * Variable to store previous screen id.
     */
    private int mPreviousScreenId;

    /**
     * Instance of SettingsView VehicleProperty.
     */
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of Settings ID VehicleProperty.
     */
    private VehicleSettingsProperty mSettingsId;

    /**
     * Instance of Settings ID AudioSettings.
     */
    private VehicleSettingsProperty mAudioSettings;

    /**
     * Instance of Settings ID VehicleProperty.
     */
    private VehicleSettingsProperty mChangedSettingsId;

    /**
     * Vehicle property denoting Driver Distraction.
     */
    private VehicleSettingsProperty mDriverDistraction;

    /**
     * Vehicle property denoting ExternalInputKey.
     */
    private VehicleSettingsProperty mExternalInputKey;

    /**
     * Vehicle property denoting Setting Screen Display status.
     */
    private VehicleSettingsProperty mSettingScreen;

    /**
     * Vehicle property denoting timeout Setting Screen.
     */
    private VehicleSettingsProperty mTimeoutScreen;

    /**
     * Vehicle property denoting Reset timeout Setting Screen.
     */
    private VehicleSettingsProperty mResetTimeoutScreen;

    /**
     * Instance of SettingsListItem.
     */
    private ArrayList<SettingsListItem> mSettingsListItems;

    /**
     * Instance of AudioSettingValue.
     */
    private int mAudioSettingsValue;

    /**
     * Instance of AudioSettingId.
     */
    private int mAudioSettingsId;

    /**
     * Instance of mudgmentType.
     */
    private int mJudgmentType;

    /**
     * Instance of judgmentState.
     */
    private int mJudgmentState;

    /**
     * Variable denoting Vehicle brand config status.
     */
    private int mBrandConfig = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of viewChangeIdList.
     */
    private ArrayList<Integer> mViewChangeIdList = new ArrayList<>();

    /**
     * @brief Constructor of VehiclePropertyPool.
     */
    private VehicleSettingsPropertyPool() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mSettingsView = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_SETTINGS_VIEW);
        mSettingsId = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_SETTINGS_ID);
        mChangedSettingsId = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_CHANGED_SETTINGS_ID);
        mDriverDistraction = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .DRIVER_DISTRACTION);
        mExternalInputKey = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .EXTERNAL_INPUT_KEY);
        mAudioSettings = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .AUDIO_SETTINGS);
        mSettingScreen = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_SETTING_DISPLAY);
        mTimeoutScreen = new VehicleSettingsProperty(VehicleHmiConstants.PreviousPageId
                .NO_SCREEN_SELECTED);
        mResetTimeoutScreen = new VehicleSettingsProperty(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_RESET_TIMEOUT_SCREEN);

        mSettingsView.setData(VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mSettingsId.setData(VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_ID);
        mChangedSettingsId.setData(VehicleHmiConstants.SettingsPropertyId
                .VEHICLE_CHANGED_SETTINGS_ID);
        mDriverDistraction.setData(JudgmentState.NOT_RESTRICTED);
        mAudioSettings.setData(VehicleHmiConstants.SettingsViewId.EQUALIZER);
        mSettingScreen.setData(VehicleHmiConstants.SettingScreenDisplay.NOT_ACTIVE_SCREEN);
        mTimeoutScreen.setData(VehicleHmiConstants.PreviousPageId.NO_SCREEN_SELECTED);

        mSettingsListItems = new ArrayList<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of VehiclePropertyPool Class.
     * @return VehiclePropertyPool.
     */
    public static VehicleSettingsPropertyPool getInstance() {
        TraceLog.entryLog();
        VehicleSettingsPropertyPool localInstance = sInstance;
        if (localInstance == null) {
            synchronized (VehicleSettingsPropertyPool.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new VehicleSettingsPropertyPool();
                }
            }
        }
        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @brief Method to get the vehicle observable property object.
     * @param propertyType : vehicle property type.
     * @return VehicleProperty object.
     */
    public VehicleSettingsProperty getObservable(int propertyType) {
        return getVehicleProperty(propertyType);
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType : vehicle property type.
     * @return VehicleProperty object.
     */
    private VehicleSettingsProperty getVehicleProperty(int propertyType) {
        TraceLog.entryLog();
        VehicleSettingsProperty property = null;
        switch (propertyType) {
            case VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_VIEW:
                property = mSettingsView;
                break;
            case VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTINGS_ID:
                property = mSettingsId;
                break;
            case VehicleHmiConstants.SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID:
                property = mChangedSettingsId;
                break;
            case VehicleHmiConstants.SettingsPropertyId.DRIVER_DISTRACTION:
                property = mDriverDistraction;
                break;
            case VehicleHmiConstants.SettingsPropertyId.EXTERNAL_INPUT_KEY:
                property = mExternalInputKey;
                break;
            case VehicleHmiConstants.SettingsPropertyId.AUDIO_SETTINGS:
                property = mAudioSettings;
                break;
            case VehicleHmiConstants.SettingsPropertyId.VEHICLE_SETTING_DISPLAY:
                property = mSettingScreen;
                break;
            case VehicleHmiConstants.SettingsPropertyId.VEHICLE_TIMEOUT_SCREEN:
                property = mTimeoutScreen;
                break;
            case  VehicleHmiConstants.SettingsPropertyId.VEHICLE_RESET_TIMEOUT_SCREEN:
                property = mResetTimeoutScreen;
                break;
            default:
                TraceLog.log(Log.WARN, "Test", "Observer Not Supported ."
                        + propertyType);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE, propertyType);

                break;
        }
        TraceLog.exitLog();
        return property;
    }

    /**
     * @brief To set the vehicle settings detail list.
     * @param settingDetailList : Array list of SettingDetailList
     */
    public void setVehicleSettingDetailList(ArrayList<SettingsListItem> settingDetailList) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SET_VEHICLE_SETTINGS_DETAIL_LIST);
        mSettingsListItems = (ArrayList<SettingsListItem>) settingDetailList.clone();
    }

    /**
     * @brief To set the Audio Setting Id and Value.
     * @param property : audio setting id.
     * @param value : audio setting value.
     */
    public void setAudioSettingsValue(int property, int value) {
        mAudioSettingsValue = value;
        mAudioSettingsId = property;
    }

    /**
     * @brief To get the vehicle settings detail list.
     * @return Array list of SettingListItem.
     */
    public ArrayList<SettingsListItem> getVehicleSettingDetailList() {
        ArrayList<SettingsListItem> settingsListItems = mSettingsListItems;
        return settingsListItems;
    }

    /**
     * @brief Method To get the audio setting value.
     * @return int : Audio Setting Value.
     */
    public int getAudioSettings() {
        return  mAudioSettingsValue;
    }

    /**
     * @brief Method To get the audio setting id.
     * @return int : Audio Setting Id.
     */
    public int getAudioSettingsId() {
        return  mAudioSettingsId;
    }

    /**
     * @brief Method To get view change id list.
     * @return arrayList : View change id list.
     */
    public ArrayList<Integer> getViewChangeIdList() {
        TraceLog.entryLog();
        ArrayList<Integer> viewChangeIsList = mViewChangeIdList;
        TraceLog.exitLog();
        return viewChangeIsList;
    }

    /**
     * @brief Method To add setting Id to View Change List.
     * @param settingId : setting id.
     */
    public void addSettingIdToViewChangeList(int settingId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mViewChangeIdList.add(settingId);
    }

    /**
     * @brief Method to set previous screen id.
     * @param mPreviousScreenId : previous screen id.
     */
    public void setmPreviousScreenId(int mPreviousScreenId) {
        this.mPreviousScreenId = mPreviousScreenId;
    }

    /**
     * @brief Method to get previous screen id.
     * @return int : Previous screen id.
     */
    public int getPreviousScreenId() {
        return mPreviousScreenId;
    }


    /**
     * @brief Method to get vehicle brand config.
     * @return int : returns vehicle brand config.
     */
    public int getVehicleBrandConfig() {
        return mBrandConfig;
    }

    /**
     * @brief Method to set the brand config.
     * @param brandConfig : int
     */
    public void setVehicleBrandConfig(int brandConfig) {
        mBrandConfig = brandConfig;
    }

    /**
     * @brief Method to clear the view change id list.
     */
    public void clearViewChangeIdList() {
        TraceLog.entryLog();
        mViewChangeIdList.clear();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set the brand config.
     * @return  int  : return the status of judgement type
     */
    public int getJudgmentType() {
        return mJudgmentType;
    }


    /**
     * @brief Method to set the brand config.
     * @param mJudgmentType : drier distraction judgement type
     */
    public void setJudgmentType(int mJudgmentType) {
        this.mJudgmentType = mJudgmentType;
    }

    /**
     * @brief Method to set the brand config.
     * @return  int : return the status of restriction
     */
    public int getJudgmentState() {
        return mJudgmentState;
    }

    /**
     * @brief Method to set the brand config.
     * @param mJudgmentState : restriction status
     */
    public void setJudgmentState(int mJudgmentState) {
        this.mJudgmentState = mJudgmentState;
    }
}