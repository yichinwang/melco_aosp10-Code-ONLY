/**
 * @file DdServiceInterface.java
 * @brief Interface class for IDDControlService service calls.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Interface class for IDDControlService service calls.
 */
public class DdServiceInterface {

    /**
     * variable to store object of DdServiceEventListener
     */
    private DdServiceEventListener mDdServiceEventListener;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;
    /**
     * variable to store object of VehicleMotionServiceConnection
     */
    private VehicleMotionServiceConnection mServiceConnection = null;

    /**
     * @brief DdServiceInterface constructor
     * @param listener : Interface reference to update call details from WifiDetailModel
     */
    public DdServiceInterface(IDriverDistractionModel listener) {
        TraceLog.entryLog();
        DdServiceEventHandler ddServiceEventHandler = new DdServiceEventHandler(listener);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mDdServiceEventListener = new DdServiceEventListener(ddServiceEventHandler);
    }

    /**
     * @brief Connect to VehicleConfigManager
     * @param vehicleConfigReaderService : IBinder of the Service's for contacting with service.
     */
    private void connectToVehicleConfigManager(IBinder vehicleConfigReaderService) {
        TraceLog.entryLog();
        if (vehicleConfigReaderService == null) {
            mLogUtility.info(WifiClientSettingsLogIds.WC_DD_CONNECTTO_VEHICLECONFIG_MNGR,
                    WifiClientSettingsHmiConstants.TAG, "VehicleConfigManager connection failed");
            return;
        }
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
        int canArchValue = WifiClientSettingsUtilities.getCanArchitecture();
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAN_ARCHI,
                "canArchValue: " + canArchValue,
                WifiClientSettingsHmiConstants.TAG + " canArchValue: " + canArchValue);
        if (canArchValue == WifiClientSettingsHmiConstants.CanArchitecture.ATL_MI) {
            WifiClientData.setCountryCode(WifiClientSettingsUtilities.getCountryCode());
        } else if (canArchValue == WifiClientSettingsHmiConstants.CanArchitecture.PNET) {
            WifiClientData.setCountryCode(WifiClientSettingsUtilities.getCountryCodeForPNetArch());
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_DD_CONNECTTO_VEHICLECONFIG_MNGR_INVLD_ARCH_VLUE_RCVD,
                    WifiClientSettingsHmiConstants.TAG,
                    "Invalid Architecture value received");
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_CAN_ARCHI,
                WifiClientSettingsHmiConstants.TAG,
                "Country Code VCM" + WifiClientData.getCountryCode());
    }

    /**
     * @brief This method binds to ExtendedServiceManager.
     */
    public void bindExtendedService(Context context) {
        TraceLog.entryLog();
        if (!mBindStatus) {
            try {
                mServiceConnection = new VehicleMotionServiceConnection();
                Intent extSrvMngIntent = new Intent();
                extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                context.bindService(extSrvMngIntent, mServiceConnection, Context.BIND_AUTO_CREATE);
                mBindStatus = true;
                mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_BINDEXTENDEDSERVICE);
            } catch (SecurityException exception) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
                mLogUtility.error(WifiClientSettingsLogIds.DDBINDEXTENDEDSERVICE_EXCEPTION,
                        "bindExtendedService Exception!! " + exception.getMessage(),
                        WifiClientSettingsHmiConstants.TAG
                                + " bindExtendedService Exception!! " + exception.getMessage());
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_ALREADYY_BINDED_EXTENDEDSERVICE);
        }
    }

    /**
     * @brief This method unbind the  ExtendedService Connection
     */
    public void unbindExtendedService(Context context) {
        TraceLog.entryLog();
        try {
            if (mBindStatus) {
                context.unbindService(mServiceConnection);
                mLogUtility.info(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_UNBINDEXTENDEDSERVICE);
                mServiceConnection = null;
                unsubscribeEventListener();
                mDdServiceEventListener.clearEventHandler();
                mDdServiceEventListener = null;
                mBindStatus = false;
            }
        } catch (SecurityException e) {
            mLogUtility.error(WifiClientSettingsLogIds.WIFICLIENTSETTINGS_UNBINDEXTENDEDSERVICE_EXCEPTION,
                    "Exception: " + e.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " Exception: " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get Vehicle Judgement State.
     * @return ERestrictionState : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    public ERestrictionState getVehicleJudgmentState() {
        TraceLog.entryLog();
        ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;
        try {
            if (WifiClientData.getCountryCode() == WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE) {
                restrictionState = DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type1);
                mLogUtility.info(WifiClientSettingsLogIds.DDSERVICE_INTRFACE_GETVEHICLE_JUDGEMNT_STATE,
                        WifiClientSettingsHmiConstants.TAG,
                        "getVehicleJudgmentState Type1");
            } else {
                restrictionState = DdControlServiceManager.getInstance().getJudgmentState(EJudgmentType.Type4);
                mLogUtility.info(WifiClientSettingsLogIds.DDSERVICE_INTRFACE_GETVEHICLE_JUDGEMNT_STATE,
                        WifiClientSettingsHmiConstants.TAG,
                        " getVehicleJudgmentState Type4");
            }
        } catch (RemoteException exception) {
            mLogUtility.error(WifiClientSettingsLogIds.DDVEHICLEJUDGEMENT_EXCEPTION,
                    exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " Exception occurred!! " + exception.getMessage());
        }
        TraceLog.exitLog();
        return restrictionState;
    }

    /**
     * @brief Implementation for VehicleMotionServiceConnection class.
     *     VehicleMotionServiceConnection contains the implementations required for interfacing the
     *     communication with service.
     */
    private class VehicleMotionServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established,
         *     with the of the communication channel to the Service.
         *
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.DDSERVICECONNECTED,
                    "ComponentName: " + name,
                    WifiClientSettingsHmiConstants.TAG + " ComponentName:  " + name);
            try {
                ExtSrvManager.setBinder(service);
                ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
                IBinder ddControlManager = extSrvManager.getService(
                        Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                IBinder vehicleConfigReaderService = extSrvManager.getService(
                        WifiClientSettingsHmiConstants.VEHICLE_CONFIG_READER_SERVICE);
                connectToVehicleConfigManager(vehicleConfigReaderService);
                if (ddControlManager != null) {
                    DdControlServiceManager.setBinder(ddControlManager);
                    if (WifiClientData.getCountryCode() == WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE) {
                        DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type1,
                                mDdServiceEventListener);
                        mLogUtility.info(WifiClientSettingsLogIds.WC_COUNTRY_IS_HONG_KONG_SO_SUBSCRIBE_TYPE1);
                    } else {
                        DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type4,
                                mDdServiceEventListener);
                        mLogUtility.info(WifiClientSettingsLogIds.WC_COUNTRY_IS_NON_HONG_KONG_SO_SUBSCRIBE_TYPE4);
                    }
                } else {
                    mLogUtility.warn(WifiClientSettingsLogIds.DDCONTROLMANAGER_NULL,
                            "ddControlManager : null",
                            WifiClientSettingsHmiConstants.TAG + " ddControlManager : null ");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
                mLogUtility.error(WifiClientSettingsLogIds.DDSERVICECONNECTED_EXCEPTION,
                        "Exception: " + e.getMessage(),
                        WifiClientSettingsHmiConstants.TAG + " Exception: " + e.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogUtility.info(WifiClientSettingsLogIds.DDSERVICEDISCONNECTED,
                    "Extended service is disconnected",
                    WifiClientSettingsHmiConstants.TAG + " Extended service is disconnected");
            unsubscribeEventListener();
            TraceLog.exitLog();
        }
    }

    /**
     * Method used to unsubscribe DD event listener
     */
    private void unsubscribeEventListener() {
        TraceLog.entryLog();
        try {
            DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type1, mDdServiceEventListener);
        } catch (RemoteException e) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
            mLogUtility.error(WifiClientSettingsLogIds.DDSERVICEDISCONNECTED_EXCEPTION,
                    "Exception occurred while unsubscribing Type1 " + e.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " Exception occurred!! " + e.getMessage());
        }
        try {
            DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type4, mDdServiceEventListener);
        } catch (RemoteException e) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, e);
            mLogUtility.error(WifiClientSettingsLogIds.DDSERVICEDISCONNECTED_EXCEPTION,
                    "Exception occurred while unsubscribing Type4 " + e.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " Exception occurred!! " + e.getMessage());
        }
        TraceLog.exitLog();
    }
}
