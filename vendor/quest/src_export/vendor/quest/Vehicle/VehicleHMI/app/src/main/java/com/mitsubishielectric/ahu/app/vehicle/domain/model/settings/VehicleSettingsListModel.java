/**
 * @file VehicleSettingsListModel.java
 * @brief VehicleSettingsListModel This class provides data to VehicleSettingsListFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleSettingsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;


/**
 * @brief VehicleSettingsListModel class provides data to VehicleSettingsListFragment.
 */
public class VehicleSettingsListModel implements IVehicleSettingsListModel,
        IVehicleSettingsPropertyObserver {


    /**
     * Instance of VsmServiceInterfaceManager.
     */
    VsmServiceInterfaceManager mVsmServiceInterfaceManager = VsmServiceInterfaceManager
            .getInstance();

    /**
     * Instance of VehicleSettingsPropertyPool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mSettingsView;

    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleSettingsProperty mKeySenseSettings;

    /**
     * Instance of VehicleSettingsProperty denoting Settings ID.
     */
    private VehicleSettingsProperty mSettingsId;

    /**
     * Instance of VehicleSettingsProperty denoting Changed Settings ID.
     */
    private VehicleSettingsProperty mChangedSettingsId;
    /**
     * Instance of VehicleSettingsProperty denoting Timeout changes.
     */
    private VehicleSettingsProperty mTimeoutSettingId;

    /**
     * Instance of VehicleSettingsProperty
     */
    private VehicleSettingsProperty mExternalInputKey;

    /**
     *Instance of Integer array list.
     */
    private ArrayList<Integer> mFeatureList = new ArrayList<>();

    /**
     * Handler instance VehicleSettingsModelHandler.
     */
    private VehicleSettingsListModelHandler mHandler;

    /**
     * @brief Constructor of VehicleSettingsListModel class.
     */
    public VehicleSettingsListModel() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

        //Get all observable properties for Vehicle front
        if (mVehicleSettingsPropertyPool != null) {
            mSettingsView = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_ID);
            mKeySenseSettings = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mExternalInputKey = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.EXTERNAL_INPUT_KEY);
            mChangedSettingsId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID);
            mTimeoutSettingId = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_RESET_TIMEOUT_SCREEN);

        }

        mFeatureList.add(VsmServiceInterfaceConstants.Kind.LIGHTS);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.UNITS);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.MIRRORS);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.LANGUAGE);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.RESET);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.BRAKES);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.DISPLAY);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.AUDIO);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.CAMERA);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.NOTIFICATION);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION);
        mFeatureList.add(VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mExternalInputKey.registerObserver(this);
        mChangedSettingsId.registerObserver(this);
        mTimeoutSettingId.registerObserver(this);
        mKeySenseSettings.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unregisterObserver");
        mExternalInputKey.unRegisterObserver(this);
        mChangedSettingsId.unRegisterObserver(this);
        mTimeoutSettingId.unRegisterObserver(this);
        mKeySenseSettings.unRegisterObserver(this);
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startExternalKeyObserver() {
        mExternalInputKey.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopExternalKeyObserver() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unregisterObserver");
        mExternalInputKey.unRegisterObserver(this);
    }

    /**
     * @brief Method to update Settings details.
     * @param index : Settings Details item mIndex.
     */
    @Override
    public void updateSettingsDetails(int index) {
        TraceLog.entryLog();
        mSettingsView.setData(VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);
        mSettingsId.setData(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Settings details.
     * @param index : Settings Details item mIndex.
     */
    @Override
    public void updateAudioSettings(int index) {
        TraceLog.entryLog();
        mSettingsView.setData(VehicleHmiConstants.SettingsViewId.AUDIO_SETTINGS);
        mSettingsId.setData(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Settings Container.
     * @param index : Settings Details item mIndex.
     */
    @Override
    public void updateSettingsContainerFragment(int index) {
        TraceLog.entryLog();
        mSettingsView.setData(VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);
        mSettingsId.setData(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active setting id
     * @return int : setting Id
     */
    @Override
    public int getActiveSettingsId() {
        return mSettingsId.getData();
    }

    /**
     * @brief Interface to show popup related to Ign Off Status
     */
    @Override
    public void showIgnOffPopup() {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
        if ((mData.getmIsVehicleResumed()) && (mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind
                .WORKING_CONDITION) == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID)) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM_INSIDE_IF, "Inside if");
            mVsmServiceInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_CANCELABLE_IGN_OFF_POPUP,
                    VsmServiceInterfaceConstants.IgnOffPopUp.SHOW_IGN_OFF_POPUP);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "showIgnOffPopup: Invaild");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to show popup related to Ign Off Status
     */
    @Override
    public void showDdcPopup(int kind, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
        mVsmServiceInterfaceManager.setStatus(kind, value);
        TraceLog.exitLog();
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

    /**
     * @brief Method to show popup related to dd pin setup popup
     */
    @Override
    public void showDDpopup(int kind, int value) {
        TraceLog.entryLog();
        mVsmServiceInterfaceManager.setStatus(kind, value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get keysense pin
     */
    @Override
    public int getKeySensePinNumber() {
        return mVsmServiceInterfaceManager.getmKeysensePinNumber();
    }

    /**
     * @brief Method to get keysense status
     */
    @Override
    public int getKeySenseStatus() {
        return mVsmServiceInterfaceManager.getmKeySenseStatus();
    }

    /**
     * @brief Method to get keysense timer status
     */
    @Override
    public int getKeySenseTimerStatus() {
        return mVsmServiceInterfaceManager.getKeySenseTimerRemaining();
    }

    /**
     * @brief Method to show keysense pin entry blocked popup
     */
    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        mVsmServiceInterfaceManager.setStatus(settingsId, 0);
    }

    @Override
    public void startTimer() {
        mVsmServiceInterfaceManager.startKeysenseTimer();
    }

    /**
     * @brief Method to get Settings item list.
     * @return SettingsListItem : ArrayList.
     */
    @Override
    public ArrayList<SettingsListItem> getSettingMainList() {
        ArrayList<SettingsListItem> settingsList = mVsmServiceInterfaceManager.getSettingList(
                VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS);
        ArrayList<SettingsListItem> systemSettingsList = SystemSettingsInterfaceManager
                .getInstance().getSettingList(VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS);
        systemSettingsList = sortSystemSettingMainList(settingsList, systemSettingsList);

        return Util.mergeSettingListItem(settingsList, systemSettingsList);
    }

    /**
     * @brief Method to remove duplicate setting item in systemsettinglist.
     * @param vsmSettingsList : Vsm main setting list
     * @param systemSettingsList : System main setting list
     * @return ArrayList : Sorted System Setting List
     */
    private ArrayList<SettingsListItem> sortSystemSettingMainList(ArrayList<SettingsListItem> vsmSettingsList,
                                                                  ArrayList<SettingsListItem> systemSettingsList) {
        TraceLog.entryLog();
        ArrayList<SettingsListItem> sortedList = new ArrayList<>();
        sortedList.addAll(systemSettingsList);
        if (vsmSettingsList != null && systemSettingsList != null) {
            int settingListSize = systemSettingsList.size();
            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < settingListSize; i++) {
                if (systemSettingsList.get(i).getSettingId() != VsmServiceInterfaceConstants.Kind.UNITS
                        && vsmSettingsList.contains(systemSettingsList.get(i))) {
                    sortedList.remove(systemSettingsList.get(i));
                }
            }
        }
        TraceLog.exitLog();
        return sortedList;
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IVehicleSettingsListModelNotify.
     */
    public void addPresenterListener(IVehicleSettingsListModelNotify presenterListener) {
        mHandler = new VehicleSettingsListModelHandler(presenterListener);
    }

    /**
     * @brief Method to get working conditions
     */
    public int getworkingConditionsfromService() {
        return mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind
                .WORKING_CONDITION);
    }


    @Override
    public void notifySettingsPropertyChange(int propertyType, int data) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_SETTINGS_PROPERTY_CHANGED_VSLM,
                new Integer[]{propertyType, data});
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", propertyType);
        bundle.putInt("NotifyValue", data);
        bundle.putInt("externalInputKeyValue", mExternalInputKey.getPropertyType());
        bundle.putInt("ChangedSettingsID", mChangedSettingsId.getPropertyType());
        bundle.putInt("TimeoutSettingsID", mTimeoutSettingId.getPropertyType());

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL_VALUE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleSettingsModelHandler class.
     */
    private static class VehicleSettingsListModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleSettingsListModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleSettingsListModelNotify interface
         * @brief Parameterized constructor for VehicleSettingsModelHandler.
         */
        public VehicleSettingsListModelHandler(IVehicleSettingsListModelNotify presenter) {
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
            int propertyType = bundle.getInt("NotifyPropertyType");
            int externalInputKeyId = bundle.getInt("externalInputKeyValue");
            int notifyValue = bundle.getInt("NotifyValue");
            final int changedSettingsId = bundle.getInt("ChangedSettingsID");

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_MODEL_NOTIFYVALUE, notifyValue);
            IVehicleSettingsListModelNotify presenterInstance = mPresenterInstance.get();

            if (presenterInstance != null) {
                if (propertyType == externalInputKeyId) {
                    presenterInstance.onExternalInputKeyObserved(notifyValue);
                } else if (propertyType == changedSettingsId) {
                    int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
                    if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        if (notifyValue == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION
                                || notifyValue == VsmServiceInterfaceConstants
                                .Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) {
                            presenterInstance.updateSettingsList(notifyValue);
                        }
                    } else if (propertyType == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                        presenterInstance.notifyCloseKeypad();
                        presenterInstance.updateSettingsList(notifyValue);
                    } else {
                        presenterInstance.updateSettingsList(notifyValue);
                    }
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES) {
                    presenterInstance.showPinSetUpKeyPad(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES);
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS
                        || notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
                    presenterInstance.startKeysenseSettingsList(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                            0);
                } else if (notifyValue == VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD) {
                    presenterInstance.closeKeypad();
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_OBJECT,
                        "presenterInstance is null");
            }
        }
    }

}
