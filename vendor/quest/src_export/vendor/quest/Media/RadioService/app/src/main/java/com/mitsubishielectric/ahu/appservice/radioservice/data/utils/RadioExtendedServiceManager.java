/**
 * @file      RadioExtendedServiceManager.java
 * @brief     Class for communicating with the extended service manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.RadioServiceDatabase;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.settings.RadioSettingsManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This will connect to extended service for binding other services.
 */
public class RadioExtendedServiceManager implements FeatureSetServiceManager.IFeatureSetServiceListener {

    /**
     * Constant to denote vehicle line configuration proxi
     */
    private static final String PROXI_VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";

    /**
     * Constant to denote vehicle model proxi
     */
    private static final String VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);


    /**
     * Constant to keep null log message for object of device info handler.
     */
    private static final String LOG_VEHICLE_MNGR_CONNECTION_FAILED = "Could not connect to VehicleConfigManager";

    /**
     * Constant to keep null log message for object of device info handler.
     */
    private static final String LOG_VEHICLE_MNGR_CONNECTION_SUCCESS = "Connected to VehicleConfigManager";

    /**
     * Member variable for keeping the instance of RadioExtendedServiceManager.
     */
    private static RadioExtendedServiceManager sRadioExtendedServiceManager;


    /**
     * Member variable for keeping the instance of Vehicle Function Service Manager
     */
    private VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Member variable for keeping the instance of Context.
     */
    private Context mContext;

    /**
     * Member variable for synchronous processing
     */
    private final Object mLock = new Object();

    /**
     * Member variable for keeping the instance of Feature set Manager.
     */
    private FeatureSetServiceManager mFeatureSetManager = FeatureSetServiceManager.getInstance();

    /**
     * Member variable for instance of IVehiclePowerServiceListener.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {

        /**
         * @brief     This method gets notified when app starts.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppStart() throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppStart()");
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_START,
                    "IVehiclePowerServiceListener.onAppStart()");
            synchronized (mLock) {
                TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppStart()");
                RadioCommonInfo.getInstance().setIsOnAppStop(false);
                int countryCode = getCountryCode();
                RadioCommonInfo.getInstance().setCountryCode(countryCode);
                sLogUtility.info(RadioServiceLogIds.ON_APP_START_COUNTRY_CODE, countryCode);
                boolean serviceConnectionStatus = RadioCommonInfo.getInstance().getServiceConnectionStatus();
                sLogUtility.info(RadioServiceLogIds.ON_APP_START_SERVICE_CONNECTION_STATUS,
                        serviceConnectionStatus);
                if (serviceConnectionStatus) {
                    RadioFrameworkInterface.getInstance().connectToTuner();
                } else {
                    RadioFrameworkInterface.getInstance().initialize(mContext);
                }
                RadioAudioManager.getRadioAudioManagerInstance().init(mContext,
                        new RadioAudioManager.IAudioManagerRegisterCallback() {
                            @Override
                            public void connected() {
                                TraceLog.log(Log.INFO, TAG, "RadioAudioManager initialised");
                                sLogUtility.info(RadioServiceLogIds.RADIO_AUDIO_MANAGER_INITIALISED,
                                        "RadioAudioManager initialized");
                            }
                        }, mExtSrvManager);
                RadioServiceManager.getRadioServiceManagerInstance().initKeySenseManager();
                try {
                    TraceLog.log(Log.INFO, TAG, "Starting notifyStartComplete");
                    VehiclePowerServiceManager.getInstance()
                            .startComplete(RadioConstants.RADIO_SERVICE_CLASS_NAME);
                    sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_NOTIFY_START_COMPLETE);
                    TraceLog.log(Log.INFO, TAG, "Completed notifyStartComplete");
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                    sLogUtility.warn(RadioServiceLogIds.VEHICLE_POWER_SERVICE_NOTIFY_START_NOT_COMPLETE,
                            "Could not send notifyStartComplete callback to VehiclePowerService");
                } finally {
                    TraceLog.log(Log.INFO, TAG, "initializeVehicleFunService");
                    initializeVehicleFunService();
                }
            }
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_START_EXIT,
                    "IVehiclePowerServiceListener.onAppStart() exit");
        }

        /**
         * @brief     This method gets notified when app restarts.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppRestart() throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppRestart()");
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESTART,
                    "IVehiclePowerServiceListener.onAppRestart()");
            synchronized (mLock) {
                VehiclePowerServiceManager.getInstance().restartCompleteApp(RadioConstants.RADIO_SERVICE_CLASS_NAME);
                TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppRestart()");
                RadioCommonInfo.getInstance().setIsOnAppStop(false);
                boolean serviceConnectionStatus = RadioCommonInfo.getInstance().getServiceConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "onAppRestart(),serviceConnectionStatus: "
                        + serviceConnectionStatus);
                sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESTART_CONNECTION_STATUS,
                        serviceConnectionStatus);
                if (serviceConnectionStatus) {
                    RadioFrameworkInterface.getInstance().connectToTuner();
                } else {
                    RadioFrameworkInterface.getInstance().initialize(mContext);
                }
                initializeVehicleFunService();
                RadioServiceManager.getRadioServiceManagerInstance().initKeySenseManager();
            }
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESTART_EXIT,
                    "IVehiclePowerServiceListener.onAppRestart() exit");
        }

        /**
         * @brief     This method gets notified when app stops.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppStop() throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppStop()");
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_STOP,
                    "IVehiclePowerServiceListener.onAppStop()");
            RadioCommonInfo.getInstance().setInitRadioStartupSeqStatus(true);
            try {
                VehiclePowerServiceManager.getInstance().stopCompleteApp(RadioConstants.RADIO_SERVICE_CLASS_NAME);
                sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING,
                        "IVehiclePowerServiceListener.stopProcessingComplete() called");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(REMOTE_EXCEPTION, remoteException);
                sLogUtility.warn(RadioServiceLogIds.VEHICLE_POWER_SERVICE_STOP_PROCESSING_COMPLETE_NOT_SEND,
                        "Could not send stopProcessingComplete callback to VehiclePowerService");
            }
            synchronized (mLock) {
                TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppStop()");
                RadioCommonInfo.getInstance().setIsOnAppStop(true);
                RadioCommonInfo.getInstance().setRadioPersonalAccountStatus(false);
                RadioSettingsManager.getRadioSettingsManager()
                        .updateDabAnnouncemntCategory(RadioConstants.ZERO_VALUE);
                if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelCurrentAnnouncement();
                }
                if (RadioCommonInfo.getInstance().getSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelSeek();
                }
                if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelTuneScan();
                }
                RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();

                int countryCode = getCountryCode();
                if (countryCode != RadioCommonInfo.getInstance().getCountryCode()) {
                    RadioFrameworkInterface.getInstance().setRegionConfig(true);
                    RadioFrameworkInterface.getInstance().setRadioTunerValues();
                } else {
                    TraceLog.log(Log.INFO, TAG, "Same market area");
                }
                RadioAudioManager.getRadioAudioManagerInstance().unregisterEvents();
                RadioFrameworkInterface.getInstance()
                        .saveLastMarket(RadioCommonInfo.getInstance().getCountryCode());
                RadioCommonInfo.getInstance().setSourceType(RadioConstants.Band.NONE);
                RadioFrameworkInterface.getInstance().stopRadioConfigHandler();
                RadioFrameworkInterface.getInstance().close();
                RadioServiceDatabase.getRadioServiceDatabaseInstance(mContext).closeDb();
                RadioServiceManager.getRadioServiceManagerInstance().deIntKeySenseManager();
            }
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_STOP_EXIT,
                    "IVehiclePowerServiceListener.onAppStop() exit");
        }

        /**
         * @brief     This method gets notified when app resumes.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAppResume() throws RemoteException {
            TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppResume()");
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESUME,
                    "IVehiclePowerServiceListener.onAppResume()");
            synchronized (mLock) {
                VehiclePowerServiceManager.getInstance().resumeCompleteApp(RadioConstants.RADIO_SERVICE_CLASS_NAME);
                TraceLog.log(Log.INFO, TAG, "IVehiclePowerServiceListener.onAppResume()");
                RadioCommonInfo.getInstance().setIsOnAppStop(false);
                boolean serviceConnectionStatus = RadioCommonInfo.getInstance().getServiceConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "onAppResume(),serviceConnectionStatus: "
                        + serviceConnectionStatus);
                sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESUME_CONNECTION_STATUS,
                        serviceConnectionStatus);
                if (serviceConnectionStatus) {
                    RadioFrameworkInterface.getInstance().connectToTuner();
                } else {
                    RadioFrameworkInterface.getInstance().initialize(mContext);
                }
                initializeVehicleFunService();
                ProfileManager.getProfileManagerInstance().checkPaIsReady();
                RadioServiceManager.getRadioServiceManagerInstance().initKeySenseManager();
            }
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_APP_RESUME_EXIT,
                    "IVehiclePowerServiceListener.onAppResume() exit");
        }
    };


    /**
     * @brief Member variable for the instance of external input key service connection.
     */
    private ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {
        /**
         * @brief This method is called when the the external input key service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Ext ServiceConnection: onServiceConnected");
            if (sLogUtility != null) {
                sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ESM_SERVICE_BINDING_STATUS, "Connected");
            }
            registerToExtendedServiceManager(service);
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS Extended service onServiceConnected");
            mFeatureSetManager.initService(mContext, RadioExtendedServiceManager.this);
            TraceLog.exitLog();

        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Ext ServiceConnection: onServiceDisconnected");
            if (sLogUtility != null) {
                sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ESM_SERVICE_BINDING_STATUS, "Disconnected");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the Vehicle Function service call back.
     */
    private VehicleFuncServiceManager.IVehicleFuncListener mVehicleFuncListener =
            new VehicleFuncServiceManager.IVehicleFuncListener() {
        /**
         * @brief Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            RadioSettingsManager.getRadioSettingsManager().init(mContext);
            if (sLogUtility != null) {
                sLogUtility.info(RadioServiceLogIds.RADIO_EXTENDED_SER_MNG);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief This is the default constructor for RadioExtendedServiceManager.
     */
    public RadioExtendedServiceManager() {
        //Constructor of RadioExtendedServiceManager
    }

    /**
     * @brief Function which will be invoked when service is connected
     */
    @Override
    public void notifyFsServiceConnected() {
        TraceLog.entryLog();
        sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS Extended service notifyFsServiceConnected");
        int region = mFeatureSetManager.requestGetIntFeature(FeatureSet
                .FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId());
        int mappedRegion = RadioCommonInfo.getInstance().mapCurrentRegion(region);
        RadioCommonInfo.getInstance().setCurrentRegion(mappedRegion);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_FS_SRV_GET_REGION, mappedRegion);
        TraceLog.log(Log.INFO, Constants.TAG,
                "region : " + mappedRegion);
        sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS region : " + mappedRegion);
        onRegisteredToExtendedServiceManager();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the RadioExtendedServiceManager instance.
     * @return RadioExtendedServiceManager : returns the RadioExtendedServiceManager instance.
     */
    public static synchronized RadioExtendedServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getInstance");

        if (sRadioExtendedServiceManager == null) {
            sRadioExtendedServiceManager = new RadioExtendedServiceManager();
        } else {
            TraceLog.log(Log.INFO, TAG, "RadioExtendedServiceManager instance is not null");
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_GET_INSTANCE_EXTD_SRV_MNG);
        TraceLog.exitLog();
        return sRadioExtendedServiceManager;
    }


    /**
     * @brief Method to initialise RadioExtendedServiceManager.
     * @param context : Instance of context.
     * @param intent : Instance of intent.
     */
    public void init(Context context, Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "init");
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_INIT_EXTD_SRV_MNG);
        mContext = context;
        sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "TEST_FSS Extended service init");
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ESM_SERVICE_INTENT,
                    "Not Null. ESM SERVICE binder available in Intent");
            TraceLog.log(Log.INFO, TAG, "Not EXT SRV intent. Registering to ext service");
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerToExtendedServiceManager(esmBinder);
            mFeatureSetManager.initService(mContext, RadioExtendedServiceManager.this);
        } else {
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ESM_SERVICE_INTENT,
                    "NULL: Starting to bindExtendedService");
            TraceLog.log(Log.INFO, TAG, "Binding to ext service");
            bindExtendedService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_MANUAL_EXT_SRV_BIND);
        TraceLog.log(Log.INFO, TAG, "bindExtendedService");
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (mContext.bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "Extended service binding success");
        } else {
            sLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, "Extended service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to register extended service manager
     * @param esmBinder : IBinder of Extended service manager.
     */
    public void registerToExtendedServiceManager(IBinder esmBinder) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_REGISTER_TO_EXTENDED_SRV);
        TraceLog.log(Log.INFO, TAG, "registerToExtendedServiceManager");
        ExtSrvManager.setBinder(esmBinder);
        TraceLog.exitLog();
    }

    /**
     * @brief Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToExtendedServiceManager() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_MANUAL_EXT_ON_REG);
        TraceLog.log(Log.INFO, TAG, "onRegisteredToExtendedServiceManager");
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_EXTERNAL_SERVICE_STATUS, true);
            mExtSrvManager = extSrvManager;
            mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();
            RadioServiceManager.getRadioServiceManagerInstance().init(mContext);
            connectToVehiclePowerService(mExtSrvManager);
            IBinder vehicleConfigReaderService = extSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            connectToVehicleConfigManager(vehicleConfigReaderService);
            IExtendedServiceNotifications extendedServiceNotifications
                    = ExternalInputKeyServiceManager.getInstance().getIExtendedServiceNotifications();
            if (extendedServiceNotifications != null) {
                extendedServiceNotifications.onExtendedServiceConnected(extSrvManager);
            } else {
                TraceLog.log(Log.INFO, TAG, "ExtendedServiceNotifications instance is null");
            }
        } else {
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_EXTERNAL_SERVICE_STATUS, false);
            TraceLog.log(Log.INFO, TAG, "ExtSrvManager is NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehicleConfigManager.
     * @param vehicleConfigReaderService : IBinder of vehicle config reader service.
     */
    public void connectToVehicleConfigManager(IBinder vehicleConfigReaderService) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "VehicleConfigManager Connected");
        sLogUtility.info(RadioServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTED,
                "VehicleConfigManager Connected");
        if (vehicleConfigReaderService == null) {
            TraceLog.log(Log.INFO, TAG, LOG_VEHICLE_MNGR_CONNECTION_FAILED);
            sLogUtility.info(RadioServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTION_FAILED,
                    "VC Reader binder service is NULL");
            return;
        }
        sLogUtility.info(RadioServiceLogIds.VEHICLE_CONFIG_MANAGER_CONNECTION_SUCCESS,
                "VC Reader binder service is available");
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
        RadioCommonInfo.getInstance().setCanArchitecture(getCanArchitecture());
        RadioCommonInfo.getInstance().setMarketArea(getMarketArea());
        RadioCommonInfo.getInstance().setVehicleModelString(getVehicleModelString());
        RadioCommonInfo.getInstance().setCountryCode(getCountryCode());
        RadioCommonInfo.getInstance().setAudioRepetition(getAudioRepetition());
        RadioCommonInfo.getInstance().setClusterDisplayType(getClusterDisplayType());
        RadioCommonInfo.getInstance().setModelYear(getModelYear());
        TraceLog.exitLog();
    }


    /**
     * @brief Connect to VehiclePowerService
     * @param extSrvManager : extended service param
     */
    public void connectToVehiclePowerService(ExtSrvManager extSrvManager) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "connectToVehiclePowerService method entry");
        IBinder vehiclePowerService = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerService != null) {
            VehiclePowerServiceManager.setBinder(vehiclePowerService);
            try {
                TraceLog.log(Log.INFO, TAG, "vehiclePowerService connected");
                sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_SUBSCRIBE_SUCCESS,
                        LOG_VEHICLE_MNGR_CONNECTION_SUCCESS);
                VehiclePowerServiceManager.getInstance()
                        .subscribeApp(mVehiclePowerServiceListener, RadioConstants.RADIO_SERVICE_CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                TraceLog.log(Log.INFO, TAG, "Could not subscribe service to VehiclePowerService");
                sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_SUBSCRIBE_FAILED,
                        LOG_VEHICLE_MNGR_CONNECTION_FAILED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Could not connect to VehiclePowerService");
            sLogUtility.info(RadioServiceLogIds.VEHICLE_POWER_SERVICE_CONNECTION_FAILED,
                    LOG_VEHICLE_MNGR_CONNECTION_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getMarketArea method entry");
        int marketType;
        if (RadioCommonInfo.getInstance().getCanArchitecture()
                == RadioConstants.CanArchitecture.P_NET) {
            marketType = getMarketAreaFromFss();
        } else {
            marketType = getMarketAreaFromVConf();
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MARKET_TYPE, marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @return int: CAN architecture type
     * @brief Method to get CAN architecture from Vehicle Config
     */
    private int getCanArchitecture() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getCanArchitecture method entry");
        VCByte mCanType = new VCByte();
        VehicleConfigManager.getInstance().getByte(
                RadioConstants.PROXY_CAN_ARCHI, mCanType);
        TraceLog.exitLog();
        int canType = mCanType.value;
        sLogUtility.info(RadioServiceLogIds.RADIO_CAN_ARCHITECTURE, canType);
        TraceLog.log(Log.INFO, TAG, "CAN Type: " + canType);
        return canType;
    }

    /**
     * @return int: Returns country code.
     * @brief Method used for getting the country code.
     */
    public int getCountryCode() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getCountryCode method entry");

        String proxiString = RadioConstants.PROXI_COUNTRY_CODE;
        if (RadioCommonInfo.getInstance().getCanArchitecture()
                == RadioConstants.CanArchitecture.P_NET) {
            proxiString = RadioConstants.PROXY_DESTINATION;
        }
        TraceLog.log(Log.INFO, TAG, "Proxi Key: " + proxiString);
        sLogUtility.info(RadioServiceLogIds.RADIO_COUNTRY_PROXI_STRING, proxiString);
        VCByte mCountryCode = new VCByte();
        int countryCode = RadioConstants.DEFAULT_VALUE;
        int countryReturn = VehicleConfigManager.getInstance().getByte(
                proxiString, mCountryCode);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_COUNTRY_CODE_RETURN, countryReturn);
        if (countryReturn == Error.ERR_SUCCESS) {
            countryCode = mCountryCode.value & 0xFF;
        }
        TraceLog.log(Log.INFO, TAG, "Proxi country code: " + countryCode);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_COUNTRY_CODE, countryCode);
        TraceLog.exitLog();
        return countryCode;
    }

    /**
     * @brief  Method used for getting the audio repetition.
     * @return int: Returns audio repetition.
     */
    public int getAudioRepetition() {
        TraceLog.entryLog();
        VCByte mAudioRepetition = new VCByte();
        int audioRepetition = RadioConstants.DEFAULT_VALUE;
        int audioRepetitionReturn = VehicleConfigManager.getInstance().getByte(
                RadioConstants.PROXI_AUDIO_REPETITION, mAudioRepetition);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_AUDIO_REPETITION_RETURN, audioRepetitionReturn);
        if (audioRepetitionReturn == Error.ERR_SUCCESS) {
            audioRepetition = mAudioRepetition.value;
        } else {
            TraceLog.log(Log.INFO,  TAG, "Fail audioRepetitionReturn: " + audioRepetitionReturn);
        }
        TraceLog.log(Log.INFO,  TAG, "Proxi audioRepetition: " + audioRepetition);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_AUDIO_REPETITION, audioRepetition);
        TraceLog.exitLog();
        return audioRepetition;
    }

    /**
     * @brief  Method used for getting the cluster display type.
     * @return int : Returns cluster display type.
     */
    private int getClusterDisplayType() {
        TraceLog.entryLog();
        VCByte mClusterDisplayType = new VCByte();
        int clusterDisplayType = RadioConstants.DEFAULT_VALUE;
        int clusterDisplayTypeReturn = VehicleConfigManager.getInstance().getByte(
                RadioConstants.PROXI_CLUSTER_DISPLAY_TYPE, mClusterDisplayType);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_CLUSTER_TYPE_RETURN, clusterDisplayTypeReturn);
        if (clusterDisplayTypeReturn == Error.ERR_SUCCESS) {
            clusterDisplayType = mClusterDisplayType.value;
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_EX_SVR_MGR_CLUSTER_TYPE_RETURN_FAIL);
            TraceLog.log(Log.INFO,  TAG, "Fail clusterDisplayTypeReturn: " + clusterDisplayTypeReturn);
        }
        TraceLog.log(Log.INFO,  TAG, "Proxi clusterDisplayType: " + clusterDisplayType);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_CLUSTER_TYPE, clusterDisplayType);
        TraceLog.exitLog();
        return clusterDisplayType;
    }

    /**
     * @brief  Method used for getting the model year.
     * @return int : Returns the model year.
     */
    private int getModelYear() {
        TraceLog.entryLog();
        VCByte mModelYear = new VCByte();
        int modelYear = RadioConstants.DEFAULT_VALUE;
        int modelYearReturn = VehicleConfigManager.getInstance().getByte(
                RadioConstants.PROXI_MODEL_YEAR, mModelYear);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_MODEL_YEAR_RETURN, modelYearReturn);
        if (modelYearReturn == Error.ERR_SUCCESS) {
            modelYear = mModelYear.value;
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_EX_SVR_MGR_MODEL_YEAR_RETURN_FAIL);
            TraceLog.log(Log.INFO,  TAG, "Fail modelYearReturn: " + modelYearReturn);
        }
        TraceLog.log(Log.INFO,  TAG, "Proxi modelYear: " + modelYear);
        sLogUtility.info(RadioServiceLogIds.RADIO_EX_SVR_MGR_MODEL_YEAR, modelYear);
        TraceLog.exitLog();
        return modelYear;
    }

    /**
     * @brief Initialize to Vechicle service manager
     */
    private void initializeVehicleFunService() {
        TraceLog.entryLog();
        if (mVehicleFuncServiceManager != null) {
            sLogUtility.info(RadioServiceLogIds.VEHICLE_FUNC_SRV_MNGR_NOT_NULL);
            mVehicleFuncServiceManager.init(mContext, mVehicleFuncListener);
        } else {
            sLogUtility.info(RadioServiceLogIds.VEHICLE_FUNC_SRV_MNGR_NULL);
            TraceLog.log(Log.INFO, TAG, "mVehicleFuncServiceManager is NULL");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds
                .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_ENTRY);
        int vehicleModel = RadioConstants.INVALID_VEHICLE_CONFIGURATION;
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            sLogUtility.info(RadioServiceLogIds
                    .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (before) : " + vcByte.value);
            vehicleConfigManager.getByte(PROXI_VEHICLE_LINE_CONFIGURATION, vcByte);
            sLogUtility.info(RadioServiceLogIds
                    .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcByte.value);
            TraceLog.log(Log.INFO, TAG, "VCS Byte value (after): " + vcByte.value);
            vehicleModel = vcByte.value;
            if (vehicleModel == RadioConstants.VehicleLineConfiguration.TORO) {
                TraceLog.log(Log.INFO, TAG, "Vehicle model is TORO");
            } else if (vehicleModel == RadioConstants.VehicleLineConfiguration.STRADA) {
                TraceLog.log(Log.INFO, TAG, "Vehicle model is Strada");
            } else if (vehicleModel == RadioConstants.VehicleLineConfiguration.WL) {
                TraceLog.log(Log.INFO, TAG, "Vehicle model is WL");
            } else {
                TraceLog.log(Log.INFO, TAG, "Vehicle model is invalid");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager instance is null");
        }
        TraceLog.log(Log.INFO, TAG, "vehicleModel: " + vehicleModel);
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_MANAGER_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_EXIT);
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return String : Returns vehicle model string
     */
    public String getVehicleModelString() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds
                .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_STR_ENTRY);
        String vehicleModel = Constants.VehicleModelString.UNKNOWN;
        VCString vcString = new VCString();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            sLogUtility.info(RadioServiceLogIds
                    .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE, vcString.value);
            TraceLog.log(Log.INFO, TAG, "VCS String value (before) : " + vcString.value);
            vehicleConfigManager.getString(VEHICLE_MODEL, vcString);
            TraceLog.log(Log.INFO, TAG, "vehicleModelString : " + vcString.value);
            sLogUtility.info(RadioServiceLogIds
                    .RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER, vcString.value);
            TraceLog.log(Log.INFO, TAG, "VCS String value (after): " + vcString.value);
            vehicleModel = vcString.value;
            TraceLog.log(Log.INFO, TAG, "Vehicle model String is : " + vehicleModel);
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager instance is null");
        }
        TraceLog.log(Log.INFO, TAG, "vehicleModel: " + vehicleModel);
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_MANAGER_GET_VEHICLE_MODEL_STR_EXIT);
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief  Method to get market area when CAN arc is PNET.
     * @return int : market area.
     */
    public int getMarketAreaFromFss() {
        int pnetMarketArea = mFeatureSetManager.requestGetIntFeature(FeatureSet
                .FEATURE_PHONE_MARKETAREA.getFeatureId());
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_FS_SRV_GET_MARKET_AREA, pnetMarketArea);
        TraceLog.log(Log.INFO, Constants.TAG,
                "pnetMarketArea : " + pnetMarketArea);
        return pnetMarketArea;
    }

    /**
     * @brief  Method to get market area from vehicle config.
     * @return int : market area.
     */
    public int getMarketAreaFromVConf() {
        int marketType;
        VCByte mMarketTypeByte = new VCByte();
        int marketReturn = VehicleConfigManager.getInstance().getByte(
                RadioConstants.PROXY_MARKET_AREA, mMarketTypeByte);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MARKET_RETURN, marketReturn);
        if (marketReturn == Error.ERR_SUCCESS) {
            marketType = (int) mMarketTypeByte.value;
        } else {
            TraceLog.log(Log.INFO, TAG, "Failure occured");
            marketType = RadioConstants.MarketType.MARKET_TYPE_LATAM;
        }
        TraceLog.log(Log.INFO, TAG, "Proxi market area: " + marketType);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_VEH_CONF_GET_MARKET_AREA, marketType);
        return marketType;
    }

    /**
     * @brief  Method to get SXM presence.
     * @return int : SXM presence.
     */
    public int getSxmAvailabilityFromFss() {
        int sxmAvailability = mFeatureSetManager.requestGetIntFeature(FeatureSet
                .FEATURE_MEDIA_SIRIUSXM.getFeatureId());
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_FS_SRV_GET_SXM_PRESENCE, sxmAvailability);
        TraceLog.log(Log.INFO, Constants.TAG,
                "sxmAvailability : " + sxmAvailability);
        return sxmAvailability;
    }
}
