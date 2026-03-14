/**
 * @file VehicleSettingsPresenter.java
 * @brief VehicleSettingsPresenter class act as a interface between VehicleSettingsFragment
 * and VehicleSettingsModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */


package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.IVehicleSettingsModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief VehicleSettingsPresenter class act as a interface between VehicleSettingsFragment and
 *        VehicleSettingsModel.
 */
public class VehicleSettingsPresenter implements IVehicleSettingsPresenter,
        IVehicleSettingsModelNotify {

    /**
     * Instance of VehicleSettingsView interface.
     */
    private IVehicleSettingsView mVehicleSettingsView;

    /**
     * Instance of VehicleSettingsModel class.
     */
    private VehicleSettingsModel mVehicleSettingsModel;

    private Data mData = Data.getInstance();

    /**
     * @brief Constructor of VehicleSettingsPresenter.
     * @param vehicleSettingsView : Instance of IVehicleSettingsContainerView.
     */
    public VehicleSettingsPresenter(IVehicleSettingsView vehicleSettingsView) {
        TraceLog.entryLog();

        mVehicleSettingsView = vehicleSettingsView;
        mVehicleSettingsModel = new VehicleSettingsModel();
        addPresenterListener();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to add presenter listener.
     */
    private void addPresenterListener() {
        TraceLog.entryLog();
        mVehicleSettingsModel.addPresenterListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load setting list view.
     */
    @Override
    public void loadSettingsListView() {
        TraceLog.entryLog();
        if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId.SETTING_MAIN_LIST) {
            resetToMainList();
            mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        }

        if (Data.getInstance().getmIsClockSettingsSelected()) {
            int size = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "VSP updateSettingsDetailsViewForIntent loadSettingsListView 1");
                mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                                .SettingDetailExtra.CLOCK_AND_DATE_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            } else {
                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants
                                .SettingDetailExtra.CLOCK_AND_DATE_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                .SETTING_MY_PROFILE_DETAIL_PAGE) {
            int size = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

                mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                                .SettingDetailExtra.MY_PROFILE_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            } else {

                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants
                                .SettingDetailExtra.MY_PROFILE_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }
            mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                .SETTING_NOTIFICATION_PAGE) {
            int size = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

                mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                                .SettingDetailExtra.NOTIFICATION_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            } else {

                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants
                                .SettingDetailExtra.NOTIFICATION_SETTING,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }
            mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        } else {
            int activeView = mVehicleSettingsModel.getActiveSettingsView(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "loadSettingsListView "
                    + "activeView : " + activeView);
            if (activeView == VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW) {
                mVehicleSettingsView.updateSettingsListView();
            } else if (activeView == VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW) {
                int size = VehicleTripPropertyPool.getInstance().getObservable(
                        VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
                if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

                    mVehicleSettingsView.updateSettingsListView();
                } else {
                    mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants.DEFAULT_INT_VALUE,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "onSettingsViewChangedForShortcut: Unknown Kindt");
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load detail setting list view.
     */
    @Override
    public void loadDateSettingsView() {
        TraceLog.entryLog();
        int size = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "VSP updateSettingsDetailsViewForIntent loadDateSettingsView 2");
            mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                            .SettingDetailExtra.CLOCK_AND_DATE_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {
            mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants
                            .SettingDetailExtra.CLOCK_AND_DATE_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load My Profile setting detail view.
     */
    @Override
    public void loadMyProfileSettingView() {
        TraceLog.entryLog();
        int size = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

            mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                            .SettingDetailExtra.MY_PROFILE_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {

            mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants.SettingDetailExtra.MY_PROFILE_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load My Profile setting detail view.
     */
    @Override
    public void loadNotificationSettingView() {
        TraceLog.entryLog();
        int size = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || size ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {

            mVehicleSettingsView.updateSettingsDetailsViewForIntent(VehicleHmiConstants
                            .SettingDetailExtra.NOTIFICATION_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        } else {

            mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants.SettingDetailExtra.NOTIFICATION_SETTING,
                    VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update setting view display status
     * @param status : Display status.
     */
    @Override
    public void updateSettingDisplayStatus(int status) {
        TraceLog.entryLog();
        mVehicleSettingsModel.changeSettingDisplayStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for initializing Settings functionality.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mVehicleSettingsModel.initializeSettings(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call to startObserver observing the property change.
     */
    @Override
    public void startObserver() {
        mVehicleSettingsModel.startObserving();
    }

    /**
     * @brief Method to call to stopObserver observing the property change.
     */
    @Override
    public void stopObserver() {
        mVehicleSettingsModel.stopObserving();
    }

    /**
     * @brief Method to call to update to main-list.
     */
    @Override
    public void resetToMainList() {
        mVehicleSettingsModel.resetToMain();
    }

    /**
     * @brief Method to call when Settings view is changed.
     * @param id : View Id.
     */
    @Override
    public void onViewChanged(int id) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onViewChanged : " + id);
        if (id == VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW) {
            mVehicleSettingsView.updateSettingsListView();
        } else if (id == VehicleHmiConstants.SettingsViewId.AUDIO_SETTINGS) {
            int size = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (size == CommonControlConstants
                    .ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsView.updateAudioSettingsView();
            } else if (size == CommonControlConstants
                    .ScreenSize.EIGHT_POINT_FOUR || size == CommonControlConstants
                    .ScreenSize.TEN_POINT_ONE || size == CommonControlConstants
                    .ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mVehicleSettingsView.updateSettingsContainerView(VehicleHmiConstants
                                .DEFAULT_INT_VALUE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            } else {
                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants
                        .DEFAULT_INT_VALUE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }

        } else if (id == VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "ismIsFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
            if (mData.ismIsFromSettingsContainer()) {
                mVehicleSettingsView.updateSettingsContainerView(VehicleHmiConstants.DEFAULT_INT_VALUE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            } else {
                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants.DEFAULT_INT_VALUE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            }
        } else if (id == VehicleHmiConstants.SettingsViewId.BALANCE_FADE) {
            mVehicleSettingsView.updateBalanceFadeView();
        } else if (id == VehicleHmiConstants.SettingsViewId.EQUALIZER) {
            mVehicleSettingsView.updateEqualizerView();
        } else if (id == VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME) {
            mVehicleSettingsView.updateSpeedAdjustedVolumeView();
        } else if (id == VehicleHmiConstants.SettingsViewId.SURROUND_SOUND) {
            mVehicleSettingsView.updateSurroundSoundView();
        } else if (id == VehicleHmiConstants.SettingsViewId.LOUDNESS) {
            mVehicleSettingsView.updateLoudnessView();
        } else if (id == VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET) {
            mVehicleSettingsView.updateAuxVolumeOffsetView();
        } else if (id == VehicleHmiConstants.SettingsViewId.AUTO_PLAY) {
            mVehicleSettingsView.updateAutoPlayView();
        } else if (id == VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO) {
            mVehicleSettingsView.updateAutoOnRadioView();
        } else if (id == VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR) {
            mVehicleSettingsView.updateRadioOffWithDoorView();
        } else if (id == VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT) {
            mVehicleSettingsView.updateVolumeAdjustmentView();
        } else if (id == VehicleHmiConstants.SettingsViewId.THIRD_PARTY_LICENSES) {
            mVehicleSettingsView.updateThirdPartyLicenseView();
        } else if (id == VehicleHmiConstants.SettingsViewId.ENCRYPT_TRUSTED_CREDENTIALS) {
            mVehicleSettingsView.updateTrustedCredentialsView();
        } else if (id == VehicleHmiConstants.SettingsViewId.SYSTEM_WEBVIEW_LICENSES) {
            mVehicleSettingsView.updateSystemWebViewLicenseView();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onViewChanged: Unknown ViewId");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify presenter the Vsm Service is Connected.
     */
    @Override
    public void onSystemSettingServiceConnected() {
        TraceLog.entryLog();
        loadSettingsListView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop initializing Settings functionality.
     * @param context : instance of Context.
     */
    public void stopInitializeSettings(Context context) {
        mVehicleSettingsModel.stopInitializeSettingsService(context);
    }

    /**
     * @brief Method to load previous setting list view.
     */
    @Override
    public void updateToPreviousMode() {
        int activeView = mVehicleSettingsModel.getActiveSettingsView(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);

        if (activeView == VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW) {
            mVehicleSettingsView.updateSettingsListView();
        } else if (activeView == VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW) {
            int size = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || size == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mVehicleSettingsView.updateSettingsListView();
            } else {
                mVehicleSettingsView.updateSettingsDetailsView(VehicleHmiConstants.DEFAULT_INT_VALUE,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateToPreviousMode: Unknown ViewId");
        }
    }
}
