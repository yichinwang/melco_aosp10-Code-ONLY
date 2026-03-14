/**
 * @file VehicleFcaContainerPresenter.java
 * @brief VehicleFcaContainerPresenter is the presenter class of VehicleFcaContainerFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.fcaapp.VehicleFcaContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.fcaapp.IVehicleFcaContainerView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * VehicleFcaContainerPresenter is the presenter class of VehicleFcaContainerFragment.
 */
public class VehicleFcaContainerPresenter implements IVehicleFcaContainerPresenter {

    /**
     * Member variable to hold the instance of IVehicleFcaContainerFragment
     */
    private IVehicleFcaContainerView mVehicleFcaContainerFragment;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the value of Package name
     */
    private int mPackageNo = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the instance of VehicleFcaContainerModel
     */
    private VehicleFcaContainerModel mVehicleFcaContainerModel
            = new VehicleFcaContainerModel(this);

    /**
     * @brief Parameterized Constructor
     * @param vehicleFcaContainerFragment : Instance of VehicleFcaContainerFragment
     */
    public VehicleFcaContainerPresenter(IVehicleFcaContainerView vehicleFcaContainerFragment) {
        mVehicleFcaContainerFragment = vehicleFcaContainerFragment;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to set second part app package name
     * @param packageName : Package Name
     */
    @Override
    public void setSecondPartyAppPackageName(String packageName) {
        TraceLog.entryLog();
        if (mPackageNo < VehicleHmiConstants.DEFAULT_INT_VALUE) {
            int packageNo;
            switch (packageName) {
                case SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.AOTA_UPDATER;
                    break;
                case SysInterfaceConstant.SecondAppPackage.AOTA:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.AOTA;
                    break;
                case SysInterfaceConstant.SecondAppPackage.ASSIST:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.ASSIST;
                    break;
                case SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.BATTERY_VEHICLE;
                    break;
                case SysInterfaceConstant.SecondAppPackage.ECO_ALGORITHM_SERVICE:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.ECO_ALGORITHM_SERVICE;
                    break;
                case SysInterfaceConstant.SecondAppPackage.ECO_CACHING:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.ECO_CACHING;
                    break;
                case SysInterfaceConstant.SecondAppPackage.IVA:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.IVA;
                    break;
                case SysInterfaceConstant.SecondAppPackage.IVM:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.IVM;
                    break;
                case SysInterfaceConstant.SecondAppPackage.MARKET:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.MARKET;
                    break;
                case SysInterfaceConstant.SecondAppPackage.PHEV:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.PHEV;
                    break;
                case SysInterfaceConstant.SecondAppPackage.SOS:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.SOS;
                    break;
                case SysInterfaceConstant.SecondAppPackage.TC:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.TC;
                    break;
                case SysInterfaceConstant.SecondAppPackage.WIFI_HOTSTOP:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.WIFI_HOTSTOP;
                    break;
                case SysInterfaceConstant.SecondAppPackage.MHEV:
                    packageNo = SysInterfaceConstant.SecondAppRequestCode.MHEV;
                    break;
                default:
                    packageNo = VehicleHmiConstants.INVALID_INT_VALUE;
            }
            mPackageNo = packageNo;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open second party app
     */
    @Override
    public void openSecondPartyAppRequest() {
        TraceLog.entryLog();
        mVehicleFcaContainerModel.openSecondPartyApp(mPackageNo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get button status
     * @return boolean : Button status.
     */
    @Override
    public boolean getButtonStatus() {
        boolean status = false;
        ArrayList<SettingsListItem> packageList = mVehicleFcaContainerModel.getPackageList();
        Log.d("HMI_APP", "getButtonStatus");
        if (packageList != null && packageList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            Log.d("HMI_APP", "getButtonStatus size " + packageList.size());
            for (int i = 0; i < packageList.size(); i++) {
                Log.d("HMI_APP", "getButtonStatus id " + packageList.get(i).getSettingId()
                        + " value - " + packageList.get(i).getSettingValue());
                if (packageList.get(i).getSettingId() == mPackageNo) {
                    status = packageList.get(i).getSettingValue() == 1;
                }
            }
        }
        return status;
    }
}
