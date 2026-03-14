/**
 * @file       EngModeService.java
 * @brief      EngModeService Base class. HMI apps can bind to
 *             this class with AIDL interfaces and make communication.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode;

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

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.IEngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.EngModeCpuComManager;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.IEngModeCpuComManager;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.IDdControlManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.logdog.ILogDogServiceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.logdog.LogDogServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceInterface;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  EngModeService Base class. HMI apps can bind to
 *         this class with AIDL interfaces and make communication.
 */
public class EngModeService extends Service {

    /**
     * @brief Member variable to hold the instance of IEngModeServiceManager;
     */
    private IEngModeServiceManager mEngModeServiceManager;

    /**
     * @brief Member variable to hold the instance of IEngModeServiceManager;
     */
    private IEngModeCpuComManager mEngModeCpuComManager;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private IVehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of DDService.
     */
    private IDdControlManager mDdControlManager = null;


    /**
     * @brief Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Variable contains reference of ILogDogServiceManager.
     */
    private ILogDogServiceManager mLogDogServiceManager;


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
                    initiateVehicleConfigReaderService(readerbinder);
                }
            }
            if (intent.hasExtra(Const.VEHICLE_CONFIG_WRITER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_WRITER_SERVICE) != null) {
                    IBinder writerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_WRITER_SERVICE);
                    initiateVehicleConfigWriterService(writerbinder);
                }
            }
            if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE) != null) {
                    IBinder binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    initiateDdControlService(binder);
                }
            }

            if (intent.hasExtra(Const.LOGDOG_DIAG_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.LOGDOG_DIAG_SERVICE) != null) {
                    IBinder binder = bundle.getBinder(Const.LOGDOG_DIAG_SERVICE);
                    initiateLogDogService(binder);
                }
            }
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
                String componentName = "component name" + name;
                mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_COMPONENT_NAME,
                        componentName);
                initiateExtendedService(service);

                mExtSrvManager = ExtSrvManager.getInstance();

                IBinder externalKeyInputServiceBinder =
                        mExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
                ExternalInputKeyManager.setBinder(externalKeyInputServiceBinder);

                IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
                initiateVehicleConfigReaderService(vehicleConfigReaderBinder);

                IBinder vehicleConfigWriterBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_WRITER_SERVICE);
                initiateVehicleConfigWriterService(vehicleConfigWriterBinder);

                IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
                initiateCpuComService(cpuComServiceBinder);

                IBinder ddControlServiceBinder = mExtSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                initiateDdControlService(ddControlServiceBinder);

                IBinder logDogServiceBinder = mExtSrvManager.getService(Const.LOGDOG_DIAG_SERVICE);
                initiateLogDogService(logDogServiceBinder);

            } else {
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_INVALID_EXTENDED_SERVICE);
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_EXTSRVMNGSERVICE_DISCONNECTED);
            mExtSrvManager = null;
            TraceLog.exitLog();
        }

        /**
         * @brief Method to initiate Extended service.
         * @param service IBinder service
         */
        private void initiateExtendedService(IBinder service) {
            ExtSrvManager.setBinder(service);
            mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_EXTSRVMNGSERVICE_CONNECTED);

        }
    };

    /**
     *@brief Member variable to hold the instance of EngModeService binder.
     */
    private IEngModeServiceInterface.Stub mCallbackBinder = new IEngModeServiceInterface.Stub() {

        /**
         * @brief  This interface provides value of the particular kind.
         * @param  kind : Kind constant of EtService.
         * @return String : Value of the kind.
         */
        @Override
        public String getStatus(int kind) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return mEngModeServiceManager.getStatus(kind);
        }

        /**
         * @brief  This interface sets value of the particular kind.
         * @param  kind : Kind constant of EtService.
         * @param  value : value of EtService Kind
         */
        @Override
        public void setStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            mEngModeServiceManager.setStatus(kind, value);
            TraceLog.exitLog();
        }

        /**
         * @brief  This interface subscribes the listener of IEngModeServiceListener.
         * @param  listener : Instance of IEngModeServiceListener.
         */
        @Override
        public void subscribe(IEngModeServiceListener listener) throws RemoteException {
            TraceLog.entryLog();
            mEngModeServiceManager.subscribe(listener);
            TraceLog.exitLog();
        }

        /**
         * @brief  This interface subscribes the listener of IEngModeServiceListener.
         * @param  listener : Instance of IEngModeServiceListener.
         */
        @Override
        public void unsubscribe(IEngModeServiceListener listener) throws RemoteException {
            TraceLog.entryLog();
            mEngModeServiceManager.unsubscribe(listener);
            TraceLog.exitLog();
        }
    };



    /**
     * @brief Method to initiate DDControl service.
     * @param ddServiceBinder IBinder service
     */
    private void initiateDdControlService(IBinder ddServiceBinder) {
        mDdControlManager.setDdBinder(ddServiceBinder);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_DD_CONTROL_SERVICE_BINDER,
                "DD service binder success, binder" + ddServiceBinder);
    }

    /**
     * @brief Method to initiate VehicleConfig Reader service.
     * @param vehicleConfigReaderBinder IBinder service
     */
    private void initiateVehicleConfigReaderService(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigReaderBinder(vehicleConfigReaderBinder);
        String vehicleConfigBinder = "vehicleConfigReader" + vehicleConfigReaderBinder;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_VEHICLECONFIG_READER_BINDER, vehicleConfigBinder);
    }

    /**
     * @brief Method to initiate VehicleConfig Writer service.
     * @param vehicleConfigWriterBinder IBinder service
     */
    private void initiateVehicleConfigWriterService(IBinder vehicleConfigWriterBinder) {
        mVehicleCfgManager.setVehicleConfigWriterBinder(vehicleConfigWriterBinder);
        String vehicleConfigBinder = "vehicleConfigWriter" + vehicleConfigWriterBinder;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_VEHICLECONFIG_WRITER_BINDER, vehicleConfigBinder);
    }

    /**
     * @brief Method to initiate CpuCom service.
     * @param cpuComServiceBinder IBinder service
     */
    private void initiateCpuComService(IBinder cpuComServiceBinder) {
        mEngModeCpuComManager.setCpuComBinder(cpuComServiceBinder);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_CPU_COM_SERVICE_BINDER,
                "CpuComService connected Binder:" + cpuComServiceBinder);
    }

    /**
     * @brief Method to initiate LogDog Service.
     * @param logDogServiceBinder IBinder service
     */
    private void initiateLogDogService(IBinder logDogServiceBinder) {
        mLogDogServiceManager.setLogDogBinder(logDogServiceBinder);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_SERVICE_CPU_COM_SERVICE_BINDER,
                "LogDog connected Binder:" + logDogServiceBinder);
    }


    /**
     * @brief Called by the system when the service is first created.
     *          Do not call this method directly.
     */
    @Override
    public void onCreate() {
        TraceLog.entryLog();
        super.onCreate();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);

        //Register intent to listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        mEngModeServiceManager = EngModeServiceManager.getInstance();
        mEngModeServiceManager.setContext(getApplicationContext());
        mEngModeCpuComManager = EngModeCpuComManager.getInstance();
        mDdControlManager = DdControlManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mLogDogServiceManager = LogDogServiceInterfaceManager.getInstance();
        bindExtendedService();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *          service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object
     * @param intent : The Intent supplied to obBind
     * @return : IBinder object with AIDL object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCallbackBinder;
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(EngModeServiceConstants.VEHICLE_BINDER_TYPE,
                EngModeServiceConstants.DEFAULT_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_SERVICE_BINDING_FAILED);
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                            .ENG_MODE_SERVICE_SERVICE_EXTSRVMANAGER_ALREADY_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called on onDestroy of Service.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(mFwRebootBroadcastReceiver);
        mLogDogServiceManager.unRegisterListener();
        mLogerInstance.terminate();
    }
}
