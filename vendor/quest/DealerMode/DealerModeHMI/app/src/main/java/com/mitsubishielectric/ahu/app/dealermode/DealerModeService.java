/**
 * @file       DealerModeService.java
 * @brief      DealerModeService Base class. HMI apps can bind to
 *             this class with AIDL interfaces and make communication.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode;

import android.app.Service;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.IDealerModeServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.cms.ConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.cms.IConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.DealerModeCpuComManager;
import com.mitsubishielectric.ahu.app.dealermode.data.cpucom.IDealerModeCpuComManager;
import com.mitsubishielectric.ahu.app.dealermode.data.sam.SamManager;
import com.mitsubishielectric.ahu.app.dealermode.ecucert.EcucertManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceInterface;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  DealerModeService Base class. HMI apps can bind to
 *         this class with AIDL interfaces and make communication.
 */
public class DealerModeService extends Service {

    /**
     * @brief Member variable to hold the instance of IDealerModeServiceManager;
     */
    private IDealerModeServiceManager mDealerModeServiceManager;

    /**
     * @brief Member variable to hold the instance of IDealerModeServiceManager;
     */
    private IDealerModeCpuComManager mDealerModeCpuComManager;

    /**
     * @brief Member variable to hold the instance of IVehicleCfgManager;
     */
    private IVehicleCfgManager mVehicleCfgManager;

