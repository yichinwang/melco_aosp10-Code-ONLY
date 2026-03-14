/**
 * @file       VehicleFcaContainerModel.java
 * @brief      VehicleFcaContainerModel is the model class of VehicleFcaContainerFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.fcaapp;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp.IVehicleFcaContainerPresenter;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief VehicleFcaContainerModel is the model class of VehicleFcaContainerFragment.
 */
public class VehicleFcaContainerModel implements IVehicleFcaContainerModel {

    /**
     * Member variable to hold the instance of IVehicleFcaContainerPresenter
     */
    private IVehicleFcaContainerPresenter mVehicleFcaContainerPresenter;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of SystemSettingsInterfaceManager
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager
            = SystemSettingsInterfaceManager.getInstance();

    /**
     * @brief Parameterized Constructor
     * @param vehicleFcaContainerPresenter : Instance of IVehicleFcaContainerPresenter
     */
    public VehicleFcaContainerModel(IVehicleFcaContainerPresenter vehicleFcaContainerPresenter) {
        mVehicleFcaContainerPresenter = vehicleFcaContainerPresenter;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to open Second party app
     * @param packageNo : Package No
     */
    @Override
    public void openSecondPartyApp(int packageNo) {
        TraceLog.entryLog();
        mSystemSettingsInterfaceManager.setStatus(SysInterfaceConstant.Kind.SECOND_APP_POPUP_STATUS,
                packageNo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Package list
     * @return ArrayList of SettingsListItem : package list
     */
    @Override
    public ArrayList<SettingsListItem> getPackageList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        Log.d("HMI_APP", "getPackageList");
        return mSystemSettingsInterfaceManager.getSettingList(SysInterfaceConstant.Kind.SECOND_APP_PACKAGES_LIST);
    }
}
