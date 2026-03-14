/**
 * @file VehicleSettingsDetailPresenter.java
 * @brief VehicleSettingsDetailPresenter This class act as a interface between
 *     IVehicleSettingsDetailPresenter and  IVehicleSettingsDetailPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */


package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.content.Context;
import android.util.Log;
import android.widget.RadioButton;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ILicenseSettingView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ITrailerTypeView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.IVehicleSettingsDetailModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.ITirePressureSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.ITrailerPopupSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsContainerView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsDetailView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.SurroundSoundFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;


/**
 * @brief VehicleSettingsDetailPresenter class act as a interface between
 *     IVehicleSettingsDetailPresenter and  IVehicleSettingsDetailPresenter.
 */
public class VehicleSettingsDetailPresenter implements IVehicleSettingsDetailPresenter,
    IVehicleSettingsDetailModelNotify {

    /**
     * Variable to store initial selected item position by tune knob after ING RUN
     */
    private static boolean sInitialItemPosition = false;

    /**
     * Instance of IVehicleSettingsListView interface.
     */
    private IVehicleSettingsDetailView mVehicleSettingsDetailView;

    /**
     * Instance of Data class.
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IAudioSettingsBaseView interface.
     */
    private IAudioSettingsView mAudioSettingsView;

    /**
     * Instance of ITirePressureSettingsView interface.
     */
    private ITirePressureSettingsView mTirePressureSettingsView;

    /**
     * Instance of ITrailerTypeView interface.
     */
    private ITrailerTypeView mTrailerTypeView;


    /**
     * Variable is used to hold the reference of ITrailerPopupSettingsView
     */
    private ITrailerPopupSettingsView mTrailerPopupSettingsView;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * Instance of ILicenseSettingView interface.
     */
    private ILicenseSettingView mLicenseSettingView = null;

    /**
     * Instance of VehicleSettingsDetailModel class.
     */
    private VehicleSettingsDetailModel mVehicleSettingsDetailModel;

    /**
     * Instance of SettingsListItem arraylist.
     */
    private ArrayList<SettingsListItem> mSettingDetailListItems = new ArrayList<>();

    /**
     * Variable to check whether Settings opened from Delete Tire Pressure
     */
    private boolean mIsOpenFromDeleteTireSettings = false;

    /**
     * Variable to hold the context
     */
    private Context mContext;

    /**
     * Variable to hold the boolean value.
     */
    private boolean mIsDeSelectRadio = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;

    /**
     * Variable to check whether Settings opened from User Profile
     */
    private boolean mIsOpenFromUserProfile = false;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of IVehicleSettingsContainerView interface.
     */
    private IVehicleSettingsContainerView mVehicleSettingsContainerView;

    /**
     * Instance of boolean variable for return status from language.
     */
    private boolean mIsReturnFromLanguage;

    /**
     * constant for speed.
     */
    private double mSpeedConst;

    /**
     * @param vehicleSettingsDetailView : Instance of IVehicleSettingsDetailView.
     * @brief Constructor of VehicleSettingsDetailPresenter.
     */
    public VehicleSettingsDetailPresenter(IVehicleSettingsDetailView vehicleSettingsDetailView,
                                          IAudioSettingsView audioSettingsView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mVehicleSettingsDetailView = vehicleSettingsDetailView;
        this.mAudioSettingsView = audioSettingsView;
        mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        mSpeedConst = Util.getSpeedConstant();
        addPresenterListener();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

        TraceLog.exitLog();
    }

    /**
     * @param tirePressureSettingsView : Instance of ITirePressureSettingsView.
     * @brief Constructor of VehicleSettingsDetailPresenter.
     */
    public VehicleSettingsDetailPresenter(ITirePressureSettingsView tirePressureSettingsView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mSpeedConst = Util.getSpeedConstant();
        this.mTirePressureSettingsView = tirePressureSettingsView;
        mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        addPresenterListener();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        TraceLog.exitLog();
    }

    /**
     * @param trailerTypeView : Instance of ITrailerTypeView.
     * @brief Constructor of VehicleSettingsDetailPresenter.
     */
    public VehicleSettingsDetailPresenter(ITrailerTypeView trailerTypeView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mTrailerTypeView = trailerTypeView;
        mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        mSpeedConst = Util.getSpeedConstant();
        addPresenterListener();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        TraceLog.exitLog();
    }

    /**
     * @param popupSettingsView : Instance of ITrailerPopupSettingsView.
     * @brief Constructor of VehicleSettingsDetailPresenter.
     */
    public VehicleSettingsDetailPresenter(ITrailerPopupSettingsView popupSettingsView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mTrailerPopupSettingsView = popupSettingsView;
        mVehicleSettingsDetailModel = new VehicleSettingsDetailModel();
        mSpeedConst = Util.getSpeedConstant();
        addPresenterListener();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add presenter listener.
     */
    private void addPresenterListener() {
        TraceLog.entryLog();
        mVehicleSettingsDetailModel.addPresenterListener(this, this);
        TraceLog.exitLog();
    }


    /**
     * @param vehicleSettingsContainerView : Instance of IVehicleSettingsDetailView.
     * @brief Register for VehicleSettingsDetailPresenter.
     */
    public void addVehicleSettingsDetailPresenter(IVehicleSettingsContainerView
                                                      vehicleSettingsContainerView) {
        TraceLog.entryLog();
        this.mVehicleSettingsContainerView = vehicleSettingsContainerView;

        TraceLog.exitLog();
    }

    /**
     * @brief Method to add View Listener.
     */
    public void addViewListener(ILicenseSettingView licenseSettingView) {
        this.mLicenseSettingView = licenseSettingView;
    }

    /**
     * @brief Method to load Setting details sub list.
     */
    @Override
    public void loadSettingsDetailList() {
        TraceLog.entryLog();
        int settingsId = mVehicleSettingsDetailModel.getActiveSettingsDetailId();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "VehicleSettingsDetailsPres loadSettingsDetailList : " + settingsId);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_DETAIL_LIST, "settingsId : " + settingsId);
        if (settingsId >= 0 && null != mVehicleSettingsDetailView) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VSDP mSettingDetailListItems: "
                    + (mSettingDetailListItems != null
                    ? mSettingDetailListItems.size() : VehicleHmiConstants.INVALID_INT_VALUE));
            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "VehicleSettingsDetailsPres loadSettingsDetailList else");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load Audio Setting details sub list.
     */
    @Override
    public void loadAudioSettingsListItem() {
        TraceLog.entryLog();

        int settingsId = VsmServiceInterfaceConstants.Kind.AUDIO;
        if (settingsId >= 0) {
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);
            if (null != mAudioSettingsView) {
                mAudioSettingsView.loadAudioSettingsView(mSettingDetailListItems);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load number of axles and tire values.
     */
    @Override
    public void loadNumberOfAxlesTires() {
        TraceLog.entryLog();
        int settingsId = VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES;
        if (settingsId >= 0) {
            if (mVehicleSettingsDetailModel != null) {
                mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingsId);
                if (mSettingDetailListItems != null && mTirePressureSettingsView != null) {
                    mTirePressureSettingsView.loadNumberOfAxlesTires(mSettingDetailListItems);
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load Current Trailer Settings.
     */
    @Override
    public void loadCurrentTrailerDetails(int settingsId) {
        TraceLog.entryLog();
        mIsOpenFromDeleteTireSettings = true;
        mVehicleSettingsDetailModel.setSettingData(settingsId);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_CURRENT_TRAILER_DETAILS, "settingsId : " + settingsId);
        if (settingsId >= 0) {
            if (mVehicleSettingsDetailView != null) {
                mVehicleSettingsDetailView.updateSettingsDetailsHeader(settingsId);
                mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingsId);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_DETAIL_LIST, settingsId);
                mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_DETAIL_VIEW_NULL);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @return status : boolean type
     * @brief Method to check whether Settings opened from Delete Tire Pressure.
     */
    @Override
    public boolean isOpenFromDeleteTireSettings() {
        return mIsOpenFromDeleteTireSettings;
    }

    /**
     * @brief Method to set isOpenFromDeleteTireSettings flag.
     * @param isOpenFromDeleteTireSettings : Boolean value.
     */
    public void setIsOpenFromDeleteTireSettings(boolean isOpenFromDeleteTireSettings) {
        mIsOpenFromDeleteTireSettings = isOpenFromDeleteTireSettings;
    }

    @Override
    public void checkKeysenseStatus(int kind) {
        if (mVehicleSettingsDetailModel.getKeySenseStatus()
            == VehicleHmiConstants.KeySenseStatus.FAIL) {
            mVehicleSettingsDetailModel.showKeysensePinSetUpPopup(kind, 0);
        } else {
            mVehicleSettingsDetailView.showKeySenseKeyPadValidationFragment();
        }
    }

    @Override
    public void showKeysensePinEntryBlocked(int settingsId) {
        mVehicleSettingsDetailModel.showKeysensePinEntryBlocked(settingsId);
    }

    @Override
    public void startTimer() {
        mVehicleSettingsDetailModel.startTimer();
    }

    @Override
    public void updateTrailerSurroundCameraData(int id, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTING_DETAIL_PRESENTER_ID_VALUE,
            new Integer[]{ id, value});
        mVehicleSettingsDetailModel.setSettingsListItem(id, value);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the popup auto close
     */
    @Override
    public void onNotifyPopupAutoClose() {

        if (mTrailerPopupSettingsView != null) {
            TraceLog.log(Log.INFO, "VehicleSettingsDetailPresenter:", "onNotifyPopupAutoClose");
            mTrailerPopupSettingsView.onNotifyPopupClosed();
        } else {
            TraceLog.log(Log.INFO, "onNotifyPopupAutoClose ", "mTrailerPopupSettingsView is null ");
        }

    }

    /**
     * @brief This method is used to notify trailer type
     */
    @Override
    public void notifyTrailerType(int id, int value) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "notifyTrailerType id:" + id + "value:" + value);
        if (mTrailerTypeView != null) {
            mTrailerTypeView.notifyTrailerType(id, value);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_TYPE_VIEW_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method to load Setting details clock and date list.
     */
    @Override
    public void loadClockAndDateDetails() {
        TraceLog.entryLog();

        int settingsId = VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE;
        mVehicleSettingsDetailModel.setSettingData(settingsId);
        mVehicleSettingsDetailModel.updateSettingsDetialViewId();
        if (settingsId >= 0 && mVehicleSettingsDetailView != null) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);

            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_CLOCK_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load Setting details My profile list.
     */
    @Override
    public void loadMyProfileDetails() {
        TraceLog.entryLog();
        mIsOpenFromUserProfile = true;
        int settingsId = VsmServiceInterfaceConstants.Kind.MY_PROFILE;
        mVehicleSettingsDetailModel.setSettingData(settingsId);
        mVehicleSettingsDetailModel.updateSettingsDetialViewId();
        if (settingsId >= 0) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);

            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load Setting details Notification list.
     */
    @Override
    public void loadNotificationDetails() {
        TraceLog.entryLog();
        int settingsId = VsmServiceInterfaceConstants.Kind.NOTIFICATION;
        mVehicleSettingsDetailModel.setSettingData(settingsId);
        mVehicleSettingsDetailModel.updateSettingsDetialViewId();
        if (settingsId >= 0) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);

            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL,
                "loadNotificationDetails: settingId is invalid");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load System Trusted Credentials.
     */
    @Override
    public void loadSystemTrustedCredentials() {
        TraceLog.entryLog();
        int settingsId = VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
            "VehicleSettingsDetailsPres loadSystemTrustedCredentials size : " + settingsId);
        mVehicleSettingsDetailModel.setSettingData(settingsId);
        if (settingsId >= 0) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);

            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL,
                "loadSystemTrustedCredentials: settingId is invalid");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to load Setting details list.
     */
    @Override
    public void loadSettingsListView() {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_LIST_VIEW, "LSLV... ");
        ArrayList<Integer> viewChangeIdList = mVehicleSettingsDetailModel.getViewChangeList();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "loadSettingsListView() viewChangeIdList.size() : " + viewChangeIdList.size());
        for (int i = 0; i < viewChangeIdList.size(); i++) {
            TraceLog.log(Log.INFO, "BACK ", "ViewChangeIdList--loadSettingsListView"
                + viewChangeIdList.get(i));
        }
        int parentId;
        int childId;
        if (!viewChangeIdList.isEmpty()) {
            viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
        }

        if (viewChangeIdList.isEmpty()) {
            TraceLog.log(Log.INFO, "loadSettingsListView() ", "updateSettingsView() , SettingsViewId = "
                + VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
            mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants.SettingsViewId
                .VEHICLE_SETTINGS_LIST_VIEW);

        } else if (viewChangeIdList.size() == VehicleHmiConstants.FIRST_INDEX) {
            parentId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(parentId);
            mVehicleSettingsDetailModel.setSettingData(parentId);
            mSettingDetailListItems = mVehicleSettingsDetailModel.getSettingsDetailList(parentId);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "loadSettingsListView() else if parentId : " + parentId
                            + " mSettingDetailListItems : " + mSettingDetailListItems);
            mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
        } else {
            childId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
            parentId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.SECOND_INDEX);
            TraceLog.log(Log.INFO, "loadSettingsListView() ",
                 "fetchItemsForThirdLayer() childId = " + childId + " parentId =" + parentId);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_LIST_VIEW_ELSE,
                    "parentId : " + parentId + "childId : " + childId);
            fetchItemsForThirdLayer(childId, parentId);
        }

        boolean visibility = true;
        if ((mSettingDetailListItems.size() <= VehicleHmiConstants.CURRENT_SETTING_DETAIL_VERTICAL_SPAN)
            && (mScreenSize.getData() != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
            visibility = false;
        }

        mVehicleSettingsDetailView.showScrollButton(visibility);
        TraceLog.exitLog();
    }


    /**
     * @brief Function to handel timeout screen.
     */
    public void handelTimeoutScreen() {
        mVehicleSettingsDetailModel.handelTimeoutScreen(VehicleHmiConstants.SettingsViewId
            .VEHICLE_SETTINGS_LIST_VIEW);
    }

    /**
     * @brief Function to handel Reset timeout screen.
     */
    public void handelResetTimeoutScreen() {
        mVehicleSettingsDetailModel.handelResetTimeoutScreen(VehicleHmiConstants.SettingsViewId
            .VEHICLE_SETTINGS_LIST_VIEW);
    }

    /**
     * @brief Function to handle radio dab categories exit.
     */
    public void handleRadioDabCategoriesBack() {
        mVehicleSettingsDetailModel.handleRadioCategoriesBack();
    }

    /**
     * @brief Function to handle radio setup exit.
     */
    public void handleRadioSetupBack() {
        TraceLog.entryLog();
        mVehicleSettingsDetailModel.handleRadioSetupBack();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to reset setting view on timeout screen.
     */
    public void resetTimeoutScreen() {
        mVehicleSettingsDetailModel.resetSettingsView();
    }

    /**
     * @brief Function to load Setting details list on timeout.
     */
    @Override
    public void loadSettingsListViewOnTimeout() {
        ArrayList<Integer> viewChangeIdList = mVehicleSettingsDetailModel.getViewChangeList();
        int parentId;
        int childId;
        if (!viewChangeIdList.isEmpty()) {
            Data.getInstance().setmVehicleSettingsTimeoutPositionId(viewChangeIdList.get(0));
            childId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
            viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
        } else {
            childId = VehicleHmiConstants.ZERO_INDEX;
        }
        if (viewChangeIdList.isEmpty()) {
            TraceLog.entryLog();
            mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants.SettingsViewId
                .VEHICLE_SETTINGS_LIST_VIEW);
            TraceLog.exitLog();
        } else {
            parentId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
            if (parentId == VsmServiceInterfaceConstants.Kind.BALANCE_FADE
                || parentId == VsmServiceInterfaceConstants.Kind.EQUALIZER
                || parentId == VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME
                || parentId == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND
                || parentId == VsmServiceInterfaceConstants.Kind.LOUDNESS
                || parentId == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET
                || parentId == VsmServiceInterfaceConstants.Kind.AUTO_PLAY
                || parentId == VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO
                || parentId == VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR) {

                int subChildId;
                if (!viewChangeIdList.isEmpty()) {
                    subChildId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
                    viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
                } else {
                    subChildId = VehicleHmiConstants.ZERO_INDEX;
                }
                if (!viewChangeIdList.isEmpty()) {
                    int subParentId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
                    mVehicleSettingsDetailView.updateSettingsDetailsHeader(subParentId);
                    mVehicleSettingsDetailModel.setSettingData(subParentId);
                    mSettingDetailListItems = mVehicleSettingsDetailModel.getSettingsDetailList(subParentId);
                    mVehicleSettingsDetailView.updateTuneKnobSelectedPosition(Util
                        .getPositionOfItemFromList(subChildId, mSettingDetailListItems));
                    mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
                }
                fetchItemsForThirdLayer(parentId, parentId);
            } else {
                mVehicleSettingsDetailView.updateSettingsDetailsHeader(parentId);
                mVehicleSettingsDetailModel.setSettingData(parentId);
                mSettingDetailListItems = mVehicleSettingsDetailModel.getSettingsDetailList(parentId);
                mVehicleSettingsDetailView.updateTuneKnobSelectedPosition(Util
                    .getPositionOfItemFromList(childId, mSettingDetailListItems));
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_LIST_VIEW_ON_TIMEOUT,
                        "parentId : " + parentId + "childId : " + childId);
                mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
            }
        }
    }

    /**
     * @brief Function to load Setting details list position selected.
     */
    public void getSelectedPosition() {
        ArrayList<Integer> viewChangeIdList = mVehicleSettingsDetailModel.getViewChangeList();
        if (viewChangeIdList.size() >= VehicleHmiConstants.INCREMENT_VALUE
            && viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.INCREMENT_VALUE)
            != VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
            && viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.INCREMENT_VALUE)
            != VsmServiceInterfaceConstants.Kind.LANGUAGE) {
            int childId;
            if (!viewChangeIdList.isEmpty() && viewChangeIdList.size() >= VehicleHmiConstants.LIST_SIZE_TWO) {
                childId = viewChangeIdList.get(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
                viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
            } else {
                childId = VehicleHmiConstants.ZERO_INDEX;
            }
            mVehicleSettingsDetailView.updateTuneKnobSelectedPosition(Util
                .getPositionOfItemFromList(childId, mSettingDetailListItems));
        }
    }

    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mVehicleSettingsDetailModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mVehicleSettingsDetailModel.stopObserving();
    }

    /**
     * @param position             : int mIndex of the List item.
     * @param radioButtonArrayList : array list list of radio Buttons.
     * @brief Called when radio button checked.
     */
    @Override
    public void onSettingsViewChanged(int position, ArrayList<RadioButton> radioButtonArrayList) {
        TraceLog.entryLog();


        SettingsListItem settingListItem = mSettingDetailListItems.get(position);
        int indexChecked = VehicleHmiConstants.ZERO_INDEX;
        for (int i = VehicleHmiConstants.ZERO_INDEX; i < radioButtonArrayList.size(); i++) {
            if (radioButtonArrayList.get(i).isChecked()) {
                indexChecked = i;
                break;
            }
        }

        if (settingListItem.getSettingId() == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS) {
            settingListItem.setSettingValue(indexChecked);
            mVehicleSettingsDetailModel.setSettingsListItem(settingListItem.getSettingId(),
                settingListItem.getSettingPossibleValues()[indexChecked]);
        } else {
            settingListItem.setSettingValue(indexChecked);
            mVehicleSettingsDetailModel.setSettingsListItem(settingListItem.getSettingId(),
                settingListItem.getSettingValue());
        }

        TraceLog.exitLog();
    }

    /**
     * @param position : int mIndex of the List item.
     * @param newValue : int new value for the number picker value.
     * @brief Called when number picker value is changed.
     */
    @Override
    public void onSettingsViewChanged(int position, int newValue) {
        TraceLog.entryLog();
        if (newValue >= VehicleHmiConstants.ZERO_INDEX && position >= VehicleHmiConstants
            .ZERO_INDEX) {
            SettingsListItem settingListItem = mSettingDetailListItems.get(position);
            settingListItem.setSettingValue(newValue);

            switch (settingListItem.getSettingId()) {

                case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                    int headLightSensitivityLevel = settingListItem.getSettingValue();

                    if (headLightSensitivityLevel == VehicleHmiConstants
                        .HeadLightSensitivityLevel.LEVEL_0) {
                        headLightSensitivityLevel = VsmServiceInterfaceConstants
                            .ExternalLightSensorLevel.LEVEL_0;
                    } else if (headLightSensitivityLevel == VehicleHmiConstants
                        .HeadLightSensitivityLevel.LEVEL_1) {
                        headLightSensitivityLevel = VsmServiceInterfaceConstants
                            .ExternalLightSensorLevel.LEVEL_1;
                    } else if (headLightSensitivityLevel == VehicleHmiConstants
                        .HeadLightSensitivityLevel.LEVEL_2) {
                        headLightSensitivityLevel = VsmServiceInterfaceConstants
                            .ExternalLightSensorLevel.LEVEL_2;
                    } else if (headLightSensitivityLevel == VehicleHmiConstants
                        .HeadLightSensitivityLevel.LEVEL_3) {
                        headLightSensitivityLevel = VsmServiceInterfaceConstants
                            .ExternalLightSensorLevel.LEVEL_3;
                    } else {
                        TraceLog.log(VehicleHmiConstants.TAG, "Invalid Head Light Sensitivity Level");
                    }

                    mVehicleSettingsDetailModel.setSettingsListItem(settingListItem.getSettingId(),
                        headLightSensitivityLevel);
                    break;
                default:
                    mVehicleSettingsDetailModel.setSettingsListItem(settingListItem.getSettingId(),
                        settingListItem.getSettingValue());
                    break;
            }


        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_VIEW_CHANGED_SETTING_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @param position  : int mIndex of the List item.
     * @param isChecked : boolean newvalue for the number picker value.
     * @brief Called when there is a change toggle button bool.
     */
    @Override
    public void onSettingsViewChanged(int position, boolean isChecked) {
        TraceLog.entryLog();
        SettingsListItem settingListItem = mSettingDetailListItems.get(position);
        settingListItem.setSettingValue(isChecked ? VehicleHmiConstants
            .ToggleSelection.CHECKED : VehicleHmiConstants.ToggleSelection.NOT_CHECKED);
        mVehicleSettingsDetailModel.setSettingsListItem(settingListItem.getSettingId(),
            settingListItem.getSettingValue());

        TraceLog.exitLog();
    }

    /**
     * @param position : int mIndex of the List item.
     * @brief Method when setting view is changed
     */
    @Override
    public void onSettingsViewChanged(int position) {
        for (int i = VehicleHmiConstants.ZERO_INDEX; i < mSettingDetailListItems
            .size(); i++) {
            mSettingDetailListItems.get(i).setSettingValue(VehicleHmiConstants.ToggleSelection
                .NOT_CHECKED);
        }
        if (mSettingDetailListItems.get(position).getSettingValue() == VehicleHmiConstants
            .ToggleSelection.NOT_CHECKED) {
            mSettingDetailListItems.get(position).setSettingValue(VehicleHmiConstants
                .ToggleSelection.CHECKED);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_VIEW_CHANGED, " position : " + position);
            mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
        }

        TraceLog.exitLog();
    }

    /**
     * @param settingDetailListItems : ArrayList setting Detail List.
     * @param propertyType           : Property Type.
     * @brief Method to invoke when property is changed.
     */
    @Override
    public void onSettingsPropertyChanged(ArrayList<SettingsListItem>
                                              settingDetailListItems, int propertyType, int kind) {
        TraceLog.entryLog();
        updateDriverDistractionStatus();
        if (mVehicleSettingsDetailView != null) {

            //Set clickable false for current Setting Id.
            if (mVehicleSettingsDetailModel.getActiveViewId() == VehicleHmiConstants.SettingsViewId
                .VEHICLE_DETAIL_LIST_VIEW) {
                if (propertyType == VsmServiceInterfaceConstants.Kind.UNITS) {
                    settingDetailListItems = mVehicleSettingsDetailModel
                        .getSettingsDetailList(propertyType);
                }
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingDetailListItems.clone();
                mVehicleSettingsDetailView.updateChangedSettingsDetails(settingDetailListItems);

            } else if (mVehicleSettingsDetailModel.getActiveViewId() == VehicleHmiConstants.SettingsViewId
                    .VEHICLE_SETTINGS_LIST_VIEW) {
                mSettingDetailListItems = (ArrayList<SettingsListItem>) settingDetailListItems.clone();
                mVehicleSettingsDetailView.updateChangedSettingsDetails(settingDetailListItems);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_PROPERTY_NOT_CHANGED);
            }
            if (mVehicleSettingsDetailModel.getActiveSettingsDetailId()
                == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE
                && VsmServiceInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                mVehicleSettingsContainerView.dismissDialog();
                setTirePressureListOnDriverDistarction(VsmServiceInterfaceConstants
                    .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
            }
            int position = Util.getPositionOfItemFromList(kind, mSettingDetailListItems);
            if (position >= VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mVehicleSettingsDetailView.notifyInfoStatus(kind, mSettingDetailListItems
                    .get(position).getSettingValue());
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide progressbar.
     */
    @Override
    public void hideProgressbar() {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailView != null) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailsPresenter "
                    + "hideProgressbar");
            mVehicleSettingsDetailView.hideProgressbar();
        }
        TraceLog.exitLog();
    }

    @Override
    public void showPinSetUpKeyPad(int kind) {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailView != null) {
            mVehicleSettingsDetailView.showKeySenseKeyPadValidationFragment();
        }
        TraceLog.exitLog();
    }

    @Override
    public void startKeysenseSettingsList(int kind, int value) {
        //mVehicleSettingsDetailModel.updateSettingsDetialSettingId(kind);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_START_KEYSENSE_SETTING_LIST,
                " kind : " + kind + " value : " + value);
        if (kind >= 0) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(kind);
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(kind);
            updateView();
            mVehicleSettingsDetailModel.setSettingData(kind);
            mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
        }
    }

    @Override
    public void closeKeypad() {
        if (null != mVehicleSettingsDetailView && getVehicleModel()
            == VsmServiceInterfaceConstants.VehicleModel.RU) {
            mVehicleSettingsDetailView.closeKeypad();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_DETAIL_VIEW_NULL);
        }
    }

    @Override
    public int getKeySenseTimerStatus() {
        return mVehicleSettingsDetailModel.getKeySenseTimerStatus();
    }

    /**
     * @brief : This method is used to update the title of trailer name.
     */
    @Override
    public void updateTitle() {
        if (mVehicleSettingsDetailView != null) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_TITLE_INVOKED);
            mVehicleSettingsDetailView.updateTrailerTitle();
        }
    }

    /**
     * @param context : context
     * @brief This method is used to set the application context
     */
    public void setContext(Context context, boolean isDeSelect) {
        mContext = context.getApplicationContext();
        mIsDeSelectRadio = isDeSelect;
    }

    /**
     * @param position : int mIndex of the List item.
     * @brief Method when setting view is changed
     */
    @Override
    public void onSettingsViewChangedForSubListSelection(int position) {
        TraceLog.entryLog();
        //Check for the isRestricted state to show restriction popup
        if (mSettingDetailListItems.get(position).getRestrictionStatus()
            == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            if (mVehicleSettingsDetailModel.getActiveSettingsDetailId()
                == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                mVehicleSettingsDetailModel.setSettingsListItem(mVehicleSettingsDetailModel
                    .getActiveSettingsDetailId(), position);
            } else {
                mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems.get(position)
                    .getSettingId(), mSettingDetailListItems.get(position)
                    .getSettingValue());
            }
        } else {
            SettingsListItem localSettingItem = mSettingDetailListItems.get(position);
            if (localSettingItem.getSettingId() != VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                for (int count = VehicleHmiConstants.ZERO_INDEX; count < mSettingDetailListItems
                    .size(); count++) {
                    if (localSettingItem.getSettingId() == mSettingDetailListItems.get(count)
                        .getSettingId()) {
                        mSettingDetailListItems.get(count).setSettingValue(VehicleHmiConstants
                            .ToggleSelection.CHECKED);
                    } else {
                        mSettingDetailListItems.get(count).setSettingValue(VehicleHmiConstants
                            .ToggleSelection.NOT_CHECKED);
                    }
                }
            } else {
                if (mIsDeSelectRadio) {
                    mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(VehicleHmiConstants
                        .ToggleSelection.NOT_CHECKED);
                } else {
                    mSettingDetailListItems.get(VehicleHmiConstants.ZERO_INDEX).setSettingValue(VehicleHmiConstants
                        .ToggleSelection.CHECKED);
                }
            }
            if (localSettingItem.getSettingType() == VsmServiceInterfaceConstants.Kind.LANGUAGE
                || localSettingItem.getSettingType() == VsmServiceInterfaceConstants.Kind.POWER_LEVEL
                || localSettingItem.getSettingType() == VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION) {
                mVehicleSettingsDetailModel.setSettingsListItem(localSettingItem.getSettingType(),
                    localSettingItem.getSettingId());
                mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
            } else if (mVehicleSettingsDetailModel.getActiveSettingsDetailId()
                == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleSettingsDetailPresenter"
                        + "getActiveSettingsDetailId DISPLAY_SET_THEME");
                mVehicleSettingsDetailModel.setSettingsListItem(mVehicleSettingsDetailModel
                    .getActiveSettingsDetailId(), position);
                mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                mVehicleSettingsDetailView.showProgressbar();
            } else if (isThirdLevelSettingDetail(mSettingDetailListItems.get(position).getSettingType())) {
                TraceLog.log("Gen3", "Third level settings-Position:" + position + "settings id:"
                    + mSettingDetailListItems.get(position).getSettingType());
                if (mSettingDetailListItems.get(position).getSettingId()
                    == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                    if (mIsDeSelectRadio) {
                        mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems
                            .get(position).getSettingId(), VehicleHmiConstants.INVALID_INT_VALUE);
                        mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                    } else {
                        if (!Util.getStoredTrailerName(mContext, VehicleHmiConstants.PREFS_KEY_TRAILER).equals("")) {

                            mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems
                                .get(position).getSettingId(), Util.getStoredTrailerNumber(mContext,
                                VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER));
                            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                        }
                    }
                } else {
                    //old
                    mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems
                        .get(position).getSettingType(), position);
                    mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                }
            } else {
                mVehicleSettingsDetailModel.setSettingsListItem(localSettingItem.getSettingId(),
                    VehicleHmiConstants.ToggleSelection.CHECKED);
                mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @return boolean : Language return status
     * @brief Method to check return from set them
     */
    public boolean isReturnFromLanguage() {
        return mIsReturnFromLanguage;
    }

    /**
     * @param isReturnFromLanguage : flag to check written from language
     * @brief Method to check return from set them
     */
    public void setReturnFromLanguage(boolean isReturnFromLanguage) {
        mIsReturnFromLanguage = isReturnFromLanguage;
    }

    /**
     * @param propertyType : Setting Type Id
     * @return boolean : third level setting status
     * @brief Method to check if the setting detail is showing in third level
     */
    private boolean isThirdLevelSettingDetail(int propertyType) {
        TraceLog.entryLog();
        boolean result;
        switch (propertyType) {
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX:

                result = true;
                break;
            default:
                result = false;
                break;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @param position : int mIndex of the List item.
     * @brief Setting shortcut view is clicked
     */
    @Override
    public void onSettingsViewChangedForShortcut(int position) {

        TraceLog.entryLog();
        //Check for the isRestricted state to show restriction popup
        if (mSettingDetailListItems.get(position).getRestrictionStatus()
            == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems.get(position)
                .getSettingId(), mSettingDetailListItems.get(position)
                .getSettingValue());
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI) {
            mVehicleSettingsDetailView.startWifiClientSettings();
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES) {
            mVehicleSettingsDetailView.sendCheckforUpdateIntent();
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER) {
            mVehicleSettingsDetailModel.enableDevSettings();
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE) {
            mVehicleSettingsDetailModel.setSettingsListItem(VsmServiceInterfaceConstants.Kind
                .BRAKES_BRAKE_SERVICE, mSettingDetailListItems.get(position).getSettingValue());
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
            mVehicleSettingsDetailModel.setSettingsListItem(VsmServiceInterfaceConstants.Kind
                .KEY_SENSE, mSettingDetailListItems.get(position).getSettingValue());
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS) {
            mVehicleSettingsDetailView.openInstalledApps();
        } else if (mSettingDetailListItems.get(position).getSettingId()
            != VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE) {
            mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems.get(position)
                .getSettingId(), mSettingDetailListItems.get(position)
                .getSettingValue());
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {

            mVehicleSettingsDetailModel.setSettingsListItem(VsmServiceInterfaceConstants.Kind
                .DELETE_TIRE_SETTINGS, mSettingDetailListItems.get(position).getSettingValue());
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "onSettingsViewChangedForShortcut: Unknown Kind");
        }
        TraceLog.exitLog();

    }


    /**
     * @param settingsListItem : clicked list item
     * @brief setting option  view is clicked
     */
    public void trailerSurroundCameraClicked(SettingsListItem settingsListItem) {
        if (settingsListItem.getSettingId() == VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA) {
            if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                TraceLog.log(Log.INFO, "Details:onListClick", "TRAILER_SURROUND_CAMERA enabled");
                mVehicleSettingsDetailView.loadTrailerSurroundCamera();
            } else {
                TraceLog.log(Log.WARN, "Details:onListClick", "TRAILER_SURROUND_CAMERA diabled");
                mVehicleSettingsDetailModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                    .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);
            }
        }
    }

    /**
     * @param position : position of the list item
     * @brief Method to load the Sub detail list of Setting Items
     */
    @Override
    public void loadSettingsDetailSubList(int position) {

        TraceLog.entryLog();
        if (mSettingDetailListItems.get(position).getRestrictionStatus()
            == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            if (mSettingDetailListItems.get(position)
                .getSettingId() != VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
                mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems.get(position)
                    .getSettingId(), mSettingDetailListItems.get(position)
                    .getSettingValue());
            }
        } else if (mSettingDetailListItems.get(position).getSettingId()
            == SysInterfaceConstant.Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS) {
            mVehicleSettingsDetailModel.setSettingsListItem(mSettingDetailListItems.get(position)
                .getSettingType(), mSettingDetailListItems.get(position)
                .getSettingValue());
        } else {
            int settingId = mSettingDetailListItems.get(position).getSettingId();

            if (settingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE
                || settingId == VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL
                || settingId == VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION
                || settingId == VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL
                || settingId == VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NO_THIRD_LAYER_FETCH_REQUIRED);
            } else {
                int parentId = mSettingDetailListItems.get(position).getSettingType();
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTINGS_SUB_LIST,
                        " settingId : " + settingId + " parentId : " + parentId);
                fetchItemsForThirdLayer(settingId, parentId);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param id    : audio settingId.
     * @param value : settingValue.
     * @brief Method to set value to audio settings.
     */
    @Override
    public void setAudioSettings(int id, int value) {
        mVehicleSettingsDetailModel.setSettingsListItem(id, value);
    }

    /**
     * @param id    : tire settingId.
     * @param value : settingValue.
     * @brief Method to update tire pressure.
     */
    @Override
    public void updateTirePressure(int id, int value) {
        mVehicleSettingsDetailModel.setSettingsListItem(id, value);
    }

    /**
     * @param id : audio settingId.
     * @return updated value.
     * @brief Method to get Audio Setting for respective property.
     */
    @Override
    public int getAudioSettings(int id) {
        return mVehicleSettingsDetailModel.getSettingValue(id);
    }

    /**
     * @brief Method to request volume level.
     */
    public void getAllVolumeLevel() {
        TraceLog.entryLog();
        mVehicleSettingsDetailModel.getAllVolumeLevel();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view to load Second Fragment.
     */
    @Override
    public void updateView() {
        mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants.SettingsViewId
            .VEHICLE_DETAIL_LIST_VIEW);
    }

    /**
     * @brief Method to update view to load Second Fragment.
     */
    public void updateListView() {
        mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants.SettingsViewId
            .VEHICLE_SETTINGS_LIST_VIEW);
    }

    /**
     * @brief Method to notify Distraction status change.
     */
    @Override
    public void onDistractionStatusChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onDistractionStatusChanged");
        int settingsId = mVehicleSettingsDetailModel.getActiveSettingsDetailId();
        if (settingsId >= 0 && mVehicleSettingsDetailView != null) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(settingsId);
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);

            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "settingId is invalid");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onDistractionStatusChangedForReset() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Called onDistractionStatusChangedForReset");
        int settingsId = mVehicleSettingsDetailModel.getActiveSettingsDetailId();
        if (null != mVehicleSettingsDetailView && settingsId >= 0 && settingsId
            == VsmServiceInterfaceConstants.Kind.RESET) {
            mVehicleSettingsDetailView.updateSettingsDetailsHeader(settingsId);
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);
            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "onDistractionStatusChangedForReset-settingId is invalid:" + settingsId);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETTING_ID_DRIVER_DISTRACTION);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to get initial selected item position by tune knob after ING RUN.
     * @return boolean : Initial Item Position
     */
    public static boolean getInitialItemPosition() {
        return sInitialItemPosition;
    }

    /**
     * @brief : method to set initial selected item position by tune knob after ING RUN.
     * @param initialPosition : initial selected item position
     */
    public static void setInitialItemPosition(boolean initialPosition) {
        VehicleSettingsDetailPresenter.sInitialItemPosition = initialPosition;
    }

    /**
     * @brief : This method is used to update settings list.
     */
    @Override
    public void updateSettingsList() {
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            setInitialItemPosition(true);
            loadSettingsDetailList();
        } else if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            setInitialItemPosition(true);
            loadSettingsDetailList();
        } else {
            mLoggerInstance.info(VehicleHmiLogId
                    .VEHICLE_HMI_VEHICLE_SETTINGS_DETAIL_PRESENTER_SCREEN_SIZE, mScreenSize.getData());
        }
    }


    /**
     * @param externalInputKeyValue : reference to ExternalInputKeyValue.
     * @brief Method to notify External Input Key pressed.
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
        int activeView = mVehicleSettingsDetailModel.getActiveViewId();
        Log.d("onExternalInputKeyObserved", "activeView" + activeView);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "key--back onExternalInputKeyObserved externalInputKeyValue : "
                        + externalInputKeyValue + " activeView : " + activeView);
        if (activeView == VehicleHmiConstants.SettingsViewId.BALANCE_FADE
            || activeView == VehicleHmiConstants.SettingsViewId.EQUALIZER
            || activeView == VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME
            || activeView == VehicleHmiConstants.SettingsViewId.SURROUND_SOUND
            || activeView == VehicleHmiConstants.SettingsViewId.LOUDNESS
            || activeView == VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET
            || activeView == VehicleHmiConstants.SettingsViewId.AUTO_PLAY
            || activeView == VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO
            || activeView == VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR
            || activeView == VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT) {
            if (mAudioSettingsView != null) {
                if (externalInputKeyValue == VehicleHmiConstants.BACK_KEY_PRESS) {
                    mAudioSettingsView.onBackKeyPress();
                }
            }
        }

        if (mTirePressureSettingsView != null) {
            mTirePressureSettingsView.onBackKeyPress();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "mTirePressureSettingsView is NULL  ");
        }

        if (mVehicleSettingsDetailView != null) {
            if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER) {
                mVehicleSettingsDetailView.onTuneKnobEnterPressed();
            } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION) {
                mVehicleSettingsDetailView.onTuneKnobRightScroll();
            } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
                mVehicleSettingsDetailView.onTuneKnobLeftScroll();
            } else if (externalInputKeyValue == VehicleHmiConstants.BACK_KEY_PRESS) {
                mVehicleSettingsDetailView.onBackKeyPress();


            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_OBSERVER_EXTERNAL_INPUT_KEY);

                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Enternal input key is invalid");
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "mVehicleSettingsDetailView is NULL  ");
        }

        TraceLog.exitLog();
    }

    /**
     * @param status : Status of the function
     * @brief Method to update implementation Status
     */
    @Override
    public void updateImplementationStatus(Boolean status) {
        mVehicleSettingsDetailView.updateImplementationStatus(status);
    }

    /**
     * @param id    : Property Id.
     * @param value : Updated value.
     * @brief Method to update Audio Settings.
     */
    @Override
    public void notifyAudioSettingsUpdate(int id, int value) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VSDP_NOTIFY_AUDIO_SETTINGS_UPDATE,
                "id: " + id + "value: " + value);
        if (mAudioSettingsView != null) {
            mAudioSettingsView.updateAudioSettingValue(id, value);
        }
    }

    /**
     * @brief Method to update Audio Settings list update.
     */
    @Override
    public void notifyAudioSettingsListUpdate() {
        TraceLog.entryLog();
        int settingsId = VsmServiceInterfaceConstants.Kind.AUDIO;
        if (settingsId >= VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
            mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingsId);
            if (null != mAudioSettingsView) {
                if (mAudioSettingsView instanceof SurroundSoundFragment) {
                    int surroundSoundAvailability = getAudioSettings(
                            VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY);
                    int surroundSoundStatus = surroundSoundAvailability
                            == VsmServiceInterfaceConstants.DEFAULT_INT_VALUE
                            ? VsmServiceInterfaceConstants.SurroundStatus.DISABLED : getAudioSettings(
                            VsmServiceInterfaceConstants.Kind.SURROUND_SOUND);
                    mAudioSettingsView.updateAudioSettingValue(settingsId, surroundSoundStatus);

                } else {
                    TraceLog.log(Log.ERROR, VehicleHmiConstants.TAG,
                            "mAudioSettingsView Fragment is not SurroundSoundFragment");
                }
                mAudioSettingsView.updateBankScroller(mSettingDetailListItems);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_SETTING_DETAIL_INVALID_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Audio Settings list update.
     */
    @Override
    public void notifyAudioSettingsListUpdate(int kind) {
        TraceLog.entryLog();
        int settingsId = mVehicleSettingsDetailModel.getActiveSettingsDetailId();
        int activeViewId = mVehicleSettingsDetailModel.getActiveViewId();
        int pickedPosition;
        int auxAvailStatus = getAudioSettings(VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY);
        int surroundSoundAvailStatus = getAudioSettings(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY);
        TraceLog.log(Log.INFO, "VSDP: ",
                "surroundSoundAvailStatus" + surroundSoundAvailStatus);
        if ((activeViewId >= VsmServiceInterfaceConstants.DEFAULT_INT_VALUE)
                && (activeViewId == VehicleHmiConstants.SettingsViewId.BALANCE_FADE
                || activeViewId == VehicleHmiConstants.SettingsViewId.EQUALIZER
                || activeViewId == VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME
                || activeViewId == VehicleHmiConstants.SettingsViewId.SURROUND_SOUND
                || activeViewId == VehicleHmiConstants.SettingsViewId.LOUDNESS
                || activeViewId == VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET
                || activeViewId == VehicleHmiConstants.SettingsViewId.AUTO_PLAY
                || activeViewId == VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO
                || activeViewId == VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR
                || activeViewId == VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT)) {
            settingsId = VsmServiceInterfaceConstants.Kind.AUDIO;
            mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingsId);
            if (settingsId >= VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
                for (int listIdx = 0; listIdx < mSettingDetailListItems.size(); listIdx++) {
                    if (mSettingDetailListItems.get(listIdx).getSettingId()
                        == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET) {
                        pickedPosition = listIdx;
                        if (auxAvailStatus == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                            mSettingDetailListItems.get(pickedPosition)
                                    .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                            mSettingDetailListItems.get(pickedPosition).setIsEnable(true);
                        } else {
                            mSettingDetailListItems.get(pickedPosition)
                                    .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                            mSettingDetailListItems.get(pickedPosition).setIsEnable(false);
                        }

                        if (mAudioSettingsView != null) {
                            mAudioSettingsView.enableDisableBasedOnAvailability(mSettingDetailListItems);
                        }

                    } else if (mSettingDetailListItems.get(listIdx).getSettingId()
                            == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND) {
                        pickedPosition = listIdx;
                        if (surroundSoundAvailStatus == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                            mSettingDetailListItems.get(pickedPosition)
                                    .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                            mSettingDetailListItems.get(pickedPosition).setIsEnable(true);
                        } else {
                            mSettingDetailListItems.get(pickedPosition)
                                    .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                            mSettingDetailListItems.get(pickedPosition).setIsEnable(false);
                        }

                        if (mAudioSettingsView != null) {
                            mAudioSettingsView.enableDisableBasedOnAvailability(mSettingDetailListItems);
                            mAudioSettingsView.setSurroundSound(true);
                            mAudioSettingsView.loadAudioSettingsView(mSettingDetailListItems);
                        }
                    } else {
                        TraceLog.log(Log.INFO, " notifyAudioSettingsListUpdate", " notifyAudioSettingsListUpdate");

                    }

                }
            }
        } else {
            if (mVehicleSettingsDetailView != null) {
                mSettingDetailListItems = mVehicleSettingsDetailModel
                        .getSettingsDetailList(settingsId);
                if (settingsId >= VsmServiceInterfaceConstants.DEFAULT_INT_VALUE) {
                    for (int listIdx = 0; listIdx < mSettingDetailListItems.size(); listIdx++) {
                        if (mSettingDetailListItems.get(listIdx).getSettingId()
                            == VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET) {
                            pickedPosition = listIdx;
                            if (auxAvailStatus == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                                mSettingDetailListItems.get(pickedPosition)
                                        .setRestrictionStatus(VsmServiceInterfaceConstants
                                            .JudgmentState.NOT_RESTRICTED);
                                mSettingDetailListItems.get(pickedPosition).setIsEnable(true);
                            } else {
                                mSettingDetailListItems.get(pickedPosition)
                                        .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                                mSettingDetailListItems.get(pickedPosition).setIsEnable(false);
                            }
                            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                        } else if (mSettingDetailListItems.get(listIdx).getSettingId()
                                == VsmServiceInterfaceConstants.Kind.SURROUND_SOUND) {
                            pickedPosition = listIdx;
                            if (surroundSoundAvailStatus == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                                mSettingDetailListItems.get(pickedPosition)
                                        .setRestrictionStatus(VsmServiceInterfaceConstants
                                                .JudgmentState.NOT_RESTRICTED);
                                mSettingDetailListItems.get(pickedPosition).setIsEnable(true);
                            } else {
                                mSettingDetailListItems.get(pickedPosition)
                                        .setRestrictionStatus(VsmServiceInterfaceConstants.JudgmentState.RESTRICTED);
                                mSettingDetailListItems.get(pickedPosition).setIsEnable(false);
                            }
                            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
                        } else {
                            TraceLog.log(Log.INFO, " notifyAudioSettingsListUpdate else",
                                    " notifyAudioSettingsListUpdate else");

                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param id    : Property Id.
     * @param value : Updated value.
     * @brief Method to update tire pressure Settings.
     */
    @Override
    public void notifyTirePressurePairingUpdate(int id, int value) {
        if (id == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE && value == VehicleHmiConstants.FIRST_INDEX) {
            loadCurrentTrailerDetails(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        }
        if (mTirePressureSettingsView != null) {
            mTirePressureSettingsView.notifyTirePressurePairingUpdate(id, value);
        }
    }

    /**
     * @param id    : Property id.
     * @param value : Updated value.
     * @brief Method to update OK button
     */
    @Override
    public void notifyDeleteTirePressure(int id, int value) {
        if (id == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES) {
            mData.setmIsReturnFromPopup(true);
            if (null != mVehicleSettingsContainerView) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_YES_BUTTON_POPUP);
                mVehicleSettingsContainerView.deleteTirePressureYesButton();
                loadCurrentTrailerDetails(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_VEHICLE_SETTING_CONTAINER_VIEW_NULL);
            }
        } else if (id == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES) {
            mData.setmIsReturnFromPopup(true);
            if (null != mVehicleSettingsContainerView) {
                TraceLog.log(Log.INFO, "VehicleSettingsDetailsPresenter:", "Yes Button in Setup All Tire:");
                loadCurrentTrailerDetails(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
                mVehicleSettingsContainerView.setupAllTyreDeleteYesButton();
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_VEHICLE_SETTING_CONTAINER_VIEW_NULL);
            }
        } else if (id == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO) {
            mData.setmIsReturnFromPopup(true);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_NO_BUTTON_POPUP);
            loadCurrentTrailerDetails(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        } else if (id == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_DELETE_TIRE_POPUP) {
            mData.setmIsReturnFromPopup(true);
            TraceLog.log(Log.INFO, "VehicleSettingsDetailPresenter:", "Driver distraction on Delete Popup:");
            if (mVehicleSettingsDetailModel.getActiveSettingsDetailId()
                == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                    .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                    mVehicleSettingsContainerView.dismissDialog();
                    setTirePressureListOnDriverDistarction(
                        VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_BUTTON_ID);
        }

    }

    /**
     * @param id    : Property id.
     * @param value : Updated value.
     * @brief : This method is used to notify trailer not configured
     */
    @Override
    public void notifyDeleteTyrePressureConfiguration(int id, int value) {
        if (mVehicleSettingsContainerView != null && value == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TYRE_PRESURE_CONFIG_CHANGE,
                "VSD presenter : notifyDeleteTyrePressureConfiguration");
            //mVehicleSettingsContainerView.notifyDeleteTyrePressureConfiguration();
        }
    }

    /**
     * @param id    : Property id.
     * @param value : Updated value.
     * @brief : This method is used to notify the powwer mode changes
     */
    @Override
    public void notifyPowerModeChangeInTrailer(int id, int value) {
        TraceLog.log(Log.INFO, "VehicleSettingsDetailPresenter:", "power mode has changed: " + id);
        if (mVehicleSettingsDetailView != null
            && id == VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE) {
            mVehicleSettingsContainerView.notifyPowerModeChangeInTrailer();
        }
    }


    /**
     * @param settingsListItem1 : SettingsListItem of the button got selected or deselected.
     * @param settingsListItem2 : SettingsListItem to check if it was previously selected.
     * @param settingsListItem3 : SettingsListItem to check if it was previously selected.
     * @brief Method is to check out of three toggle buttons which one got selected or deselected.
     *     Status will be notified to model by this method.
     */
    public void onSettingListItemChange(SettingsListItem settingsListItem1,
                                        SettingsListItem settingsListItem2,
                                        SettingsListItem settingsListItem3) {
        if (settingsListItem1.getSettingValue() == VehicleHmiConstants.ToggleSelection
            .CHECKED) {
            settingsListItem1.setSettingValue(VehicleHmiConstants.ToggleSelection
                .NOT_CHECKED);
            mVehicleSettingsDetailModel.setSettingsListItem(settingsListItem1.getSettingId(),
                settingsListItem1.getSettingValue());
        } else {
            settingsListItem1.setSettingValue(VehicleHmiConstants.ToggleSelection
                .CHECKED);
            mVehicleSettingsDetailModel.setSettingsListItem(settingsListItem1.getSettingId(),
                settingsListItem1.getSettingValue());

            if (settingsListItem2.getSettingValue() != VehicleHmiConstants.ToggleSelection
                .NOT_CHECKED) {
                settingsListItem2.setSettingValue(VehicleHmiConstants.ToggleSelection
                    .NOT_CHECKED);
                mVehicleSettingsDetailModel.setSettingsListItem(settingsListItem2.getSettingId(),
                    settingsListItem2.getSettingValue());
            }

            if (settingsListItem3.getSettingValue() != VehicleHmiConstants.ToggleSelection
                .NOT_CHECKED) {
                settingsListItem3.setSettingValue(VehicleHmiConstants.ToggleSelection
                    .NOT_CHECKED);
                mVehicleSettingsDetailModel.setSettingsListItem(settingsListItem3.getSettingId(),
                    settingsListItem3.getSettingValue());
            }

        }

    }

    /**
     * @param settingId : reference to settingId.
     * @param parentId  : reference to parentId.
     * @brief Method to fetch items to show in third layer.
     */
    private void fetchItemsForThirdLayer(int settingId, int parentId) {
        TraceLog.entryLog();
        if (null != mVehicleSettingsContainerView) {
            boolean returnFlag = false;
            if (settingId == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                TraceLog.log(Log.INFO, "VehicleSettingsDetailsPresenter:", "SET_UP_ALL_TIRES");
                mVehicleSettingsContainerView.updateSetUpAllTiresView();
                returnFlag = true;
            } else if (settingId == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE) {
                mVehicleSettingsContainerView.loadReplaceSingleTire();
                returnFlag = true;
            } else if (settingId == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE) {
                mVehicleSettingsContainerView.loadSetTargetTirePressure();
                returnFlag = true;
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TPMS_SETTING_ID, settingId);
            }
            if (returnFlag) {
                return;
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TPMS_VEHICLE_SETTING_CONTAINER_VIEW_NULL);
        }


        boolean isAudioSettingsFromProfile = false;
        if (mUtil.getAudioSettingsItems().contains(settingId)) {
            switch (settingId) {
                case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.BALANCE_FADE);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.EQUALIZER:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.EQUALIZER);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.SPEED_ADJUSTED_VOLUME);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.SURROUND_SOUND);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.LOUDNESS:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.LOUDNESS);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.AUX_VOLUME_OFFSET);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.AUTO_PLAY);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.AUTO_ON_RADIO);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.RADIO_OFF_WITH_DOOR);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VOLUME_ADJUSTMENT);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                default:
                    break;
            }
        } else if (mUtil.getSystemLicenseItems().contains(settingId)) {
            switch (settingId) {
                case VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.THIRD_PARTY_LICENSES);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.ENCRYPT_TRUSTED_CREDENTIALS);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                case VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.SYSTEM_WEBVIEW_LICENSES);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;
                default:
                    break;
            }
        } else if (parentId == VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO) {
            switch (settingId) {
                case VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VERSION_BUILD_NUMBER);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;

                case VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VERSION_ANDROID_VERSION);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;

                case VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VERSION_SECURITY_PATCH_LEVEL);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;

                case VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VERSION_KERNEL_VERSION);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;

                case VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL:
                    mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                        .SettingsViewId.VERSION_DEVICE_MODEL);
                    mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
                    break;

                default:
                    break;
            }

        } else if (settingId == VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE) {
            mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants
                .SettingsViewId.ENCRYPT_DEVICE);
            mVehicleSettingsDetailModel.addSettingIdToViewChangeList(settingId);
        } else if (parentId == VsmServiceInterfaceConstants.Kind.NAVIGATION) {
            switch (settingId) {
                case VsmServiceInterfaceConstants.Kind.SHOW:
                    mVehicleSettingsDetailView.loadNavigationShowView();
                    break;

                case VsmServiceInterfaceConstants.Kind.MAPVIEW:
                    mVehicleSettingsDetailView.loadNavigationMapView();
                    break;

                case VsmServiceInterfaceConstants.Kind.ROUTING:
                    mVehicleSettingsDetailView.loadNavigationRoutingView();
                    break;

                case VsmServiceInterfaceConstants.Kind.SOUND:
                    mVehicleSettingsDetailView.loadNavigationSoundsView();
                    break;

                case VsmServiceInterfaceConstants.Kind.GENERAL:
                    mVehicleSettingsDetailView.loadNavigationGeneralView();
                    break;

                default:
                    break;
            }
        } else if (settingId == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
            mVehicleSettingsDetailModel.setSettingsListItem(settingId, parentId);
            mVehicleSettingsDetailView.loadDeviceManagerView();

        } else if (settingId == VsmServiceInterfaceConstants.Kind.MY_PROFILE_MORE_OPTIONS) {
            mVehicleSettingsDetailView.loadMyProfileMoreOptions();
        } else {
            if (parentId == VsmServiceInterfaceConstants.Kind.MY_PROFILE) {
                switch (settingId) {
                    case VsmServiceInterfaceConstants.Kind.LANGUAGE:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_LANGUAGE);
                        break;
                    case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_SET_THEME);
                        break;
                    case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_TIME_FORMAT);
                        break;
                    case VsmServiceInterfaceConstants.Kind.AUDIO:
                        isAudioSettingsFromProfile = true;
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_AUDIO);
                        break;
                    case VsmServiceInterfaceConstants.Kind.UNITS:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_UNITS);
                        break;
                    case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                                VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND);
                        break;
                    case VsmServiceInterfaceConstants.Kind.NAVIGATION:
                        mVehicleSettingsDetailView.updateSettingsDetailsHeader(
                            VsmServiceInterfaceConstants.Kind.MY_PROFILE_NAVIGATION_SETTINGS);
                        break;
                    default:
                        break;
                }
            } else {
                mVehicleSettingsDetailView.updateSettingsDetailsHeader(settingId);
            }
            mVehicleSettingsDetailModel.setSettingData(settingId);
            int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingId);
            if (screenSize == CommonControlConstants
                    .ScreenSize.SEVEN_INCH || screenSize == CommonControlConstants
                    .ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailView.updateTuneKnobSelectedPosition(Util
                        .getPositionOfItemFromList(settingId, mSettingDetailListItems));
            }

            if (null != mVehicleSettingsContainerView) {
                if (isAudioSettingsFromProfile && (screenSize == CommonControlConstants
                    .ScreenSize.EIGHT_POINT_FOUR || screenSize == CommonControlConstants
                    .ScreenSize.TEN_POINT_ONE || screenSize == CommonControlConstants
                    .ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
                    mVehicleSettingsContainerView.updateListDetailsForThirdLayer();
                    mVehicleSettingsContainerView
                        .updateAudioSettingsView(VehicleHmiConstants.VALUE_INVALID);
                } else {
                    if (settingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE) {
                        //RadioA4 signal
                        VsmServiceInterfaceManager.getInstance()
                            .setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                                VsmServiceInterfaceManager.getInstance()
                                    .getStatus(VsmServiceInterfaceConstants
                                        .Kind.TRAILER_SETTING_CURRENT_TRAILER));
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SETTING_CURRENT_TRAILER,
                                " parentId : " + parentId + " settingId : " + settingId);
                        mVehicleSettingsDetailView.updateListDetailsForTrailer(mSettingDetailListItems);
                    } else {
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRAILER_SETTING_CURRENT_TRAILER_ELSE,
                                " parentId : " + parentId + " settingId : " + settingId);
                        mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
                    }
                    mVehicleSettingsContainerView.updateListDetailsForThirdLayer();
                }

            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_CONTAINER_VIEW,
                        " parentId : " + parentId + " settingId : " + settingId);
                mVehicleSettingsDetailView.updateListDetails(mSettingDetailListItems);
            }
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mVehicleSettingsDetailView.hideViewPagerTab(false);
            }
        }

        boolean visibility = true;
        if ((mSettingDetailListItems.size() <= VehicleHmiConstants.CURRENT_SETTING_DETAIL_VERTICAL_SPAN)
            && (mScreenSize.getData() != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH)) {
            visibility = false;
        }

        mVehicleSettingsDetailView.showScrollButton(visibility);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update driver distraction status
     */
    public void updateDriverDistractionStatus() {
        mVehicleSettingsDetailModel.updateDriverDistractionStatus();
    }

    /**
     * @brief Method to update Settings Container Bank Scroller
     */
    public void updateSettingsContainerBankScroller() {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SETTING_BANKSCROLLER,
                "updateSettingsContainerBankScroller ");
        if (null != mVehicleSettingsContainerView) {
            mVehicleSettingsContainerView.showSettingsBankScroll();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTING_CONTAINER_VIEW_NULL);
        }
    }

    /**
     * @brief : Method to update text header when Language is changed.
     */
    public void onLanguageChanged() {
        TraceLog.entryLog();
        mVehicleSettingsDetailView.updateSettingsDetailsHeader(mVehicleSettingsDetailModel
                .getActiveSettingsDetailId());
        TraceLog.exitLog();
    }

    /**
     * @brief : Method to update the list when Language is changed.
     */
    public void onRefreshLanguageList() {
        TraceLog.entryLog();
        mIsReturnFromLanguage = false;
        int settingsId = mVehicleSettingsDetailModel.getActiveSettingsDetailId();
        if (settingsId > 0) {
            mSettingDetailListItems = mVehicleSettingsDetailModel
                .getSettingsDetailList(settingsId);
            mIsReturnFromLanguage = true;
            mVehicleSettingsDetailView.updateChangedSettingsDetails(mSettingDetailListItems);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ON_REFRESH_LANGUAGE_LIST_NOT_LANGUAGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get license data.
     */
    public void loadLicenseData(Context context) {
        mVehicleSettingsDetailModel.loadLicenseData(context);
    }

    /**
     * @param id    : property kind.
     * @param value : property value.
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void updateSettingView(int id, String value) {
        mLicenseSettingView.updateSettingView(id, value);
    }

    /**
     * @brief Method to update view to load Second Fragment.
     */
    @Override
    public void updateDetailView() {
        ArrayList<Integer> viewChangeIdList = mVehicleSettingsDetailModel.getViewChangeList();
        if (viewChangeIdList.contains(VsmServiceInterfaceConstants
            .Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM)) {
            viewChangeIdList.removeAll(Arrays.asList(VsmServiceInterfaceConstants
                .Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM));
        }
        mVehicleSettingsDetailModel.updateSettingsDetialSettingId(VsmServiceInterfaceConstants
            .Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS);
        mVehicleSettingsDetailModel.updateSettingsView(VehicleHmiConstants.SettingsViewId
            .VEHICLE_DETAIL_LIST_VIEW);
    }

    /**
     * @param count : integer type
     * @brief Method to count Developer Option count.
     */
    @Override
    public void onDeveloperOptionTap(int count) {
        mVehicleSettingsDetailView.onDeveloperOptionTap(count);
    }

    /**
     * @brief Method to check Developer Option enabled.
     */
    @Override
    public void onDeveloperOptionEnabled() {
        mVehicleSettingsDetailView.onDeveloperOptionEnabled();

    }

    /**
     * @brief Method to check Developer Option is already enabled.
     */
    @Override
    public void onDeveloperOptionAlreadyEnabled() {
        mVehicleSettingsDetailView.onDeveloperOptionAlreadyEnabled();
    }

    /**
     * @brief Method to check SAM disabled.
     */
    @Override
    public void onSamDisabled() {
        mVehicleSettingsDetailView.onSamDisabled();
    }

    /**
     * @param parentId Parent Id
     * @brief Audio Settings changed
     */
    @Override
    public void audioSettingsChanged(int parentId) {
        mVehicleSettingsDetailModel.updateSettingsView(parentId);
    }

    /**
     * @brief Method to get Fade Status Value.
     */
    @Override
    public int getFadeStatusValue() {
        return mVehicleSettingsDetailModel.getFadeStatusValue();
    }

    /**
     * @brief Method to show popup on info click.
     */
    @Override
    public void onInfoSelection(int settingId, int settingValue) {
        TraceLog.entryLog();
        mVehicleSettingsDetailModel.showInfoPopup(settingId, settingValue);

    }

    @Override
    public int getVehicleModel() {
        TraceLog.entryLog();
        return mVehicleSettingsDetailModel.getVehicleModel();
    }

    /**
     * @brief This check SystemSettingServiceInterface Availability.
     */
    public boolean isSystemSettingServiceInterfaceAvailable() {
        return mVehicleSettingsDetailModel.isSystemSettingServiceInterfaceAvailable();
    }

    /**
     * @brief This method is to get trailer length value.
     */
    @Override
    public int getTrailerLengthValue() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTINGS_MODEL_TRAILER_LENGTH_VALUE,
             mVehicleSettingsDetailModel.getTrailerLengthValue());
        return mVehicleSettingsDetailModel.getTrailerLengthValue();
    }

    /**
     * @brief This method is to get trailer width value.
     */
    @Override
    public int getTrailerWidthValue() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTINGS_MODEL_TRAILER_WIDTH_VALUE,
             mVehicleSettingsDetailModel.getTrailerWidthValue());
        return mVehicleSettingsDetailModel.getTrailerWidthValue();
    }

    /**
     * @brief This method is to get camera height value.
     */
    @Override
    public int getTrailerCameraHeightValue() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTINGS_MODEL_TRAILER_CAMERA_HEIGHT_VALUE,
             mVehicleSettingsDetailModel.getTrailerCameraHeightValue());
        return mVehicleSettingsDetailModel.getTrailerCameraHeightValue();
    }

    /**
     * @brief This method is to get trailer type value.
     */
    @Override
    public int getTrailerTypeValue() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTINGS_MODEL_TRAILER_TYPE_VALUE,
             mVehicleSettingsDetailModel.getTrailerTypeValue());
        return mVehicleSettingsDetailModel.getTrailerTypeValue();
    }

    /**
     * @brief Method to get status of auto on driver status.
     */
    @Override
    public int getAutoOnDriverComfort() {
        TraceLog.entryLog();
        return mVehicleSettingsDetailModel.getAutoOnDriverComfort();
    }

    /**
     * @brief Reset to main settings list
     */
    public void resetToMain() {
        if (null != mVehicleSettingsDetailModel.getViewChangeList()) {
            mVehicleSettingsDetailModel.getViewChangeList().clear();
        }
        VehicleSettingsModel vehicleSettingsModel = new VehicleSettingsModel();
        vehicleSettingsModel.resetToMain();
    }

    /**
     * @return : int - View list count
     * @brief : Tp get view list count
     */
    public int getSettingsViewListCount() {
        int viewListCount = 0;
        if (null != mVehicleSettingsDetailModel.getViewChangeList()) {
            viewListCount = mVehicleSettingsDetailModel.getViewChangeList().size();
        }
        return viewListCount;
    }

    /**
     * @brief : Remove last seened view
     */
    public void removeLastView(int totalCount) {
        ArrayList<Integer> viewChangeIdList = mVehicleSettingsDetailModel.getViewChangeList();
        if (!viewChangeIdList.isEmpty()) {
            for (int index = 0; index < totalCount; index++) {
                if (!viewChangeIdList.isEmpty()) {
                    viewChangeIdList.remove(viewChangeIdList.size() - VehicleHmiConstants.FIRST_INDEX);
                }
            }
        }
    }

    /**
     * @return Index value of bankscroller
     * @brief Method to get Settings Container Bank Scroller
     */
    public int getSettingsSelectedIndex() {
        int index = VehicleHmiConstants.INVALID_INT_VALUE;
        if (null != mVehicleSettingsContainerView) {
            index = mVehicleSettingsContainerView.getBankScrollSelectedIndex();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SETTING_CONTAINER_VIEW_NULL);
        }
        return index;
    }


    /**
     * @brief : This method is used to set the trailer tyre pressure list when driver distraction occurs.
     */
    public void setTirePressureListOnDriverDistarction(int settingId) {
        TraceLog.entryLog();
        mIsOpenFromDeleteTireSettings = true;
        mVehicleSettingsDetailModel.setSettingData(settingId);
        if (settingId >= 0) {
            if (mVehicleSettingsDetailView != null) {
                mVehicleSettingsDetailView.updateSettingsDetailsHeader(settingId);
                mSettingDetailListItems = mVehicleSettingsDetailModel
                    .getSettingsDetailList(settingId);
                TraceLog.log(Log.INFO, "VehicleSettingsDetailsPresenter:",
                    "getSettingsDetailList " + settingId);
                mVehicleSettingsDetailView.updateSettingsDetailList(mSettingDetailListItems);
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GET_SETTING_DETAIL_VIEW_NULL);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOAD_PROFILE_DETAIL_INVALID_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief : Mthod to show driver distraction popup
     */
    public void showDriverDistractionPopup() {
        mVehicleSettingsDetailModel.showDriverDistractionPopup();
    }

    /**
     * @brief Method to get working conditions
     */
    public int getworkingConditions() {
        return mVehicleSettingsDetailModel.getWorkingConditionsfromService();
    }

    /**
     * @return status : boolean type
     * @brief Method to check whether Settings opened from User Profile.
     */
    @Override
    public boolean isOpenFromUserProfile() {
        return mIsOpenFromUserProfile;
    }


    /**
     * @return int : return the status of restriction
     * @brief Method to set the brand config.
     */
    @Override
    public int getJudgmentState() {
        return mVehicleSettingsDetailModel.getJudgmentState();
    }

    /**
     * @return int  : return the status of judgement type
     * @brief Method to set the brand config.
     */
    @Override
    public int getJudgmentType() {
        return mVehicleSettingsDetailModel.getJudgmentType();
    }

    /**
     * @param kind  : kind
     * @param value : value
     * @brief Interface to update show the popoup related to DDC
     */
    @Override
    public void showDdcPopup(int kind, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SHOW_IGN_OFF_POPUP_VSLM);
        mVehicleSettingsDetailModel.showDdcPopup(kind, value);
        TraceLog.exitLog();
    }


    /**
     * @return int : settings id.
     * @brief Method to get active Settings id.
     */
    @Override
    public int getActiveSettingsDetailId() {
        return mVehicleSettingsDetailModel.getActiveSettingsDetailId();
    }

    /**
     * @brief Method to get Surround Camera Setting for respective property.
     * @param settingsId : surround camera setting id.
     * @return updated value.
     */
    @Override
    public int getTrailerSurroundCameraData(int settingsId) {
        return mVehicleSettingsDetailModel.getSettingValue(settingsId);
    }

    /**
     * @brief Method to set back button pressed.
     */
    public void setBackButtonPressed() {
        TraceLog.entryLog();
        if (mData.getSelectedPositions() != null && !mData.getSelectedPositions().isEmpty()
                && mData.getmPickedPositions() != null
                && !mData.getmPickedPositions().isEmpty()) {

            int index = mData.getSelectedPositions().size() - 1;
            mData.removeSelectedPositions(index);

            int lastPosition = mData.getmPickedPositions().size() - 1;
            mData.removemPickedPositions(lastPosition);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "setBackButtonPressed else");
        }
        TraceLog.exitLog();
    }
}