    /**
     * @brief Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    private IConnectivityInterfaceServiceManager mConnectionManagementService = null;

    /**
     * Instance variable for EcucertManager.
     */
    private EcucertManager mEcucertManager;



    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Bundle bundle;
            if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.CPU_COM_SERVICE) != null) {
                    IBinder binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    initiateCpuComService(binder);
                }
            }
            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    IBinder readerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    initiateVehicleConfigService(readerbinder);
                }
            }
            // if (intent.hasExtra(Const.ECUCERT_SERVICE)) {
            //     bundle = intent.getExtras();
            //     if (bundle.getBinder(Const.ECUCERT_SERVICE) != null) {
            //         IBinder binder = bundle.getBinder(Const.ECUCERT_SERVICE);
            //         initiateEcuService(binder);
            //     }
            // }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Interface implementation for registerCallback,
     *        unRegisterCallback and registerSyncConnection
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                initiateExtendedService(service);
                mExtSrvManager = ExtSrvManager.getInstance();

                IBinder externalKeyInputServiceBinder =
                        mExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
                ExternalInputKeyManager.setBinder(externalKeyInputServiceBinder);

                IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
                initiateVehicleConfigService(vehicleConfigReaderBinder);

                IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
                initiateCpuComService(cpuComServiceBinder);

                IBinder cmsServiceBinder = mExtSrvManager.getService(Const.CMS_SERVICE);
                mConnectionManagementService.setCmsBinder(cmsServiceBinder);
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_I_BINDER_CMS_SUCCESS);

                IBinder ecuServiceBinder = mExtSrvManager.getService(Const.ECUCERT_SERVICE);
                initiateEcuService(ecuServiceBinder);

            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_I_BINDER_NULL_REFERENCE);
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_ON_SERVICE_DISCONNECTED);
            mExtSrvManager = null;
            TraceLog.exitLog();
        }

        /**
         * @brief Method to initiate Extended service.
         * @param service IBinder service
         */
        private void initiateExtendedService(IBinder service) {
            ExtSrvManager.setBinder(service);
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_ON_SERVICE_CONNECTED);
        }
    };

    /**
     *@brief Member variable to hold the instance of DealerModeService binder.
     */
    private IDealerModeServiceInterface.Stub mCallbackBinder = new IDealerModeServiceInterface.Stub() {

        /**
         * @brief  This interface provides value of the particular kind.
         * @param  kind : Kind constant of EtService.
         * @return String : Value of the kind.
         */
        @Override
        public String getStatus(int kind) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return mDealerModeServiceManager.getStatus(kind);
        }

        /**
         * @brief  This interface sets value of the particular kind.
         * @param  kind : Kind constant of EtService.
         * @param  value : value of EtService Kind
         */
        @Override
        public void setStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            mDealerModeServiceManager.setStatus(kind, value);
            TraceLog.exitLog();
        }

        /**
         * @brief  This interface subscribes the listener of IDealerModeServiceListener.
         * @param  listener : Instance of IDealerModeServiceListener.
         */
        @Override
        public void subscribe(IDealerModeServiceListener listener) throws RemoteException {
            TraceLog.entryLog();
            mDealerModeServiceManager.subscribe(listener);
            TraceLog.exitLog();
        }

        /**
         * @brief  This interface unsubscribe the listener of IDealerModeServiceListener.
         * @param  listener : Instance of IDealerModeServiceListener.
         */
        @Override
        public void unsubscribe(IDealerModeServiceListener listener) throws RemoteException {
            TraceLog.entryLog();
            mDealerModeServiceManager.unsubscribe(listener);
            TraceLog.exitLog();
        }
    };


    /**
     * @brief Method to initiate VehicleConfig service.
     * @param vehicleConfigReaderBinder IBinder service
     */
    private void initiateVehicleConfigService(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigBinder(vehicleConfigReaderBinder);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_VEHICLE_CONFIG_BINDER,
                vehicleConfigReaderBinder.toString());
    }

    /**
     * @brief Method to initiate CpuCom service.
     * @param cpuComServiceBinder IBinder service
     */
    private void initiateCpuComService(IBinder cpuComServiceBinder) {
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_V_CPU_BINDER,
                cpuComServiceBinder.toString());
        mDealerModeCpuComManager.setCpuComBinder(cpuComServiceBinder);
    }

    /**
     * @brief Method to initiate Ecu Service.
     * @param ecuServiceBinder IBinder service
     */
    private void initiateEcuService(IBinder ecuServiceBinder) {
        mEcucertManager.setEcuBinder(ecuServiceBinder);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_CPU_COM_SERVICE_BINDER,
                "Ecu connected Binder:" + ecuServiceBinder);
    }

    /**
     * @brief Called by the system when the service is first created.
     *        Do not call this method directly.
     */
    @Override
    public void onCreate() {
        TraceLog.entryLog();
        super.onCreate();

        //Register intent to listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModeServiceManager = DealerModeServiceManager.getInstance();
        mEcucertManager = EcucertManager.getInstance();
        mDealerModeCpuComManager = DealerModeCpuComManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mConnectionManagementService = ConnectivityInterfaceServiceManager.getInstance();
        ((ConnectivityInterfaceServiceManager) mConnectionManagementService).setContext(getApplicationContext());
        SamManager mSamManager = SamManager.getInstance();
        mSamManager.registerSamListener();
        bindExtendedService();
        TraceLog.exitLog();
    }


    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *              service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        TraceLog.entryLog();
        if (intent.getExtras() != null && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            // Add our IBinder instance to Extended Service Manager
            registerToExtendedServiceManager(intent);
        } else {
            bindExtendedService();
        }
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief OnBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return IBinder : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCallbackBinder;
    }

    /**
     * @brief Method to add binder of DealerModeService to ExtsrvManaget
     * @param intent : The Intent supplied to startService(Intent)
     */
    private void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
        ExtSrvManager.setBinder(esmBinder);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(DealerModeServiceConstants.VEHICLE_BINDER_TYPE,
                    DealerModeServiceConstants.DEFAULT_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_EXT_SERVICE_BIND);
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_EXT_SERVICE_BIND_FILED);
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_EXT_SERVICE_ALREADY_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Destroy the Service.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SERVICE_DESTROYED);
        unregisterReceiver(mFwRebootBroadcastReceiver);
        mLogerInstance.terminate();
        TraceLog.exitLog();
    }
}


