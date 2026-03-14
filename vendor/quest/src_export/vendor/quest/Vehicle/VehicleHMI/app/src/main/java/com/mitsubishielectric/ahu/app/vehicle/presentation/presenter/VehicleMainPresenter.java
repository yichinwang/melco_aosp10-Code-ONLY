/**
 * @file      VehicleMainPresenter.java
 * @brief     VehicleMainPresenter class act as a interface between VehicleMainFragment and
 *            VehicleMainModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.FcaAppInfo;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IVehicleMainView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleMainPresenter class act as a interface between VehicleMainFragment and
 *        VehicleMainModel.
 */
public class VehicleMainPresenter implements IVehicleMainPresenter {

    /**
     * Instance of VehicleMainView interface.
     */
    private IVehicleMainView mVehicleMainView;

    /**
     * Instance of VehicleMainModel class.
     */
    private VehicleMainModel mVehicleMainModel;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Constructor of VehicleMainPresenter
     * @param vehicleMainView : instance of VehicleMainFragment
     */
    public VehicleMainPresenter(IVehicleMainView vehicleMainView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleMainView = vehicleMainView;
        mVehicleMainModel = new VehicleMainModel();
        mVehicleMainModel.addVehicleMainPresenter(this);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load list of tabs.
     */
    @Override
    public void loadAvailableTabs() {
        TraceLog.entryLog();
        Log.d("HMI_APP", "loadAvailableTabs");
        ArrayList<Integer> tabList = mVehicleMainModel.getAvailableTabList();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "tab list:" + tabList);
        if (tabList != null) {
            mVehicleMainView.updateTabs(tabList);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Model has returned null tab list.");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_TAB_LIST_FROM_MODEL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load list of control tabs.
     */
    public void loadAvailableControlTabs() {
        TraceLog.entryLog();
        Log.d("HMI_APP", "loadAvailableControlTabs");
        mVehicleMainView.updateControlTabs();
        TraceLog.exitLog();
    }


    /**
     * @brief request for binding vehicle service
     * @param context : Context type
     */
    @Override
    public void initialize(Context context) {
        mVehicleMainModel.initializeService(context);
    }

    /**
     * @brief request for binding ExternalInputKey
     * @param context : Context type
     */
    @Override
    public void initializeTuneknob(Context context) {
        mVehicleMainModel.initializeServiceTuneKnob(context);
    }

    /**
     * @brief Method to un subscribe external key press.
     */
    @Override
    public void unSubscribeExternalKeyPress() {
        mVehicleMainModel.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to get the status of last mode.
     * @return int.
     */
    @Override
    public int getLastModeStatus() {
        return  mVehicleMainModel.getLastModeStatus();
    }

    /**
     * @brief Method to update the last mode position.
     * @param position position value.
     */
    @Override
    public void updateLastMode(int position) {
        mVehicleMainModel.updateLastMode(position);
    }

    /**
     * @brief This method is called when setting tab is selected.
     */
    @Override
    public void settingTabSelected() {
        TraceLog.entryLog();
        mVehicleMainModel.settingTabSelected();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to get Ign Status.
     * @return Integer.
     */
    @Override
    public int getIgnStatus() {
        TraceLog.entryLog();
        int workingCondition = mVehicleMainModel.getIgnStatus();
        TraceLog.exitLog();
        return workingCondition;
    }

    /**
     * @brief Method to check VehicleHmi status.
     * @return VehicleHmiStatus : boolean type
     */
    @Override
    public boolean isVehicleHmiOpen() {
        return mVehicleMainView.isVehicleHmiOpen();
    }

    /**
     * @brief Method to update the Selected tab.
     * @param tabId selected tab Id.
     */
    @Override
    public void updateSelectedPage(int tabId) {
        TraceLog.entryLog();
        mVehicleMainModel.updateSelectedPage(tabId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request for unbinding vehicle service.
     */
    public void stopInitialize() {
        mVehicleMainModel.stopInitializeService();
    }

    /**
     * @brief Interface to hide popup related to Ign Off Status
     */
    @Override
    public void hideIgnOffPopup() {
        TraceLog.entryLog();
        mVehicleMainModel.hideIgnOffPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mVehicleMainModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mVehicleMainModel.stopObserving();
    }

    /**
     * @brief Method to switch between trip and setting tab.
     * @param tabId selected tab Id.
     */
    @Override
    public void switchTab(int tabId) {
        mVehicleMainView.switchTab(tabId);
    }

    /**
     * @brief Enable trip tab based on the Status
     * @param status : boolean type
     */
    @Override
    public void tripEnableStatus(boolean status) {
        TraceLog.entryLog();
        mVehicleMainView.tripEnableStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Rear Camera Opened Status
     * @param status : boolean type
     */
    @Override
    public void rearCameraOpened(boolean status) {
        TraceLog.entryLog();
        mVehicleMainView.rearCameraOpened(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get EV tab availability
     * @return FcaAppInfo list : Fca app information
     */
    @Override
    public ArrayList<FcaAppInfo> getFcaTabAvailability() {
        return mVehicleMainModel.getFcaTabAvailability();
    }

    @Override
    public void setTabNo(int tabNo) {
        TraceLog.entryLog();
        mVehicleMainModel.setTabNo(tabNo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set language change status
     * @param languageChange : status of language changes.
     */
    @Override
    public void setLanguageChange(boolean languageChange) {
        mVehicleMainModel.setLanguageChange(languageChange);
    }

    /**
     * @brief : This method is used to close the ignition popup.
     */
    @Override
    public void closeIgnPopup() {
        TraceLog.entryLog();
        if (null != mVehicleMainView) {
            mVehicleMainView.closeIgnPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to show ignition pop up after module switch.
     */
    @Override
    public void moduleSwitchPopUp() {
        mVehicleMainModel.showModuleSwitchPopup();
    }

    /**
     * @brief Get available tabs
     * @return List - Tablist
     */
    public List<Integer> getAvailableTabList() {
        ArrayList<Integer> tabList = mVehicleMainModel.getAvailableTabList();
        return  tabList;
    }

    /**
     * @brief Method to get vehicle model.
     * @return int : Returns vehicle model.
     */
    @Override
    public int getVehicleModel() {
        return mVehicleMainModel.getVehicleModel();
    }

    /**
     * @brief Method to show cancelable Ignition Off popup
     */
    @Override
    public void showCancelableIgnOffPopup() {
        mVehicleMainModel.showCancelableIgnOffPopup();
    }
}
