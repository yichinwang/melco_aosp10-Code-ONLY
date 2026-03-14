/**
 * @file VehicleSettingsDetailModel.java
 * @brief VehicleSettingsDetailModel This class provides data to VehicleSettingsDetailFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleSettingsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.SystemPropertyKindType;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.IVehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * @brief VehicleSettingsDetailModel class provides data to VehicleSettingsDetailFragment.
 */
public class VehicleSettingsDetailModel implements IVehicleSettingsPropertyObserver,
        IVehicleSettingsDetailModel {

    /**
     * Instance of Audio Settings.
     */
    private static int sAudioSettings;

    /**
     * Instance of Audio Settings Id.
     */
    private static int sAudioSettingsId;

    /**
     * Instance of Currently active Settings List Items.
     */
    private static ArrayList<SettingsListItem> sActiveSettingsList = new ArrayList<>();
    /**
     * Constant which stores the number of steps required for enable developer option.
     */
    private final int mCounterEnd = 7;
    /**
     * Constant which stores the value, From which point the steps left to enabled dev option shown.
     */
    private final int mMessagePoint = 4;
    /**
     * Constant which stores the tick interval of timer
     */
    private final int mTickInterval = 2000;
    /**
     * Constant which stores the reset interval
     */
    private final int mResetInterval = 4000;

    /**
     * Variable to stores counter value on each click.
     */
    private int mCounter = 0;

    /**
     * boolean value to check whether option already enabled or not.
     */
    private boolean mIsEnabled = false;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of SystemSettingsInterfaceManager.
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager
            .getInstance();

    /**
     * Instance of SystemPropertyKindType.
     */
    private SystemPropertyKindType mSystemPropertyKindType = new SystemPropertyKindType();

    /**
     * Instance of VsmServiceInterfaceManager.
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager = VsmServiceInterfaceManager
        .getInstance();
    /**
     * Member variable to hold the instance of SystemSettingManager.
     */
    private SystemSettingsInterfaceManager mSystemSettingInterfaceManager
        = SystemSettingsInterfaceManager.getInstance();

    /**
     * Instance of Vehicle Settings property pool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mKeySenseSettings;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    private VehicleSettingsProperty mSettingsId;

    /**
     * Instance of VehicleSettingsProperty denoting Changed Settings ID.
     */
    private VehicleSettingsProperty mChangedSettingsId;

    /**
     * Vehicle property denoting Driver Distraction.
     */
    private VehicleSettingsProperty mDriverDistraction;

    /**
     * Instance of VehicleSettingsProperty denoting ExternalInputKey.
     */
    private VehicleSettingsProperty mExternalInputKey;

    /**
     * Instance of VehicleSettingsProperty denoting AudioSettings.
     */
    private VehicleSettingsProperty mAudioSettings;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mTimeoutScreen;

    /**
     * Instance of VehicleSettingsProperty Reset timeout Value.
     */
    private VehicleSettingsProperty mResetTimeoutScreen;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Method for Countdown Timer
     */
    private CountDownTimer mCountDownTimer = new CountDownTimer(mTickInterval, mResetInterval) {
        public void onTick(long l) {
            TraceLog.log(Log.INFO, "AOSP",
                    "onTick() called with: l = [" + l + "] counter = [ " + mCounter + " ]");
        }

        public void onFinish() {
            TraceLog.log(Log.INFO, "AOSP", "onFinish() called");
            mCounter = 0;
        }
    };

    /**
     * Handler instance for climate front model
     */
    private VehicleSettingsDetailsModelHandler mHandler;

    /**
     * Instance of vehicleSettingsDetailPresenter
     */
    private IVehicleSettingsDetailPresenter mVehicleSettingsPresenter = null;

    /**
     * @brief Constructor of VehicleSettingsDetailModel class.
     */
    public VehicleSettingsDetailModel() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

        //Get all observable properties for Vehicle front
        if (mVehicleSettingsPropertyPool != null) {
            mSettingsView = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID);
            mChangedSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID);
            mDriverDistraction = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.DRIVER_DISTRACTION);
            mExternalInputKey = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.EXTERNAL_INPUT_KEY);
            mAudioSettings = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.AUDIO_SETTINGS);
            mTimeoutScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_TIMEOUT_SCREEN);
            mResetTimeoutScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_RESET_TIMEOUT_SCREEN);
            mKeySenseSettings = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);

        }
        getDevOptionStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mChangedSettingsId.registerObserver(this);
        mDriverDistraction.registerObserver(this);
        mExternalInputKey.registerObserver(this);
        mAudioSettings.registerObserver(this);
        mKeySenseSettings.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mChangedSettingsId.unRegisterObserver(this);
        mDriverDistraction.unRegisterObserver(this);
        mExternalInputKey.unRegisterObserver(this);
        mAudioSettings.unRegisterObserver(this);
        mKeySenseSettings.unRegisterObserver(this);
    }

    /**
     * @param presenterListener : object of IVehicleSettingsContainerModelNotify.
     * @brief Method for adding Presenter Listener.
     */
    public void addPresenterListener(IVehicleSettingsDetailModelNotify presenterListener,
                                     IVehicleSettingsDetailPresenter vehicleSettingsDetailPresenter) {
        mHandler = new VehicleSettingsDetailsModelHandler(presenterListener);
        mVehicleSettingsPresenter = vehicleSettingsDetailPresenter;
    }

    /**
     * @brief Method used to get Dev Option status.
     * */
    private void getDevOptionStatus() {
        if (mSystemSettingsInterfaceManager != null) {
            int status = mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GET_DEV_OPTION_STATUS, status);
            if (status == VsmServiceInterfaceConstants.SamStatus.ABSENT) {
                mIsEnabled = false;
            } else {
                mIsEnabled = true;
            }
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DEV_OPTION_STATUS, "DEV Options Status " + status);
        }
    }

    /**
     * @param propertyType : property id.
     * @return SettingsDetailListItem : ArrayList.
     * @brief Method to get Settings detail list.
     */
    @Override
    public ArrayList<SettingsListItem> getSettingsDetailList(int propertyType) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "get SettingsDetailList " + propertyType);
        if (mSystemPropertyKindType.isSystemMainSettingKind(propertyType)) {
            sActiveSettingsList = SystemSettingsInterfaceManager.getInstance().getSettingList(propertyType);
        } else if (propertyType == VsmServiceInterfaceConstants.Kind.MY_PROFILE
                || propertyType == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                || propertyType == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                || propertyType == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS
                || propertyType == VsmServiceInterfaceConstants.Kind.DISPLAY
                || propertyType == VsmServiceInterfaceConstants.Kind.LIGHTS) {
            sActiveSettingsList = getSortedSettingsDetailList(propertyType);
        } else {
            sActiveSettingsList = mVsmServiceInterfaceManager.getSettingList(propertyType);
        }
        if (propertyType == SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES
                || propertyType == VsmServiceInterfaceConstants.Kind.CAMERA) {
            Util.sortSettingListItem(sActiveSettingsList);
        }
        if (propertyType != VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
            mVehicleSettingsPropertyPool.setVehicleSettingDetailList(sActiveSettingsList);
        }
        if (!mVehicleSettingsPropertyPool.getViewChangeIdList().contains(propertyType)) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_IS_OPEN_FROM_DELETE_TIRE_SETTING,
                    mVehicleSettingsPresenter.isOpenFromDeleteTireSettings());
            TraceLog.log(Log.INFO, "TPMS", "isOpenFromDeleteTireSettings "
                    + mVehicleSettingsPresenter.isOpenFromDeleteTireSettings());
            if (propertyType == VsmServiceInterfaceConstants.Kind.MY_PROFILE
                    && mVehicleSettingsPresenter.isOpenFromUserProfile()) {
                ArrayList<Integer> viewChangeIdList = getViewChangeList();
                if (!viewChangeIdList.isEmpty()) {
                    viewChangeIdList.set(VehicleHmiConstants.ZERO_INDEX,
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE);
                } else {

                    mVehicleSettingsPropertyPool.addSettingIdToViewChangeList(propertyType);
                }
            } else if (propertyType != VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES
                    && propertyType != VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                    && propertyType != VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE
                    && !mVehicleSettingsPresenter.isOpenFromDeleteTireSettings()) {
                mVehicleSettingsPropertyPool.addSettingIdToViewChangeList(propertyType);
            } else {
                TraceLog.log(Log.INFO, "getSettingsDetailList",
                        "invalid property type");
            }
        }
        ArrayList<SettingsListItem> activeSettingList = sActiveSettingsList;
        return activeSettingList;
    }

    /**
     * @param propertyType : property id.
     * @return SettingsDetailListItem : ArrayList.
     * @brief Method to get Settings detail list.
     */
    @Override
    public ArrayList<SettingsListItem> getSettingsInfoDetailList(int propertyType) {
        ArrayList<SettingsListItem> activeSettingList;
        if (mSystemPropertyKindType.isSystemMainSettingKind(propertyType)) {
            activeSettingList = SystemSettingsInterfaceManager.getInstance().getSettingList(propertyType);
        } else if (propertyType == VsmServiceInterfaceConstants.Kind.MY_PROFILE
                || propertyType == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                || propertyType == VsmServiceInterfaceConstants.Kind.KEY_SENSE
                || propertyType == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS
                || propertyType == VsmServiceInterfaceConstants.Kind.DISPLAY
                || propertyType == VsmServiceInterfaceConstants.Kind.LIGHTS) {
            activeSettingList = getSortedSettingsDetailList(propertyType);
        } else {
            activeSettingList = mVsmServiceInterfaceManager.getSettingList(propertyType);
        }
        if (propertyType == SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES
                || propertyType == VsmServiceInterfaceConstants.Kind.CAMERA) {
            Util.sortSettingListItem(activeSettingList);
        }

        return activeSettingList;
    }

    /**
     * @param propertyType : property id.
     * @brief Method to get Settings detail list.
     */
    @Override
    public void addSettingIdToViewChangeList(int propertyType) {
        if (!mVehicleSettingsPropertyPool.getViewChangeIdList().contains(propertyType)) {
            mVehicleSettingsPropertyPool.addSettingIdToViewChangeList(propertyType);
        }
    }

    /**
     * @brief Method to get Fade Status Value.
     */
    @Override
    public int getFadeStatusValue() {
        return mSystemSettingsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.FADE);
    }

    @Override
    public void showInfoPopup(int settingId, int settingValue) {
        TraceLog.entryLog();
        TraceLog.log(VehicleHmiConstants.TAG, "setSettingsListItem  settingId: " + settingId);
        TraceLog.log(VehicleHmiConstants.TAG, "setSettingsListItem  settingValue: "
                + settingValue);

        setStatus(settingId, settingValue);
        TraceLog.exitLog();

    }

    @Override
    public int getVehicleModel() {
        int vehicleModel = mSystemSettingsInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        return vehicleModel;
    }

    /**
     * @brief This check SystemSettingServiceInterface Availability.
     */
    @Override
    public boolean isSystemSettingServiceInterfaceAvailable() {
        return mSystemSettingsInterfaceManager.isSystemSettingServiceInterfaceAvailable();
    }

    /**
     * @brief This method is to get the trailer length value.
     */
    @Override
    public int getTrailerLengthValue() {
        return mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant
                .Kind.TRAILER_LENGTH);
    }

    /**
     * @brief This method is to get the trailer width value.
     */
    @Override
    public int getTrailerWidthValue() {
        return mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant
                .Kind.TRAILER_WIDTH);
    }

    /**
     * @brief This method is to get camera height value.
     */
    @Override
    public int getTrailerCameraHeightValue() {
        return mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant
                .Kind.TRAILER_CAMERA_HEIGHT);
    }

    /**
     * @return integer value.
     * @brief This method is used to get trailer type value.
     */
    @Override
    public int getTrailerTypeValue() {
        return mSystemSettingsInterfaceManager.getStatus(SysInterfaceConstant
                .Kind.TRAILER_TYPE);
    }


    /**
     * @brief Method to get status of auto on driver status.
     */
    @Override
    public int getAutoOnDriverComfort() {
        int comfortStatus = mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT_FEATURE);
        return comfortStatus;
    }

    /**
     * @param propertyType : proper id to fetch setting list.
     * @return ArrayList : settings list.
     * @brief Method to get setting list from vsm and system setting service.
     */
    public ArrayList<SettingsListItem> getSortedSettingsDetailList(int propertyType) {
        ArrayList<SettingsListItem> settingsList = mVsmServiceInterfaceManager.getSettingList(propertyType);
        ArrayList<SettingsListItem> systemSettingsList = SystemSettingsInterfaceManager
                .getInstance().getSettingList(propertyType);
        return Util.mergeSettingListItem(settingsList, systemSettingsList);
    }


    /**
     * @return ArrayList : viewChangeIdList.
     * @brief Method to get ViewChangeIdList via PropertyPool.
     */
    public ArrayList<Integer> getViewChangeList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mVehicleSettingsPropertyPool.getViewChangeIdList();
    }

    /**
     * @param settingsDetailView : View ID.
     * @brief Method to change Settings view.
     */
    @Override
    public void updateSettingsView(int settingsDetailView) {
        TraceLog.entryLog();
        if (settingsDetailView >= 0) {
            mSettingsView.setData(settingsDetailView);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_VALUE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to change Settings view.
     */
    public void updateSettingsDetialViewId() {
        TraceLog.entryLog();
        mSettingsView.setPropertyData(VehicleHmiConstants.SettingsViewId
                .VEHICLE_DETAIL_LIST_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset Settings view and Id.
     */
    public void resetSettingsView() {
        TraceLog.entryLog();
        mSettingsView.setPropertyData(VehicleHmiConstants.SettingsViewId
                .VEHICLE_SETTINGS_LIST_VIEW);
        mSettingsId.setPropertyData(VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change Settings view.
     */
    public void updateSettingsDetialSettingId(int settingId) {
        TraceLog.entryLog();
        mSettingsId.setPropertyData(settingId);
        TraceLog.exitLog();
    }

    /**
     * @param settingsDetailView : View ID.
     * @brief Method to change Settings view.
     */
    public void handelTimeoutScreen(int settingsDetailView) {
        TraceLog.entryLog();
        int previousScreenId = VehicleSettingsPropertyPool.getInstance().getPreviousScreenId();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSDM handelTimeoutScreen 1 "
                + "- previousScreenId  settingId: " + previousScreenId);
        if ((!mVehicleSettingsPropertyPool.getViewChangeIdList().contains(VsmServiceInterfaceConstants
                .Kind.CLOCK_AND_DATE)) || (!mVehicleSettingsPropertyPool.getViewChangeIdList()
                .contains(VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS))) {
            mVehicleSettingsPropertyPool.addSettingIdToViewChangeList(VsmServiceInterfaceConstants
                    .Kind.CLOCK_AND_DATE);
        }
        mVehicleSettingsPropertyPool.getViewChangeIdList().removeAll(Arrays.asList(VsmServiceInterfaceConstants
                .Kind.SET_DATE));
        Data.getInstance().setmVehicleSettingDetailsBackPressed(true);
        mVehicleSettingsPresenter.loadSettingsListViewOnTimeout();
        if (previousScreenId == VehicleHmiConstants.PreviousPageId.TRIP_MAIN_LIST
                || previousScreenId == VehicleHmiConstants.PreviousPageId.CONTROL_MAIN_LIST) {
            mTimeoutScreen.setData(previousScreenId);
        }
        TraceLog.exitLog();
    }

    /**
     * @param settingsDetailView : View ID.
     * @brief Method to change Settings view.
     */
    public void handelResetTimeoutScreen(int settingsDetailView) {
        TraceLog.entryLog();
        int previousScreenId = VehicleSettingsPropertyPool.getInstance().getPreviousScreenId();
        mResetTimeoutScreen.setData(previousScreenId);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VSDM handelResetTimeoutScreen 3 "
                + "- previous screen set " + previousScreenId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle radio dab categories exit.
     */
    public void handleRadioCategoriesBack() {
        TraceLog.entryLog();
        SystemSettingsInterfaceManager.getInstance().setStatus(SysInterfaceConstant.Kind
                .RADIO_DAB_ANNOUNCEMENT_CATEGORIES, VehicleHmiConstants.Operation.EXIT);
        TraceLog.log(Log.INFO, "DAB_RADIO", "handleRadioCategoriesBack : 0");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle radio setup exit.
     */
    public void handleRadioSetupBack() {
        TraceLog.entryLog();
        SystemSettingsInterfaceManager.getInstance().setStatus(SysInterfaceConstant.Kind
                .RADIO_SET_UP, VehicleHmiConstants.Operation.EXIT);
        TraceLog.log(Log.INFO, "DAB_RADIO", "handleRadioSetupBack : 0");
        TraceLog.exitLog();
    }

    /**
     * Method to set Trailer Not Connected Popup
     *
     * @param settingId    setting option Id
     * @param settingValue setting option status
     */
    public void setTrailerNotConnectedPopup(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(VehicleHmiConstants.TAG, "settingId: " + settingId + " settingValue "
                + settingValue);
        showTrailerNotConnectedPopup(settingId, settingValue);
        TraceLog.exitLog();
    }

    /**
     * @param kind  : Kind constant type.
     * @param value : Kind value
     * @brief Method to set status of kind
     */
    private int showTrailerNotConnectedPopup(int kind, int value) {
        entryLog();
        mSystemSettingInterfaceManager.setStatus(kind, value);
        TraceLog.log(VehicleHmiConstants.TAG, "Kind: " + kind + "Value: " + value);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @return int : settings id.
     * @brief Method to get active Settings id.
     */
    @Override
    public int getActiveSettingsDetailId() {
        return mSettingsId.getData();
    }

    /**
     * @param settingId    int : settings id.
     * @param settingValue int : settings Value.
     * @brief Method to set setting list item.
     */
    @Override
    public void setSettingsListItem(int settingId, int settingValue) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "list item settingId  : "
                + settingId + "settingValue : " + settingValue);
        TraceLog.log(VehicleHmiConstants.TAG, "setSettingsListItem  settingId: " + settingId);
        TraceLog.log(VehicleHmiConstants.TAG, "setSettingsListItem  settingValue: "
                + settingValue);

        if (settingId >= 0) {
            if (settingValue >= 0) {
                setStatus(settingId, settingValue);

            } else {

                if (settingId == VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS
                        || settingId == VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE
                        || settingId == VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE
                        || settingId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE
                        || settingId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE
                        || settingId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT
                        || settingId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT
                        || settingId == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                        || settingId == VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT
                        || settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS
                        || settingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                    setStatus(settingId, settingValue);

                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DETAIL);
                }
            }

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID);
        }
        TraceLog.exitLog();

    }

    /**
     * @param settingId int : settings id.
     * @return int : current value.
     * @brief Method to get setting value.
     */
    @Override
    public int getSettingValue(int settingId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getStatus(settingId);
    }

    /**
     * @brief Method to request volume level.
     */
    public void getAllVolumeLevel() {
        TraceLog.entryLog();
        mSystemSettingsInterfaceManager.getAllVolumeLevel();
        TraceLog.exitLog();
    }

    /**
     * @param propertyType : Vehicle Settings property type.
     * @param data         : Vehicle Settings property value.
     * @brief Method to notify Settings property change.
     */
    @Override
    public void notifySettingsPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        sActiveSettingsList = mVehicleSettingsPropertyPool
                .getVehicleSettingDetailList();
        sAudioSettings = mVehicleSettingsPropertyPool.getAudioSettings();
        sAudioSettingsId = mVehicleSettingsPropertyPool.getAudioSettingsId();
        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", propertyType);
        bundle.putInt("NotifyValue", data);
        bundle.putInt("ChangedSettingsID", mChangedSettingsId.getPropertyType());
        bundle.putInt("driverDistractionValue", mDriverDistraction.getPropertyType());
        bundle.putInt("externalInputKeyValue", mExternalInputKey.getPropertyType());
        bundle.putInt("audioSettingsValue", mAudioSettings.getPropertyType());
        bundle.putInt("audioSettingsId", mAudioSettings.getData());
        bundle.putInt("currentViewId", getActiveSettingsDetailId());
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "key--" + mExternalInputKey.getPropertyType()
            + " propertyType--" + propertyType + " data--" + data);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @param settingId : setting Id
     * @brief Method to set the settingId observer
     */
    public void setSettingData(int settingId) {
        if (settingId > 0) {
            mSettingsId.setData(settingId);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_DATA);
        }
    }

    /**
     * @return int : setting view
     * @brief Method to get the data for setting view
     */
    public int getActiveViewId() {
        return mSettingsView.getData();
    }

    /**
     * @param kind : Kind value.
     * @brief Method to get status of kind
     */
    public int getStatus(int kind) {
        TraceLog.entryLog();
        int value;
        if (mSystemPropertyKindType.isSystemSettingKind(kind)) {
            value = mSystemSettingsInterfaceManager.getStatus(kind);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGS_DETAIL_MODEL_SETTING_ID, value);

        } else {
            value = mVsmServiceInterfaceManager.getStatus(kind);
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @param kind  : Kind constant type.
     * @param value : Kind value
     * @brief Method to set status of kind
     */
    private int setStatus(int kind, int value) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "list item settingId  : "
                + kind + "settingValue : " + value);

        if (mSystemPropertyKindType.isSystemSettingKind(kind)) {
            if (kind == VsmServiceInterfaceConstants.Kind.THEME_MODE) {
                int prevValue = mSystemSettingsInterfaceManager.getStatus(kind);
                mSystemSettingsInterfaceManager.setStatus(SysInterfaceConstant.Kind.LAST_THEME_MODE_VALUE,
                        prevValue);
            }
            mSystemSettingsInterfaceManager.setStatus(kind, value);
            TraceLog.log(Log.INFO, "VehicleSettingsDetailModel:", "SystemKind, SettingsValue=" + value);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETSTATUS_SETTINGID_AND_SETTINGVALUE,
                    new Integer[]{kind, value});

        } else {
            mVsmServiceInterfaceManager.setStatus(kind, value);
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to update driver distraction status
     */
    public void updateDriverDistractionStatus() {
        if (mVsmServiceInterfaceManager != null) {
            mData.setmDriverDistractionStatus(getStatus(VsmServiceInterfaceConstants
                    .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
        }
    }

    /**
     * @brief Method to get license data.
     */
    public void loadLicenseData(Context context) {
        LicenseHtmlLoader loader = new LicenseHtmlLoader(context, this);
        loader.execute();
    }

    /**
     * @brief Method to show license data.
     */
    public void loadLicenseResult(String result) {
        if (result != null) {
            mVehicleSettingsPresenter.updateSettingView(VsmServiceInterfaceConstants.Kind
                    .LICENSE_INFO_THIRD_PARTY_LICENSES, result);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_OSS_LICENSES_RESULT_NULL);
        }
    }

    /**
     * Method to enable Dev Option Settings
     */
    public void enableDevSettings() {
        TraceLog.log(Log.INFO, "AOSP", "enableDevSettings counter " + mCounter);
        getDevOptionStatus();
        if (!mIsEnabled) {
            mCountDownTimer.cancel();
            mCountDownTimer.start();
            if (mCounter < mCounterEnd) {
                mCounter++;
                if (mCounter >= mMessagePoint) {
                    int count = (mCounterEnd - mCounter) + 1;
                    TraceLog.log(Log.WARN, "AOSP", "mCounter" + mCounter + "count " + count);
                    mVehicleSettingsPresenter.onDeveloperOptionTap(count);
                    if (mCounter == 7) {
                        int samValue = mSystemSettingsInterfaceManager
                                .getStatus(VsmServiceInterfaceConstants.Kind.SAM_STATUS);
                        TraceLog.log(Log.INFO, "AOSP", "SAM_STATUS Value:" + samValue);
                        if (samValue == VsmServiceInterfaceConstants.SamStatus.ABSENT) {
                            mCounter = 0;
                            mVehicleSettingsPresenter.onSamDisabled();
                        } else {
                            mVehicleSettingsPresenter.onDeveloperOptionEnabled();
                            mSystemSettingsInterfaceManager.setStatus(SysInterfaceConstant.Kind
                                    .DEV_OPTION_AVAILABILITY, VsmServiceInterfaceConstants.SamStatus.PRESENT);
                        }
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SAM_STATUS, "SAM Value " + samValue);
                    }
                }
            } else {
                mVehicleSettingsPresenter.onDeveloperOptionEnabled();
                mCountDownTimer.cancel();
            }
        } else {
            mVehicleSettingsPresenter.onDeveloperOptionAlreadyEnabled();
        }
    }

    /**
     * @brief Method to get working conditions
     */
    public int getWorkingConditionsfromService() {
        return mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind
                .WORKING_CONDITION);
    }

    /**
     * @brief Method to show driver distraction popup
     */
    @Override
    public void showDriverDistractionPopup() {
        setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
    }

    /**
     * @brief Method to get keysense status
     */
    @Override
    public int getKeySenseStatus() {
        return mVsmServiceInterfaceManager.getmKeySenseStatus();
    }

    /**
     * @brief Method to get keysense status
     */
    @Override
    public int getKeySenseTimerStatus() {
        return mVsmServiceInterfaceManager.getKeySenseTimerRemaining();
    }

    /**
     * @brief Method to show popup related to Keysense pin setup popup
     */
    @Override
    public void showKeysensePinSetUpPopup(int kind, int value) {
        TraceLog.entryLog();

        mVsmServiceInterfaceManager.setStatus(kind, value);
        TraceLog.exitLog();
    }

    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    @Override
    public void startTimer() {
        mVsmServiceInterfaceManager.startKeysenseTimer();
    }

    /**
     * @return int : return the status of restriction
     * @brief Method to set the brand config.
     */
    @Override
    public int getJudgmentState() {
        return mVsmServiceInterfaceManager.getJudgmentState();
    }

    /**
     * @return int  : return the status of judgement type
     * @brief Method to set the brand config.
     */
    @Override
    public int getJudgmentType() {
        return mVsmServiceInterfaceManager.getJudgmentType();
    }

    /**
     * @param kind  : kind
     * @param value : value
     * @brief Interface to update show the popoup related to DDC
     */
    @Override
    public void showDdcPopup(int kind, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM, mData.getDriverDistraction());
        if (getStatus(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3)
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED
            || getJudgmentState()
                == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            mSystemSettingsInterfaceManager.setStatus(kind, value);
        }
        mVsmServiceInterfaceManager.setStatus(kind, value);
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleSettingsDetailsModelHandler class.
     */
    private static class VehicleSettingsDetailsModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleSettingsDetailModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleSettingsDetailModelNotify interface
         * @brief Parameterized constructor for VehicleSettingsDetailsModelHandler.
         */
        public VehicleSettingsDetailsModelHandler(IVehicleSettingsDetailModelNotify presenter) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            final int propertyType = bundle.getInt("NotifyPropertyType");
            final int driverDistractionValue = bundle.getInt("driverDistractionValue");
            final int changedSettingsId = bundle.getInt("ChangedSettingsID");
            final int externalInputKeyId = bundle.getInt("externalInputKeyValue");
            final int audioSettingId = bundle.getInt("audioSettingsId");
            final int audioSettingType = bundle.getInt("audioSettingsValue");
            final int notifyValue = bundle.getInt("NotifyValue");
            final int currentViewId = bundle.getInt("currentViewId ");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSDM_HANDLE_MESSAGE,
                    "VSDM handleMessage propertyType : " + propertyType
                            + " driverDistractionValue : " + driverDistractionValue
                            + "changedSettingsId : " + changedSettingsId
                            + " externalInputKeyId :  " + externalInputKeyId
                            + " audioSettingId : " + audioSettingId
                            + " notifyValue : " + notifyValue
                            + " currentViewId : " + currentViewId
                            + " audioSettingType : " + audioSettingType);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PROPERTYTYPE, propertyType);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIOSETTINGID, audioSettingId);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CURRENTVIEWID, currentViewId);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGSID, sAudioSettingsId);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SAUDIOSETTINGS, sAudioSettings);
            IVehicleSettingsDetailModelNotify presenterInstance = mPresenterInstance.get();
            int value = VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                .Kind.VEHICLE_INFO_SPEED_VSO);
            if (presenterInstance != null) {
                if (notifyValue == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE
                        || notifyValue == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE
                        || notifyValue == VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM
                        || notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES
                        || notifyValue == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES
                        || notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO
                        || notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED) {
                    if (notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES
                            || notifyValue == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES
                            || notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO) {
                        presenterInstance.notifyDeleteTirePressure(notifyValue, propertyType);
                    } else if (notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED) {
                        TraceLog.log(Log.INFO, "VehicleSettingsDetailModel:", "Trailer Tyre pressure not configured");
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_TYRE_PRESSURE_NOT_CONFIGURED,
                                "Trailer Tyre pressure not configured");
                        presenterInstance.notifyDeleteTyrePressureConfiguration(notifyValue, propertyType);
                    } else {
                        presenterInstance.notifyTirePressurePairingUpdate(notifyValue, propertyType);
                    }
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE) {
                    TraceLog.log(Log.INFO, "VehicleSettingsDetailModel:", "Power mode changed");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_POWER_MODE_CHANGE,
                            "Power mode changed");
                    presenterInstance.notifyPowerModeChangeInTrailer(notifyValue, propertyType);

                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.IGN_UPDATE
                        || notifyValue == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
                    presenterInstance.updateSettingsList();
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                    // To do
                    TraceLog.log(Log.INFO, "VehicleSettingsDetailModel:",
                            "Trailer name notified");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SETTING_TRAILER_NAME,
                            "Trailer name notified");
                    presenterInstance.updateTitle();
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES) {
                    presenterInstance.showPinSetUpKeyPad(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES);
                } else if (notifyValue == VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_DELETE_TIRE_POPUP) {
                    TraceLog.log(Log.INFO, "VehicleSettingsDetailModel:", "Delete Tyre Pressure Driver Distarction");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SETTING_DELETE_TIRE_POPUP,
                            "Delete Tyre Pressure Driver Distarction");
                    presenterInstance.notifyDeleteTirePressure(notifyValue, propertyType);
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_TYPE) {
                    TraceLog.log(Log.WARN, "trailer type:", "conventional or gooseneck "
                            + notifyValue + "ty:" + propertyType);
                    presenterInstance.notifyTrailerType(notifyValue, propertyType);
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS
                        || notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                    presenterInstance.startKeysenseSettingsList(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                            0);
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD
                        || notifyValue == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                        || notifyValue == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) {
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "key--detaill" + notifyValue);
                    presenterInstance.closeKeypad();
                    presenterInstance.onDistractionStatusChanged();
                } else {
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSDM_HANDLE_MESSAGE_ELSE,
                            "propertyType: " + propertyType + "audioSettingType: " + audioSettingType);
                    if (propertyType == driverDistractionValue) {
                        presenterInstance.onDistractionStatusChanged();
                    } else if (propertyType == externalInputKeyId) {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                            "key--back propertyType == externalInputKeyId " + externalInputKeyId);
                        presenterInstance.onExternalInputKeyObserved(notifyValue);
                    } else if (propertyType == audioSettingType) {
                        if (notifyValue == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY
                                || notifyValue == VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY) {
                            presenterInstance.notifyAudioSettingsListUpdate(notifyValue);
                        } else {
                            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSDM_HANDLE_MESSAGE_AUDIOSETTING,
                                    "audioSettingId: " + sAudioSettingsId + "audioSettings: " + sAudioSettings);
                            presenterInstance.notifyAudioSettingsUpdate(sAudioSettingsId, sAudioSettings);
                        }
                    } else if (propertyType == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES) {
                        presenterInstance.showPinSetUpKeyPad(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES);
                    } else if (externalInputKeyId == VehicleHmiConstants.BACK_KEY_PRESS) {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "key--back" + externalInputKeyId);
                        //presenterInstance.onExternalInputKeyObserved(externalInputKeyId);
                    } else if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO
                            || propertyType == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION) {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Speed notification" + propertyType);
                        presenterInstance.onSettingsPropertyChanged(VehicleSettingsPropertyPool
                                 .getInstance().getVehicleSettingDetailList(), propertyType, notifyValue);
                    } else if (notifyValue != VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE
                             && notifyValue != VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE
                             && notifyValue != VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM
                             && notifyValue != VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES
                             && notifyValue != VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES
                             && notifyValue != VsmServiceInterfaceConstants.Kind.TRAILER_TYPE
                             && notifyValue != VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO
                             && notifyValue != VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE
                             && notifyValue != VsmServiceInterfaceConstants.Kind.IGN_UPDATE) {
                        if (propertyType == changedSettingsId) {
                            if (notifyValue == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                                presenterInstance.hideProgressbar();
                            } else if ((notifyValue == VsmServiceInterfaceConstants.Kind.TRAILER_WIDTH
                                && value > VehicleHmiConstants.VEHICLE_SPEED_EIGHT_MPH_TO_KMPH)) {
                                presenterInstance.onNotifyPopupAutoClose();
                            } else {
                                presenterInstance.onSettingsPropertyChanged(VehicleSettingsPropertyPool
                                         .getInstance().getVehicleSettingDetailList(), propertyType, notifyValue);
                            }
                        } else {
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "handleMessage else 1");
                        }
                    } else {
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "handleMessage else 2");
                    }
                }
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "presenterInstance is NULL");
            }
        }
    }

}




