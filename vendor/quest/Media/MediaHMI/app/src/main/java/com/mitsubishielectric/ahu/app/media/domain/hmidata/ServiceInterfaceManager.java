/**
 * @file        ServiceInterfaceManager.java
 * @brief       This file contains the media service interface manager implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.GLOBAL_CONFIGURATION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.REMOTE_EXCEPTION;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.IsmManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard.MediaSmartKeyboardManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioAnnouncementListener;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioEventListener;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioImageInfoListener;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmEventListener;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for ServiceInterfaceManager class.
 *          ServiceInterfaceManager contains the implementations required for interfacing the
 *          communication with service.
 */
public class ServiceInterfaceManager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * int to store the delay time of vps early start status check.
     */
    private static final int VPS_EARLY_START_STATUS_CHECK_DELAY = 300;

    /**
     * Variable to store object of ServiceInterfaceManager.
     */
    private static ServiceInterfaceManager sServiceInterfaceManager = null;

    /**
     * Mutex object to synchronize the singleton.
     */
    private static final Object MUTEX = new Object();

    /**
     * Constant String value to store system property.
     */
    private static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";

    /**
     * Constant String value to store name of the method.
     */
    private static final String GET = "get";

    /**
     * Constant String value to store region configuration(NAFTA/GLOBAL).
     * Since the Siriusxm source should be available only for NAFTA.
     */
    private static final String PROPERTY_PACKAGE = "persist.r1l.enable.quest.region_configuration";

    /**
     * String value to store persistent property.
     */
    private static int sLogPropertyValue = GLOBAL_CONFIGURATION;

    /**
     * Variable to store object of IMediaServiceCallback.
     */
    private IMediaServiceCallback mMediaServiceCallback;

    /**
     * Variable to store object of IMediaSettingsListener.
     */
    private IMediaSettingsListener mMediaSettingsListener = null;

    /**
     * Variable to store object of IMediaListener.
     */
    private IMediaListener mMediaListener = null;

    /**
     * Variable to store object of IRadioServiceCallback.
     */
    private IRadioServiceCallback mRadioServiceCallback;

    /**
     * Variable to store object of IRadioAnnouncementCallback.
     */
    private IRadioAnnouncementCallback mRadioAnnouncementCallback;

    /**
     * Variable to store object of IRadioImageInfoCallback.
     */
    private IRadioImageInfoCallback mRadioImageInfoCallback;

    /**
     * Variable to store object of IRadioServiceCallback.
     */
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store object of IRadioServiceCallback.
     */
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;

    /**
     * Variable to store object of MediaHmiServiceInterface.
     */
    private MediaHmiServiceInterface mMediaHmiServiceInterface = null;

    /**
     * Variable to store object of MediaHmiSettingsServiceInterface.
     */
    private MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface = null;

    /**
     * Variable to store object of RadioHmiServiceInterface.
     */
    private RadioHmiServiceInterface mRadioHmiServiceInterface = null;

    /**
     * Variable to store object of ServiceEventManager.
     */
    private ServiceEventManager mServiceEventManager = null;

    /**
     * Variable to store object of ServiceEventListener.
     */
    private ServiceEventListener mServiceEventListener = null;

    /**
     * Variable to store object of SiriusxmEventListener.
     */
    private SiriusxmEventListener mSiriusxmEventListener = null;

    /**
     * Variable to store object of RadioEventListener.
     */
    private RadioEventListener mRadioEventListener = null;

    /**
     * Variable to store object of RadioAnnouncementListener.
     */
    private RadioAnnouncementListener mRadioAnnouncementListener = null;

    /**
     * Variable to store object of RadioImageInfoListener.
     */
    private RadioImageInfoListener mRadioImageInfoListener = null;

    /**
     * Variable to store object of SettingsServiceEventListener.
     */
    private SettingsServiceEventListener mSettingsEventListener = null;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler = null;

    /**
     * Variable to store object of MediaHmiData.
     */
    private MediaHmiData mMediaHmiData = null;

    /**
     * Variable to store object of RadioHmiData.
     */
    private RadioHmiData mRadioHmiData = null;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mMediaServiceBindSuccess = false;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mRadioServiceBindSuccess = false;
    /**
     * Variable to store service bind reference counter.
     */
    private boolean mMediaServiceBindStatus = false;
    /**
     * Variable to store service bind reference counter.
     */
    private boolean mRadioServiceBindStatus = false;

    /**
     * Variable to store EXT service bind reference counter.
     */
    private boolean mExtServiceBindStatus = false;

    /**
     * Variable to store object of ISiriusxmServiceCallback.
     */
    private ISiriusxmServiceCallback mSiriusxmServiceCallback;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    private SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface = null;

    /**
     * Variable to store service bind reference counter.
     */
    private boolean mSiriusxmServiceBindSuccess = false;
    /**
     * Variable to store service bind reference counter.
     */
    private boolean mSiriusxmServiceBindStatus = false;

    /**
     * Variable to store siriusxm source availability status.
     */
    private boolean mSiriusxmAvailable = false;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    private SiriusxmHmiData mSiriusxmHmiData = null;

    /**
     * Variable to store object of ExternalInputKeyCallback.
     */
    private IExternalInputKeyCallback mIExternalInputKeyCallback;

    /**
     * Variable to store object of ExternalInputKeyCallback.
     */
    private ISiriusxmExternalInputKeyCallback mISiriusxmExternalInputKeyCallback;

    /**
     * Variable to store object of ServiceExternalKeyListener.
     */
    private ServiceExternalKeyListener mServiceExternalKeyListener;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mPopupBindStatus = false;

    /**
     * Variable to store status bar update handler.
     */
    private Handler mVpsStatusHandler;

    /**
     * Variable to store status of VPS early app started.
     */
    private boolean mIsAppEarlyStarted;

    /**
     * Class providing the log writing methods which write callback function logs for Service class.
     */
    private ServiceConnectionLog mRadioServiceConnectionLog = new ServiceConnectionLog(
            LogUtility.MEDIA_HMI_FUNCTION_ID, ServiceInterfaceManager.class.getSimpleName());


    /**
     * Variable to store the object of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of BroadcastReceiver.
     */
    private BroadcastReceiver mEsmBroadcastReceiver;

    /**
     * Variable to check the VPS early app start status.
     */
    private Runnable mVpsStatusRunnable = () -> {
        try {
            if (VehiclePowerServiceManager.getInstance() != null) {
                mIsAppEarlyStarted = VehiclePowerServiceManager.getInstance().normalAppServicesStarted();
                mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_STATUS, mIsAppEarlyStarted);
                if (!mIsAppEarlyStarted) {
                    mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_FALSE);
                    earlyAppStartedCheck(VPS_EARLY_START_STATUS_CHECK_DELAY);
                } else {
                    mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_TRUE);
                    bindModules();
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_INSTANCE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
            mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED);
        }
    };

    /**
     * @brief Service connection object for Media.
     */
    private ServiceConnection mMediaSyncConnection = new ServiceConnection() {
        /**
         * @brief Service connected callback for Media.
         * @param name : name of the component.
         * @param service : service object.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mMediaServiceCallback = IMediaServiceCallback.Stub.asInterface(service);
            try {
                mMediaListener = mServiceEventListener.getMediaServiceListener();
                mMediaSettingsListener = mSettingsEventListener.getMediaSettingsListener();

                mMediaServiceCallback.registerAsyncConnection(mMediaListener);
                mMediaServiceCallback.registerSettingsAsyncConnection(mMediaSettingsListener);

                mMediaHmiServiceInterface.initialize(mMediaServiceCallback.getSyncConnection());
                mMediaHmiSettingsServiceInterface
                        .initialize(mMediaServiceCallback.getSettingsSyncConnection());
                TraceLog.log(TAG, "onServiceConnected: mSiriusxmAvailable " + mSiriusxmAvailable);
                TraceLog.log(TAG, "onServiceConnected: Media Service connection success ");
                mMediaServiceBindSuccess = true;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_BIND_SUCCESS,
                        "Application type : " + getMediaHmiData().getApplicationType());
                notifyServiceReady(true);

            } catch (RemoteException e) {
                TraceLog.exceptionLog("mMediaSyncConnection onServiceConnected: ", e);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for media.
         * @param name : name of the component.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mMediaServiceBindSuccess = false;
            notifyServiceReady(false);

            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_UNBIND,
                    "Application type : " + getMediaHmiData().getApplicationType());
            TraceLog.log(Log.DEBUG, TAG, "onServiceDisconnected: Media Service disconnected ");

            //Re-Binding Media Service
            bindMediaService();
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Service connection object for radio AM/FM.
     */
    private ServiceConnection mRadioSyncConnection = new ServiceConnection() {
        /**
         * @brief Service connected callback for radio.
         * @param name : name of the component.
         * @param service : service object.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mRadioServiceInterface = IRadioServiceInterface.Stub.asInterface(service);
            try {
                mRadioServiceCallback = mRadioEventListener.getRadioServiceListener();
                mRadioAnnouncementCallback = mRadioAnnouncementListener.getRadioAnnouncementListener();
                mRadioImageInfoCallback = mRadioImageInfoListener.getRadioImageInfoCallback();
                mRadioServiceInterface.addTunerCallback(mRadioServiceCallback);
                mRadioServiceInterface.addRadioAnnouncementCallback(mRadioAnnouncementCallback);
                mRadioServiceInterface.addTunerImageCallback(mRadioImageInfoCallback);
                mIExternalInputKeyCallback =
                        mServiceExternalKeyListener.getExternalInputKeyCallback();
                mRadioServiceInterface.addExternalInputKeyCallback(mIExternalInputKeyCallback);
                mRadioHmiServiceInterface.initialize(mRadioServiceInterface);
                getRadioHmiData().setMarketArea(mRadioHmiServiceInterface.getMarketArea());
                setPresetCount();
                TraceLog.log(TAG, "onServiceConnected: Radio Service connection success ");
                mRadioServiceConnectionLog.logOnServiceConnected();
                mRadioServiceBindSuccess = true;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_BIND_SUCCESS,
                        "Application type : " + getMediaHmiData().getApplicationType());
                notifyServiceReady(true);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("mRadioSyncConnection onServiceConnected: ", e);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for radio.
         * @param name : name of the component
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mRadioServiceBindSuccess = false;
            notifyServiceReady(false);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_UNBIND,
                    "Application type : " + getMediaHmiData().getApplicationType());
            TraceLog.log(Log.DEBUG, TAG, "onServiceDisconnected : "
                    + "Radio Service disconnected ");
            mRadioServiceConnectionLog.logOnServiceDisconnected();
            //Re-Binding RadioService
            bindRadioService();
        }
    };

    /**
     * @brief Service connection object for sirius xm.
     */
    private ServiceConnection mSiriusxmSyncConnection = new ServiceConnection() {
        /**
         * @brief Service connected callback for sirius xm.
         * @param name : name of the component.
         * @param service : service object.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_CONNECTION_SUCCESS,
                    "Registering callbacks");
            registerCallback();
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for sirius xm.
         * @param name : name of the component.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mSiriusxmServiceBindSuccess = false;
            mSiriusxmServiceInterface = null;
            notifyServiceReady(false);
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected : "
                    + "Siriusxm Service disconnected ");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_DISCONNECTED,
                    "Application type : " + getMediaHmiData().getApplicationType());
            //Re-Binding SiriusXm Service
            bindSiriusxmService();
        }
    };

    /**
     * @brief Member variable for the instance of extended service manager connection.
     */
    private ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {
        /**
         * @brief This method is called when the the extended service manager is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_SERVICE_CONNECTED, "Application type :"
                    + getMediaHmiData().getApplicationType());
            mExtServiceBindStatus = true;
            onExtendedServiceConnected(service);
        }

        /**
         * @brief This method is called when the extended service manager is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.EXT_SERVICE_DIS_CONNECTED, "Application type :"
                    + getMediaHmiData().getApplicationType());
            mExtServiceBindStatus = false;
            ExternalInputKeyServiceManager.getInstance().onExtendedServiceDisConnected();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Extended service is disconnected");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_UNBIND);
            //Re-Binding Extended Service
            bindExtendedService(mContext);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor of ServiceInterfaceManager.
     */
    private ServiceInterfaceManager() {
        HandlerThread workerThread = new HandlerThread(getClass().getName(),
                Process.THREAD_PRIORITY_BACKGROUND);
        workerThread.start();
        mVpsStatusHandler = new Handler(workerThread.getLooper());
        TraceLog.log(Log.INFO, MediaConstants.TAG, "ServiceInterfaceManager_created");
        mMediaHmiData = new MediaHmiData();
        mRadioHmiData = new RadioHmiData();
        mMediaHmiServiceInterface = new MediaHmiServiceInterface(mMediaHmiData);
        mMediaHmiSettingsServiceInterface = new MediaHmiSettingsServiceInterface(mMediaHmiData);
        mRadioHmiServiceInterface = new RadioHmiServiceInterface(mRadioHmiData);
        mSiriusxmHmiData = new SiriusxmHmiData();
        mSiriusxmHmiServiceInterface = new SiriusxmHmiServiceInterface(mSiriusxmHmiData);
        mServiceEventManager = new ServiceEventManager();
        mServiceEventHandler = new ServiceEventHandler(mServiceEventManager);
        mServiceEventListener = new ServiceEventListener(mServiceEventHandler, mMediaHmiData);
        mSettingsEventListener = new SettingsServiceEventListener(mServiceEventHandler);
        mRadioEventListener = new RadioEventListener(mServiceEventHandler);
        mRadioAnnouncementListener = new RadioAnnouncementListener(mServiceEventHandler);
        mRadioImageInfoListener = new RadioImageInfoListener(mServiceEventHandler);
        mSiriusxmEventListener = new SiriusxmEventListener(mServiceEventHandler);
        mServiceExternalKeyListener = new ServiceExternalKeyListener(mServiceEventHandler);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        // Setting the handler for hardkey operations
        ExternalInputKeyServiceManager.getInstance().setServiceEventHandler(mServiceEventHandler);
        IsmManager.getInstance().setServiceEventHandler(mServiceEventHandler);

    }

    /**
     * @brief This method is used to register is callback for siriusxmservice.
     */
    private void registerCallback() {
        final Handler handler = new Handler();
        handler.post(() -> new Thread(() -> {
            try {
                if (mSiriusxmServiceInterface != null) {
                    mSiriusxmServiceCallback = mSiriusxmEventListener.getSiriusxmServiceListener();
                    mSiriusxmServiceInterface.addTunerCallback(mSiriusxmServiceCallback);
                    mISiriusxmExternalInputKeyCallback = mServiceExternalKeyListener
                            .getSiriusxmExternalInputKeyCallback();
                    mSiriusxmServiceInterface.addExternalInputKeyCallback(mISiriusxmExternalInputKeyCallback);
                    mSiriusxmHmiServiceInterface.initialize(mSiriusxmServiceInterface);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_CONNECTION_SUCCESS,
                            "Application type : " + getMediaHmiData().getApplicationType());
                    TraceLog.log(TAG, "onServiceConnected: Siriusxm Service connection success ");
                    mSiriusxmServiceBindSuccess = true;
                    notifyServiceReady(true);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, "SiriusxmServiceInterface is null");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("mSiriusxmSyncConnection onServiceConnected: ", e);
            }
        }).start());
    }

    /**
     * @brief Method to notify service ready
     */
    private void notifyServiceReady(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "TESTING : Bind_status : mMediaServiceBindSuccess"
                + mMediaServiceBindSuccess);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "TESTING : Bind_status : mRadioServiceBindSuccess"
                + mRadioServiceBindSuccess);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "TESTING : Bind_status : mSiriusxmServiceBindSuccess"
                + mSiriusxmServiceBindSuccess);
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_BIND_STATUS, "BIND STATUS MEDIA_SRV"
                + mMediaServiceBindStatus + "RADIO_SRV" + mRadioServiceBindStatus + " SXM_SRV"
                + mSiriusxmServiceBindStatus);
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_BIND_STATUS, "BIND SUCCESS MEDIA_SRV"
                + mMediaServiceBindSuccess + "RADIO_SRV" + mRadioServiceBindSuccess + " SXM_SRV"
                + mSiriusxmServiceBindSuccess);
        String sxmStatus = "";
        if (status) {
            if (mMediaServiceBindSuccess && mRadioServiceBindSuccess && mSiriusxmServiceBindSuccess) {
                if (mMediaHmiServiceInterface.isMediaServiceReady()) {
                    Message msg = mServiceEventHandler.obtainMessage(
                            MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY,
                            true);
                    mServiceEventHandler.sendMessage(msg);
                    sxmStatus = "Service Ready";
                    TraceLog.log(Log.INFO, TAG, "aidl notify service ready after sxm bind success");
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, sxmStatus);
            } else if (mMediaServiceBindSuccess && mRadioServiceBindSuccess) {
                if (mMediaHmiServiceInterface.isMediaServiceReady()) {
                    VehicleConfig vehicleConfig = mMediaHmiServiceInterface.getVehicleConfiguration();
                    if (vehicleConfig != null) {
                        mSiriusxmAvailable = vehicleConfig.getSiriusxmPresence();
                        getSiriusHmiData().setSirirusxmPresence(mSiriusxmAvailable);
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "TESTING : notifyServiceReady_mSiriusxmAvailable"
                                + mSiriusxmAvailable);
                        TraceLog.log(Log.INFO, TAG, "SiriusXM ServiceInterfaceManager-bind -mSiriusxmAvailable  "
                                + mSiriusxmAvailable);
                        sxmStatus = "SiriusxmAvailable " + mSiriusxmAvailable;
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, sxmStatus);
                        if (!mSiriusxmAvailable) {
                            Message msg = mServiceEventHandler.obtainMessage(
                                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, true);
                            mServiceEventHandler.sendMessage(msg);
                        } else {
                            bindSiriusxmService();
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfig is null");
                    }
                }
            } else if (!mMediaServiceBindStatus || !mRadioServiceBindStatus) {
                sxmStatus = "MediaService and RadioService bind";
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, sxmStatus);
                if (!mMediaServiceBindStatus) {
                    bindMediaService();
                } else {
                    TraceLog.log(Log.INFO, TAG, "bindMediaService not called");
                }

                if (!mRadioServiceBindStatus) {
                    bindRadioService();
                } else {
                    TraceLog.log(Log.INFO, TAG, "bindRadioService not called");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "bindMediaService and bindRadioService not called");
            }
        } else {
            sxmStatus = "Service Ready sent with false status";
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, sxmStatus);
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY, false);
            mServiceEventHandler.sendMessage(msg);
        }
        TraceLog.log(Log.INFO, TAG, sxmStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the singleton instance of service interface class.
     * @return ServiceInterfaceManager : Service interface manager singleton instance.
     */
    public static ServiceInterfaceManager getInstance() {
        TraceLog.entryLog();

        ServiceInterfaceManager result = sServiceInterfaceManager;
        if (result == null) {
            synchronized (MUTEX) {
                result = sServiceInterfaceManager;
                if (result == null) {
                    sServiceInterfaceManager = result = new ServiceInterfaceManager();
                }
            }
        }
        TraceLog.exitLog();
        return result;
    }


    /**
     * @brief  Method for getServiceEventManager.
     * @return ServiceEventManager : Service event manager instance.
     */
    public ServiceEventManager getServiceEventManager() {
        return mServiceEventManager;
    }

    /**
     * @brief  Method return the media service interface.
     * @return MediaHmiServiceInterface : media hmi service interface.
     */
    public MediaHmiServiceInterface getMediaHmiServiceInterface() {
        return mMediaHmiServiceInterface;
    }

    /**
     * @brief  Method return the media settings service interface.
     * @return MediaHmiSettingsServiceInterface : media hmi settings service interface.
     */
    public MediaHmiSettingsServiceInterface getMediaHmiSettingsServiceInterface() {
        return mMediaHmiSettingsServiceInterface;
    }

    /**
     * @brief  Method return the radio service interface.
     * @return MediaHmiServiceInterface : media hmi service interface.
     */
    public RadioHmiServiceInterface getRadioHmiServiceInterface() {
        return mRadioHmiServiceInterface;
    }

    /**
     * @brief  Method return the radio service interface.
     * @return MediaHmiServiceInterface : media hmi service interface.
     */
    public SiriusxmHmiServiceInterface getSiriusxmHmiServiceInterface() {
        return mSiriusxmHmiServiceInterface;
    }

    /**
     * @brief  Method return radio hmi data instance.
     * @return RadioHmiData : radio hmi data instance.
     */
    public RadioHmiData getRadioHmiData() {
        return mRadioHmiData;
    }

    /**
     * @brief  Method return media hmi data instance.
     * @return MediaHmiData : media hmi data instance.
     */
    public MediaHmiData getMediaHmiData() {
        return mMediaHmiData;
    }

    /**
     * @brief  Method to return Siriusxm hmi data instance.
     * @return SiriusxmHmiData : Siriusxm hmi data instance.
     */
    public SiriusxmHmiData getSiriusHmiData() {
        return mSiriusxmHmiData;
    }

    /**
     * @brief  Method to return Siriusxm service interface instance.
     * @return ISiriusxmServiceInterface : Siriusxm service interface instance.
     */
    public ISiriusxmServiceInterface getSiriusxmServiceInterface() {
        return mSiriusxmServiceInterface;
    }

    /**
     * @brief Method to bind media service.
     * @param context : context object.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mMediaHmiServiceInterface != null) {
            mMediaHmiServiceInterface.setContext(mContext);
        }
        bindExtendedService(context);
        registerEsmFwReceiver();
        IsmManager.getInstance().bindService(mContext);
        MediaSmartKeyboardManager.getInstance().connectToService(context,
                mMediaHmiData.getApplicationType());

        boolean isServiceReady = mMediaHmiData.isServiceReady();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_BIND_SERVICE_READY,
                "Application type :" + getMediaHmiData().getApplicationType()
                        + "isServiceReady : " + isServiceReady);
        TraceLog.log(Log.INFO, TAG, "isServiceReady : " + isServiceReady);
        if (isServiceReady) {
            notifyServiceReady(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to register ESM FwService Receiver.
     */
    public void registerEsmFwReceiver() {
        TraceLog.entryLog();
        if (mContext != null && mEsmBroadcastReceiver == null) {
            IntentFilter intent = new IntentFilter();
            intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
            intent.addAction(Const.ESM_REBOOT_ACTION_INTENT);
            mEsmBroadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    TraceLog.entryLog();
                    fwServiceCrashReceiver(intent);
                    TraceLog.exitLog();
                }
            };
            mContext.registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                    null);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MGR_RGSTR_ESM_BRCVR);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mContext is null or mEsmBroadcastReceiver is not null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind media service.
     */
    public void unbindService() {
        TraceLog.entryLog();
        if (mContext != null) {
            if (mEsmBroadcastReceiver != null) {
                mContext.unregisterReceiver(mEsmBroadcastReceiver);
                mEsmBroadcastReceiver = null;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MGR_UNRGSTR_ESM_BRCVR);
            } else {
                TraceLog.log(Log.WARN, TAG, "mEsmBroadcastReceiver object is null");
            }
            if (mExtServiceBindStatus) {
                mContext.unbindService(mExtSrvMgrConnection);
                mExtServiceBindStatus = false;
                mLogUtility.info(MediaHmiLogIds.EXT_UNBIND);
            }
            unbindMediaService();
            unbindRadioService();
            unbindSiriusxmService();
        } else {
            TraceLog.log(Log.WARN, TAG, "context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unbind media service.
     */
    private void unbindMediaService() {
        TraceLog.entryLog();
        if (mMediaServiceBindStatus) {
            if (mMediaServiceCallback != null) {
                try {
                    mMediaServiceCallback.unRegisterAsyncConnection(mMediaListener);
                    mMediaServiceCallback.unRegisterSettingsSyncConnection(mMediaSettingsListener);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("unBindService Media Service : ", e);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mMediaServiceCallback is null");
            }
            try {
                mContext.unbindService(mMediaSyncConnection);
                mMediaServiceBindStatus = false;
                mMediaServiceBindSuccess = false;
                getMediaHmiData().setServiceReady(false);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_MEDIA_SERVICE_UNBIND,
                        mMediaServiceBindSuccess);
                TraceLog.log(TAG, "mMediaSyncConnection unbindSuccess");
            } catch (IllegalArgumentException e) {
                TraceLog.exceptionLog("unBindService Media Service  unbindService: ", e);
            }
        } else {
            TraceLog.log(TAG, "mMediaSyncConnection object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unbind radio service.
     */
    private void unbindRadioService() {
        TraceLog.entryLog();
        if (mRadioServiceBindStatus) {
            if (mRadioServiceInterface != null) {
                try {
                    mRadioServiceInterface.removeTunerCallback(mRadioServiceCallback);
                    mRadioServiceInterface.removeRadioAnnouncementCallback(mRadioAnnouncementCallback);
                    mRadioServiceInterface.removeExternalInputKeyCallback(mIExternalInputKeyCallback);
                    mRadioServiceInterface.removeTunerImageCallback(mRadioImageInfoCallback);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("unBindService Radio Service : ", e);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mRadioServiceInterface is null");
            }
            try {
                mContext.unbindService(mRadioSyncConnection);
                mRadioServiceBindStatus = false;
                mRadioServiceBindSuccess = false;
                getMediaHmiData().setServiceReady(false);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_RADIO_SERVICE_UNBIND,
                        mRadioServiceBindSuccess);
                TraceLog.log(TAG, "mRadioSyncConnection unbindSuccess");
            } catch (IllegalArgumentException e) {
                TraceLog.exceptionLog("unBindService Radio Service : ", e);
            }
        } else {
            TraceLog.log(TAG, "mRadioSyncConnection object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unbind sxm service.
     */
    private void unbindSiriusxmService() {
        TraceLog.entryLog();
        if (mSiriusxmServiceBindStatus) {
            if (mSiriusxmServiceInterface != null) {
                try {
                    mSiriusxmServiceInterface.removeTunerCallback(mSiriusxmServiceCallback);
                    mSiriusxmServiceInterface.removeExternalInputKeyCallback(mISiriusxmExternalInputKeyCallback);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("unBindService SiriusXm Service : ", e);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mSiriusxmServiceInterface is null");
            }
            try {
                mContext.unbindService(mSiriusxmSyncConnection);
                mSiriusxmServiceBindStatus = false;
                mSiriusxmServiceBindSuccess = false;
                mSiriusxmServiceInterface = null;
                getMediaHmiData().setServiceReady(false);
                TraceLog.log(TAG, "mSiriusxmSyncConnection unbindSuccess");
            } catch (IllegalArgumentException e) {
                TraceLog.exceptionLog("unBindService SiriusXm Service : ", e);
            }
        } else {
            TraceLog.log(TAG, "mSiriusxmSyncConnection object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind popup service.
     * @param context : Instance of Context.
     */
    private void bindExtendedService(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            try {
                Intent intentExtService = new Intent(Const.ESM_PACKAGE);
                intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                if (context.bindService(intentExtService, mExtSrvMgrConnection, Context.BIND_AUTO_CREATE)) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Extended service binding success");
                    mExtServiceBindStatus = true;
                    mLogUtility.info(MediaHmiLogIds.EXT_BIND_SUCCESS,
                            "Application type : " + getMediaHmiData().getApplicationType());
                } else {
                    mLogUtility.info(MediaHmiLogIds.EXT_BIND_FAILED,
                            "Application type : " + getMediaHmiData().getApplicationType());
                }
            } catch (SecurityException exception) {
                TraceLog.exceptionLog("bindExtendedService ", exception);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "context null bind popup service");
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to get popup service bind status.
     * @return boolean : Popup bind status.
     */
    public boolean getPopupBindStatus() {
        if (!mPopupBindStatus) {
            bindExtendedService(mContext);
        }
        return mPopupBindStatus;
    }

    /**
     * @brief Method to bind SiriusxmService.
     */
    public void bindSiriusxmService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BIND_SERVICE_APPLICATION_TYPE,
                "bindSiriusxmService Application type :" + getMediaHmiData().getApplicationType());
        if (mContext != null && mIsAppEarlyStarted) {
            mLogUtility.info(DabHmiLogIds.SERVICE_BIND_TYPE, "SiriusxmService");
            Intent intentSiriusxm = new Intent(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME);
            intentSiriusxm.setClassName(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME,
                    SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);
            mSiriusxmServiceBindStatus = mContext.bindService(intentSiriusxm, mSiriusxmSyncConnection, Context
                    .BIND_AUTO_CREATE);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BIND_STATUS, mSiriusxmServiceBindStatus);
        } else {
            mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_SXM,
                    "Application type : " + getMediaHmiData().getApplicationType());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind extended service manager.
     */
    private void onExtendedServiceConnected(IBinder binder) {
        TraceLog.entryLog();
        if (binder != null) {
            ExtSrvManager.setBinder(binder);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_BIND_SUCCESS,
                    "Application type : " + getMediaHmiData().getApplicationType());
            connectToVehiclePowerService(ExtSrvManager.getInstance());
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_MANAGER_EXT_SRV_MGR_NOT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehiclePowerService
     * @param extSrvManager : extended service param
     */
    private void connectToVehiclePowerService(ExtSrvManager extSrvManager) {
        TraceLog.entryLog();
        if (extSrvManager != null) {
            IBinder vehiclePowerService = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            if (vehiclePowerService != null) {
                mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_SUBSCRIBE_SUCCESS);
                VehiclePowerServiceManager.setBinder(vehiclePowerService);
                earlyAppStartedCheck(RadioConstants.ZERO_VALUE);
            } else {
                mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_CONNECTION_FAILED);
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.ESM_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the earlyAppStarted from VPS
     * @param delay : time intervel
     */
    private void earlyAppStartedCheck(int delay) {
        mVpsStatusHandler.removeCallbacks(mVpsStatusRunnable);
        mVpsStatusHandler.postDelayed(mVpsStatusRunnable, delay);
    }

    /**
     * @brief Method for Set preset count
     */
    public void setPresetCount() {
        int mPresetCount = mRadioHmiServiceInterface.getPresetCount();
        if (mPresetCount == RadioConstants.ZERO_VALUE) {
            getRadioHmiData().setInitialVisibleCount(mRadioHmiServiceInterface.getMarketType(), mContext);
        } else {
            getRadioHmiData().setInitialVisibleCount(mPresetCount);
        }
    }

    /**
     * @brief Method to bindModules
     */
    private void bindModules() {
        mVpsStatusHandler.removeCallbacks(mVpsStatusRunnable);
        bindMediaService();
        bindRadioService();
        IBinder externalKeyInputServiceBinder = ExtSrvManager.getInstance()
                .getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        ExternalInputKeyServiceManager.getInstance().setEikServiceBinder(externalKeyInputServiceBinder);
        ExternalInputKeyServiceManager.getInstance().onExtendedServiceConnected();

        IBinder popupServiceBinder = ExtSrvManager.getInstance()
                .getService(Const.POPUP_SERVICE);
        MediaPopupManager.getInstance().setPopupServiceBinder(popupServiceBinder, mContext);
        mPopupBindStatus = true;
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has ESM_SERVICE");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.ESM_SERVICE);
                    IBinder binder = bundle.getBinder(Const.ESM_SERVICE);
                    ExtSrvManager.setBinder(binder);
                }
                if (intent.hasExtra(Const.POPUP_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has POPUP_SERVICE");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.POPUP_SERVICE);
                    IBinder binder = bundle.getBinder(Const.POPUP_SERVICE);
                    MediaPopupManager.getInstance().setPopupServiceBinder(binder, mContext);
                    mPopupBindStatus = true;
                }
                if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
                    TraceLog.log(Log.INFO, TAG, "intent has EXTERNAL_INPUT_KEY_SERVICE");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.EXTERNAL_INPUT_KEY_SERVICE);
                    IBinder binder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                    ExternalInputKeyServiceManager.getInstance().setEikServiceBinder(binder);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind media service.
     */
    public void bindMediaService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BIND_SERVICE_APPLICATION_TYPE,
                "bindMediaService Application type :" + getMediaHmiData().getApplicationType());
        if (mContext != null && mIsAppEarlyStarted) {
            mLogUtility.info(DabHmiLogIds.SERVICE_BIND_TYPE, "MediaService");
            //Intent is created and then bind to the Media service.
            Intent intentMedia = new Intent(MediaConstants.TAG_MEDIA_SERVICE_PACKAGE_NAME);
            intentMedia.setClassName(MediaConstants.TAG_MEDIA_SERVICE_PACKAGE_NAME,
                    MediaConstants.TAG_MEDIA_SERVICE_CLASS_NAME);
            mMediaServiceBindStatus = mContext.bindService(intentMedia,
                    mMediaSyncConnection, Context.BIND_AUTO_CREATE);
        } else {
            mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_MEDIA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind radio service.
     */
    public void bindRadioService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BIND_SERVICE_APPLICATION_TYPE,
                "bindRadioService Application type :" + getMediaHmiData().getApplicationType());
        if (mContext != null && mIsAppEarlyStarted) {
            mLogUtility.info(DabHmiLogIds.SERVICE_BIND_TYPE, "RadioService");
            //Intent is created and then bind to the Radio service.
            Intent intentRadio = new Intent(RadioConstants.RADIO_SERVICE_PACKAGE_NAME);
            intentRadio.setClassName(RadioConstants.RADIO_SERVICE_PACKAGE_NAME,
                    RadioConstants.RADIO_SERVICE_CLASS_NAME);
            mRadioServiceBindStatus = mContext.bindService(intentRadio,
                    mRadioSyncConnection, Context.BIND_AUTO_CREATE);
        } else {
            mLogUtility.info(MediaHmiLogIds.VEHICLE_POWER_SERVICE_EARLY_APP_START_FAILED_RADIO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get service handler.
     * @return ServiceEventHandler : Return service handler
     */
    public ServiceEventHandler getServiceHandler() {
        return mServiceEventHandler;
    }
}