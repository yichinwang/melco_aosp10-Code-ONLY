/**
 * @file       VehiclePowerManager.java
 * @brief      This file contains the vehicle power method implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Krishnendhu T
 */

package com.mitsubishielectric.ahu.app.fotahmi;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class VehiclePowerManager {

    /**
     * Member variable to keep the object of VehiclePowerServiceManager
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor
     */
    public VehiclePowerManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize Vehicle Power Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehiclePowerServiceManager
                    = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            if (vehiclePowerServiceManager != null) {
                VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
                mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "vehiclePowerServiceManager object is null");
            }
            mLogUtility.info(FotaHmiLogIds.FOTA_HMI_PWR_MGR_INIT);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "VehiclePowerServiceManager init"
                    + " extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @param vehiclePowerServiceListener : callback listener for vehicle power service callbacks
     * @brief Method to subscribe vehicle power service listener
     */
    public void subscribe(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null && vehiclePowerServiceListener != null) {
            try {
                mVehiclePowerServiceManager.subscribeApp(vehiclePowerServiceListener,
                        FotaHmiConstants.SERVICE_CLASS_NAME);
                mLogUtility
                        .info(FotaHmiLogIds.FOTA_HMI_PWR_MGR_SUBSCRIBE_SUCCESS);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(FotaHmiConstants.TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify stop processing completion
     */
    public void stopProcessingComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.stopCompleteApp(FotaHmiConstants.SERVICE_CLASS_NAME);
                mLogUtility.info(FotaHmiLogIds.FOTA_HMI_PWR_MGR_STP_PROCESS_CMPLTE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(FotaHmiConstants.TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.startComplete(FotaHmiConstants.SERVICE_CLASS_NAME);
                mLogUtility.info(FotaHmiLogIds.FOTA_HMI_PWR_MGR_NOTIFY_START_CMPLTE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(FotaHmiConstants.TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify resume completion
     */
    public void resumeComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.resumeCompleteApp(FotaHmiConstants.SERVICE_CLASS_NAME);
                mLogUtility.info(FotaHmiLogIds.FOTA_RESUME_COMPLETE,
                        FotaHmiConstants.TAG,
                                "resumeComplete done");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(FotaHmiConstants.TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify restart completion
     */
    public void restartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.restartCompleteApp(FotaHmiConstants.SERVICE_CLASS_NAME);
                mLogUtility.info(FotaHmiLogIds.FOTA_RESTART_COMPLETE,
                        FotaHmiConstants.TAG,
                        "restartComplete done");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(FotaHmiConstants.TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the country code.
     * @return int: Returns country code.
     */
    public int getCountryCode() {
        TraceLog.entryLog();
        VCByte mCountryCode = new VCByte();
        int countryCode = FotaHmiConstants.DEFAULT_COUNTRY_CODE;
        int countryReturn = VehicleConfigManager.getInstance().getByte(
                FotaHmiConstants.PROXI_COUNTRY_CODE, mCountryCode);
        if (countryReturn == Error.ERR_SUCCESS) {
            countryCode = mCountryCode.value & 0xFF;
        }
        mLogUtility.info(FotaHmiLogIds.FOTA_COUNTRY_CODE,
                "Country code:" + countryCode,
                FotaHmiConstants.TAG + " Country code: " + countryCode);
        TraceLog.exitLog();
        return countryCode;
    }

    /**
     * @brief This method used to get ECALL Button Value
     * @return eCallButtonValue.
     */
    public int getECallButtonValue() {
        TraceLog.entryLog();
        int value = 0;
        VehicleConfigManager mVehicleConfigManager = VehicleConfigManager.getInstance();
        if (mVehicleConfigManager != null) {
            VCByte eCallButtonValue = new VCByte();
            mVehicleConfigManager.getByte(FotaHmiConstants.ECALL_BUTTON_VARIANT, eCallButtonValue);
            int mEcallButtonValue = eCallButtonValue.value;
            mLogUtility.info(FotaHmiLogIds.FOTA_HMI_VEHICLE_CFG_MGR_ECALL_VALUE,
                    "Vehicle config manager ecall value",
                    FotaHmiConstants.TAG + mEcallButtonValue);
            if (mEcallButtonValue == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                value = FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO;
            } else if (mEcallButtonValue == FotaHmiConstants.ECALL_BUTTON_VALUE_ONE) {
                value = FotaHmiConstants.ECALL_BUTTON_VALUE_ONE;
            } else {
                mLogUtility.warn(FotaHmiLogIds.FOTA_ECALL_BUTTON_VALUE,
                        FotaHmiConstants.TAG,
                        "getECallButtonValue else case called");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Vehiclecfgmngr object reference is null");
        }
        TraceLog.exitLog();
        return value;
    }
}
