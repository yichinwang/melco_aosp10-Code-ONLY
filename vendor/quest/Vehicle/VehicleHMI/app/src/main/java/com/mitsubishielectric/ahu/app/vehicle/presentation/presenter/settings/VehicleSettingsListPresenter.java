/**
 * @file VehicleSettingsListPresenter.java
 * @brief VehicleSettingsListPresenter class act as a interface between
 * IVehicleSettingsListPresenter andIVehicleSettingsListPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.IVehicleSettingsListModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsListModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsListView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;


/**
 * @brief VehicleSettingsListPresenter class act as a interface between
   IVehicleSettingsListPresenter and IVehicleSettingsListPresenter.
 */
public class VehicleSettingsListPresenter implements IVehicleSettingsListPresenter,
        IVehicleSettingsListModelNotify {

    /**
     * Instance of SettingsListItem array list.
     */
    private ArrayList<SettingsListItem> mSettingListItems;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of boolean variable for return status from language.
     */
    private boolean mIsReturnFromLanguage;

    /**
     * Instance of VehicleSettingsListView interface.
     */
    private IVehicleSettingsListView mVehicleSettingsListView;

    /**
     * Instance of VehicleSettingsListModel.
     */
    private VehicleSettingsListModel mVehicleSettingsListModel;

    private Data mData = Data.getInstance();

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mSettingTimer = new Timer(VehicleHmiConstants.ONE_SEC) {
        @Override
        public void onTimerStopped() {
            mSettingTimer.stop();
            int workingConditionSss = SystemSettingsInterfaceManager.getInstance()
                    .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
            int workingConditionVs = VsmServiceInterfaceManager.getInstance()
                    .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
            mSettingListItems = mVehicleSettingsListModel
                    .getSettingMainList();

            if (mSettingListItems != null
                    && (workingConditionSss == workingConditionVs)) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "TSSWC: " + workingConditionSss + " TVSWC: "
                                + workingConditionVs);
                mVehicleSettingsListView.updateChangedSettingsList(mSettingListItems);

            } else {
                mSettingTimer.start();
            }
        }
    };

    /**
     * @param vehicleSettingsListView : Instance of IVehicleSettingsListView.
     * @brief Constructor of VehicleSettingsListPresenter.
     */
    public VehicleSettingsListPresenter(IVehicleSettingsListView vehicleSettingsListView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mVehicleSettingsListView = vehicleSettingsListView;
        mVehicleSettingsListModel = new VehicleSettingsListModel();
        mVehicleSettingsListModel.addPresenterListener(this);
        int brandName = VsmServiceInterfaceManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2);
        VehicleSettingsPropertyPool.getInstance().setVehicleBrandConfig(brandName);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load Setting list.
     */
    @Override
    public void loadSettingsList() {
        TraceLog.entryLog();
        mSettingListItems = mVehicleSettingsListModel
                .getSettingMainList();
        if (mSettingListItems != null) {
            mVehicleSettingsListView.updateSettingsList(mSettingListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SETTING_LIST_ITEM_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check return from set them
     * @return boolean : Language return status
     */
    public boolean isReturnFromLanguage() {
        return mIsReturnFromLanguage;
    }

    /**
     * @brief Method to check return from set them
     * @param isReturnFromLanguage : flag to check written from language
     */
    public void setReturnFromLanguage(boolean isReturnFromLanguage) {
        mIsReturnFromLanguage = isReturnFromLanguage;
    }

    /**
     * @brief : Method to update the list when Language is changed.
     */
    public void onRefreshLanguageList() {
        TraceLog.entryLog();
        mIsReturnFromLanguage = false;
        mSettingListItems = mVehicleSettingsListModel.getSettingMainList();
        mIsReturnFromLanguage = true;
        mVehicleSettingsListView.updateChangedSettingsList(mSettingListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to load Setting details list position selected.
     */
    public int getSelectedPosition(int childId) {
        int position = Util.getPositionOfItemFromList(childId, mSettingListItems);
        return position;
    }

    /**
     * @brief Method to get working conditions
     */
    public int getworkingConditions() {
        return mVehicleSettingsListModel.getworkingConditionsfromService();
    }


    /**
     * @param settingId : setting list id
     * @brief Method to load Setting Details .
     */
    @Override
    public void loadSettingsDetails(int settingId, int settingValue) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAILS, settingId);
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP:
                mVehicleSettingsListModel.showIgnOffPopup();
                break;
            case VsmServiceInterfaceConstants.Kind.ENGINEERING_MODE:
                mVehicleSettingsListView.startEngineeringMode();
                break;
            case VsmServiceInterfaceConstants.Kind.DEALER_MODE:
                mVehicleSettingsListView.startDealerMode();
                break;
            case VsmServiceInterfaceConstants.Kind.ANTI_THEFT:
                mVehicleSettingsListView.startAntiTheft();
                break;
            case VsmServiceInterfaceConstants.Kind.COMPASS:
                mVehicleSettingsListView.startCompass();
                break;
            case VsmServiceInterfaceConstants.Kind.AUDIO:
                mVehicleSettingsListModel.updateAudioSettings(settingId);
                break;
            case VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3:
                mVehicleSettingsListModel.showDDpopup(settingId, settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE:
                if (mVehicleSettingsListModel.getKeySenseStatus()
                        == VehicleHmiConstants.KeySenseStatus.FAIL) {
                    mVehicleSettingsListModel.showKeysensePinSetUpPopup(settingId, settingValue);
                } else {
                    mVehicleSettingsListView.showKeySenseKeyPadValidationFragment();
                }
                break;
            default:
                mSettingListItems = mVehicleSettingsListModel
                        .getSettingMainList();
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_IS_FROM_SETTINGS_CONTAINER,
                        "loadSettingsDetails ismIsFromSettingsContainer:"
                                + mData.ismIsFromSettingsContainer());

                if (mData.ismIsFromSettingsContainer()) {
                    mVehicleSettingsListModel.updateSettingsContainerFragment(settingId);
                } else {
                    mVehicleSettingsListModel.updateSettingsDetails(settingId);
                }
                break;
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mVehicleSettingsListModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mVehicleSettingsListModel.stopObserving();
    }

    /**
     * @param externalInputKeyValue : reference to ExternalInputKeyValue
     * @brief Method to notify External Input Key pressed.
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
        if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER) {
            mVehicleSettingsListView.onTuneKnobEnterPressed();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION) {
            mVehicleSettingsListView.onTuneKnobRightScroll();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
            mVehicleSettingsListView.onTuneKnobLeftScroll();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_EXT_INPUT_KEY);
        }
        TraceLog.exitLog();
    }

    /**
     * @param kindValue : Status of the function
     * @brief Method to update Setting list.
     */
    @Override
    public void updateSettingsList(int kindValue) {
        TraceLog.entryLog();
        int workingConditionSss = SystemSettingsInterfaceManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
        int workingConditionVs = VsmServiceInterfaceManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "updateSettingsList() - SSWC: " + workingConditionSss + " VSWC: "
                        + workingConditionVs + " kindValue: " + kindValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SERVICE_WORKING_CONDITIONS,
                new Integer[]{workingConditionSss, workingConditionVs});

        mSettingListItems = mVehicleSettingsListModel
                .getSettingMainList();

        if (mSettingListItems != null
                && (workingConditionSss == workingConditionVs)) {
            int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (kindValue == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                    && screenSize != CommonControlConstants.ScreenSize.SEVEN_INCH) {
                mVehicleSettingsListView.updateSettingsList(mSettingListItems);
            } else {
                mVehicleSettingsListView.updateChangedSettingsList(mSettingListItems);
            }
        } else {
            if (mSettingListItems != null) {
                mSettingTimer.start();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mSettingListItems is null");
            }
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTINGS_LIST_ITEM);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Invalid SSWC: " + workingConditionSss + " VSWC: "
                            + workingConditionVs);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset timer.
     */
    @Override
    public void updateTimeoutReset() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @param kind  integer value to identify the type
     * @param value setting value
     * @brief Method to start keyense settings list.
     */
    @Override
    public void startKeysenseSettingsList(int kind, int value) {
        mVehicleSettingsListModel.updateSettingsDetails(kind);
    }

    /**
     * @param kind integer value to identify the type
     * @brief Method to show keysense keypad.
     */
    @Override
    public void showPinSetUpKeyPad(int kind) {
        mVehicleSettingsListView.showKeySenseKeyPadValidationFragment();

    }

    /**
     * @brief Method to get timer value.
     */
    @Override
    public int getKeySenseTimerStatus() {
        return mVehicleSettingsListModel.getKeySenseTimerStatus();
    }

    /**
     * @brief Method to close keypad.
     */
    @Override
    public void closeKeypad() {
        mVehicleSettingsListView.closeKeypad();
    }

    @Override
    public void notifyCloseKeypad() {
        mVehicleSettingsListView.notifyCloseKeypad();
    }

    /**
     * @param status : Status of the function
     * @brief Method to update implementation status.
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        mVehicleSettingsListView.updateImplementationStatus(status);
    }

    @Override
    public void stopExternalKeyListener() {
        mVehicleSettingsListModel.stopExternalKeyObserver();
    }

    @Override
    public void startExternalKeyListener() {
        mVehicleSettingsListModel.startExternalKeyObserver();
    }

    /**
     * @brief : Handle Settings changes
     */
    @Override
    public void onBankScrollItemChanged() {
        VehicleSettingsDetailModel vehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        ArrayList<Integer> viewChangeIdList = vehicleSettingsDetailModel.getViewChangeList();
        if (!viewChangeIdList.isEmpty()) {
            viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
        }
    }


    /**
     * @brief Interface to show popup related to Ign Off Status
     */
    @Override
    public void showDdcPopup(int kind, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
        mVehicleSettingsListModel.showDdcPopup(kind, value);
        TraceLog.exitLog();
    }

    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        TraceLog.log(Log.INFO, "KeySenseReset", "showKeysensePinEntryBlocked "
                + settingsId);
        mVehicleSettingsListModel.showKeysensePinEntryBlocked(settingsId);
    }

    @Override
    public void startTimer() {
        mVehicleSettingsListModel.startTimer();
    }
}
