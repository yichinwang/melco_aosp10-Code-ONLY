/**
 * @file VehicleSettingsModel.java
 * @brief VehicleSettingsModel class provides data to replace the view accordingly between
 * VehicleSettingsListFragment and VehicleSettingsDetailFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleSettingsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;


/**
 * @brief VehicleSettingsModel class provides data to replace the view accordingly between
 *        VehicleSettingsListFragment and VehicleSettingsDetailFragment.
 */
public class VehicleSettingsModel implements IVehicleSettingsPropertyObserver,
        IVehicleSettingsModel {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of SystemSettingsInterfaceManager
     */
    private SystemSettingsInterfaceManager mSystemServiceInterfaceManager
            = SystemSettingsInterfaceManager.getInstance();

    /**
     * Instance of Vehicle property pool.
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Vehicle property denoting Settings view.
     */
    private VehicleSettingsProperty mSettingsView;

    /**
     * Vehicle property denoting Setting Screen Display status.
     */
    private VehicleSettingsProperty mSettingScreen;

    /**
     * Instance of Vehicle Settings Model notify interface.
     */
    private IVehicleSettingsModelNotify mVehicleSettingsPresenter = null;

    /**
     * @brief Constructor of VehicleSettingsModel class.
     */
    public VehicleSettingsModel() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleSettingsPropertyPool = VehicleSettingsPropertyPool.getInstance();

        //Get all observable properties for Vehicle Settings View.
        if (mVehicleSettingsPropertyPool != null) {
            mSettingsView = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
            mSettingScreen = mVehicleSettingsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.VEHICLE_SETTING_DISPLAY);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IVehicleSettingsModelNotify.
     */
    public void addPresenterListener(IVehicleSettingsModelNotify presenterListener) {
        TraceLog.entryLog();

        mVehicleSettingsPresenter = presenterListener;

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mSettingsView.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mSettingsView.unRegisterObserver(this);
    }

    /**
     * @brief Method to get active Settings view id.
     * @param clearList : clear list status.
     * @return int : Settings ID.
     */
    @Override
    public int getActiveSettingsView(boolean clearList) {
        if (clearList) {
            ArrayList<Integer> changeList = mVehicleSettingsPropertyPool.getViewChangeIdList();
            if (changeList.size() >= VehicleHmiConstants.INCREMENT_VALUE
                    && changeList.get(changeList.size() - VehicleHmiConstants.INCREMENT_VALUE)
                    != VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                    && changeList.get(changeList.size() - VehicleHmiConstants.INCREMENT_VALUE)
                    != VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                mVehicleSettingsPropertyPool.getViewChangeIdList().clear();
            }
        }
        return mSettingsView.getData();
    }

    @Override
    public void initializeSettings(Context context) {
        TraceLog.entryLog();
        onSystemSettingServiceConnected();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be invoked when Vsm Service is connected.
     */
    @Override
    public void onSystemSettingServiceConnected() {
        TraceLog.entryLog();
        mVehicleSettingsPresenter.onSystemSettingServiceConnected();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset to main list.
     */
    @Override
    public void resetToMain() {
        mSettingsView.setData(VehicleHmiConstants
                .SettingsPropertyId.VEHICLE_SETTINGS_VIEW);
    }

    /**
     * @brief Method to update setting view display status
     * @param status : Display status.
     */
    @Override
    public void changeSettingDisplayStatus(int status) {
        TraceLog.entryLog();
        mSettingScreen.setData(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify setting property changed.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    @Override
    public void notifySettingsPropertyChange(int propertyType, int data) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_SETTINGS_PROPERTY_CHANGED_VSM,
                new Integer[]{propertyType, data});
        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                "VehicleSettingsModel notifySettingsPropertyChange : " + "propertyType:"
                        + propertyType + "data" + data);
        TraceLog.entryLog();
        if (propertyType == mSettingsView.getPropertyType() && (data == VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW || data == VehicleHmiConstants
                .SettingsViewId.VEHICLE_DETAIL_LIST_VIEW || data == VehicleHmiConstants
                .SettingsViewId.EQUALIZER || data == VehicleHmiConstants
                .SettingsViewId.BALANCE_FADE || data == VehicleHmiConstants
                .SettingsViewId.SPEED_ADJUSTED_VOLUME || data == VehicleHmiConstants
                .SettingsViewId.SURROUND_SOUND || data == VehicleHmiConstants
                .SettingsViewId.LOUDNESS || data == VehicleHmiConstants
                .SettingsViewId.AUX_VOLUME_OFFSET || data == VehicleHmiConstants
                .SettingsViewId.AUTO_PLAY || data == VehicleHmiConstants
                .SettingsViewId.AUTO_ON_RADIO || data == VehicleHmiConstants
                .SettingsViewId.RADIO_OFF_WITH_DOOR || data == VehicleHmiConstants
                .SettingsViewId.VOLUME_ADJUSTMENT || data == VehicleHmiConstants
                .SettingsViewId.VEHICLE_DETAIL_SELECTION_LIST_VIEW || data == VehicleHmiConstants
                .SettingsViewId.VERSION_BUILD_NUMBER || data == VehicleHmiConstants
                .SettingsViewId.VERSION_ANDROID_VERSION || data == VehicleHmiConstants
                .SettingsViewId.VERSION_SECURITY_PATCH_LEVEL || data == VehicleHmiConstants
                .SettingsViewId.VERSION_KERNEL_VERSION || data == VehicleHmiConstants
                .SettingsViewId.VERSION_DEVICE_MODEL || data == VehicleHmiConstants
                .SettingsViewId.THIRD_PARTY_LICENSES || data == VehicleHmiConstants
                .SettingsViewId.ENCRYPT_TRUSTED_CREDENTIALS || data == VehicleHmiConstants
                .SettingsViewId.ENCRYPT_DEVICE || data == VehicleHmiConstants.SettingsViewId
                .AUDIO_SETTINGS || data == VehicleHmiConstants
                .SettingsViewId.SYSTEM_WEBVIEW_LICENSES)) {

            mVehicleSettingsPresenter.onViewChanged(data);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_PROPERTY_TYPE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop initializing System service
     * @param context : instance of Context
     */
    public void stopInitializeSettingsService(Context context) {
        mSystemServiceInterfaceManager.unbindService(context);
    }
}
