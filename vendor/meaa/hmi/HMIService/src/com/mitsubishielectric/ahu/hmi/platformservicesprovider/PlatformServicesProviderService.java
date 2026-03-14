/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.platformservicesprovider;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DRIVER_DISTRACTION_CONTROL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ISM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ISM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;


/**
 * Created by artur.menchenko@globallogic.com on 5/27/19.
 */
public class PlatformServicesProviderService extends Service {

    private static final String TAG = PlatformServicesProviderService.class.getSimpleName();
    private static final boolean DEBUG = false;

    private static final int CONNECT_SERVICES_DELAY = 50; //ms
    private static final int MSG_STOP_HANDLER_THREAD = 1 << 2;
    private static final String SYSTEM_SETTINGS_SERVICE_BINDER_TYPE = "binderType";
    private static final int SYSTEM_SETTINGS_SERVICE_DEFAULT_BUNDLE_INT_VALUE = 0;
    private static final String APP_SERVICE_RESTARTED_ACTION = "com.mitsubishielectric.ahu.fw.action.FwServiceReboot";
    private static final String DEVICE_MANAGER_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice";
    private final String TBM_SERVICE_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.tbm";
    private final String TBM_SERVICE_CLASS =
            TBM_SERVICE_PACKAGE + ".TbmService";
    private final String LID_DATA_PROVIDER_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.fcacarservice";
    private final String LID_DATA_PROVIDER_CLASS =
            LID_DATA_PROVIDER_PACKAGE +".LidDataProviderService";

    private PlatformServicesProviderServiceImpl mServiceImpl =
            new PlatformServicesProviderServiceImpl();
    private final AtomicBoolean mIsLastModeReady = new AtomicBoolean();

    private enum ServiceState {
        DISCONNECTED,
        CONNECTING,
        CONNECTED
    }

    enum ServiceType {
        ISM, ESM, VPM, DDC, FFS, Popup, PersonalAccount, VehicleConfig, SystemSettings,
        ExternalInputKey, AudioManager, DeviceManager, CpuCom, TbmErrorsService, LidDataProvider
    }

    private ServiceState mISMServiceState = ServiceState.DISCONNECTED;
    private ServiceState mESMServiceState = ServiceState.DISCONNECTED;
    private ServiceState mVPMServiceState = ServiceState.DISCONNECTED;
    private ServiceState mDDCServiceState = ServiceState.DISCONNECTED;
    private ServiceState mPopupServiceState = ServiceState.DISCONNECTED;
    private ServiceState mFSSConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mPersonalAccountConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mAudioManagerConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mDeviceManagerConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mVehicleConfigServiceConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mSystemSettingsServiceConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mExternalInputKeyServiceConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mCpuComServiceState = ServiceState.DISCONNECTED;
    private ServiceState mTbmErrorsServiceConnectionState = ServiceState.DISCONNECTED;
    private ServiceState mLidDataProviderState = ServiceState.DISCONNECTED;

    private Handler mHandler;
    private HandlerThread mHandlerThread;

    @Override
    public void onCreate() {
        super.onCreate();
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            GLog.d(TAG, "init()");
        }
        initHandler();
        registerAppServiceRestartBroadcastReceiver();
        mHandler.post(this::initializeServiceConnections);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mServiceImpl.asBinder();
    }

    private boolean isAllServicesConnected() {
        return mESMServiceState == ServiceState.CONNECTED &&
                mVPMServiceState == ServiceState.CONNECTED &&
                mISMServiceState == ServiceState.CONNECTED &&
                mPopupServiceState == ServiceState.CONNECTED &&
                mFSSConnectionState == ServiceState.CONNECTED &&
                mDDCServiceState == ServiceState.CONNECTED &&
                mAudioManagerConnectionState == ServiceState.CONNECTED &&
                mDeviceManagerConnectionState == ServiceState.CONNECTED &&
                mPersonalAccountConnectionState == ServiceState.CONNECTED &&
                mSystemSettingsServiceConnectionState == ServiceState.CONNECTED &&
                mExternalInputKeyServiceConnectionState == ServiceState.CONNECTED &&
                mVehicleConfigServiceConnectionState == ServiceState.CONNECTED &&
                mCpuComServiceState == ServiceState.CONNECTED &&
                mTbmErrorsServiceConnectionState == ServiceState.CONNECTED &&
                mLidDataProviderState == ServiceState.CONNECTED;
    }

    private void connectToAm() {
        if (DEBUG) GLog.d(TAG, "connectToAm() called");
        if (mESMServiceState != ServiceState.CONNECTED) {
            mAudioManagerConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        final IBinder binder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
        if (DEBUG) GLog.d(TAG, "connectToAm() called, binder = " + binder);
        if (binder != null) {
            mServiceImpl.setBinder(binder, ServiceType.AudioManager);
            mAudioManagerConnectionState = ServiceState.CONNECTED;
        } else {
            mAudioManagerConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private void initializeServiceConnections() {
        if (isAllServicesConnected()) {
            return;
        }
        initHandler();
        if (mESMServiceState == ServiceState.DISCONNECTED) {
            mESMServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToEsmService);
        }
        if (mVPMServiceState == ServiceState.DISCONNECTED) {
            mVPMServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToVPM);
        }
        if (mISMServiceState == ServiceState.DISCONNECTED) {
            mISMServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToISMService);
        }
        if (mDDCServiceState == ServiceState.DISCONNECTED) {
            mDDCServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToDdc);
        }
        if (mPopupServiceState == ServiceState.DISCONNECTED) {
            mPopupServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToPopupService);
        }
        if (mFSSConnectionState == ServiceState.DISCONNECTED) {
            mFSSConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToFSService);
        }
        if (mPersonalAccountConnectionState == ServiceState.DISCONNECTED) {
            mPersonalAccountConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToPersonalAccountService);
        }
        if (mVehicleConfigServiceConnectionState == ServiceState.DISCONNECTED) {
            mVehicleConfigServiceConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToVehicleConfigService);
        }
        if (mSystemSettingsServiceConnectionState == ServiceState.DISCONNECTED) {
            mSystemSettingsServiceConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToSystemSettingsService);
        }
        if (mExternalInputKeyServiceConnectionState == ServiceState.DISCONNECTED) {
            mExternalInputKeyServiceConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToExternalInputKeyService);
        }
        if (mAudioManagerConnectionState == ServiceState.DISCONNECTED) {
            mAudioManagerConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToAm);
        }
        if (mDeviceManagerConnectionState == ServiceState.DISCONNECTED) {
            mDeviceManagerConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToDeviceManager);
        }
        if (mCpuComServiceState == ServiceState.DISCONNECTED) {
            mCpuComServiceState = ServiceState.CONNECTING;
            mHandler.post(this::connectToCpuComService);
        }
        if (mTbmErrorsServiceConnectionState == ServiceState.DISCONNECTED) {
            mTbmErrorsServiceConnectionState = ServiceState.CONNECTING;
            mHandler.post(this::connectToTbmErrorsService);
        }
        if (mLidDataProviderState == ServiceState.DISCONNECTED) {
            mLidDataProviderState = ServiceState.CONNECTING;
            mHandler.post(this::connectToLidDataProvider);
        }
        if (!isAllServicesConnected()) {
            mHandler.postDelayed(
                    this::initializeServiceConnections, CONNECT_SERVICES_DELAY);
        } else {
            tearDownHandler();
        }
    }

    private boolean isServiceRunning(String serviceName) {
        if (mVPMServiceState != ServiceState.CONNECTED) {
            return false;
        }
        try {
            boolean isRun = VehiclePowerServiceManager.getInstance().isServiceStarted(serviceName);
            if (DEBUG) GLog.d(TAG, String.format("Service %s running: %b", serviceName, isRun));
            return isRun;
        } catch (RemoteException e) {
            GLog.w(TAG, e.getLocalizedMessage());
        }
        return false;
    }

    private void connectToEsmService() {
        Intent esmBindIntent = new Intent();
        esmBindIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        if (isServiceRunning(ESM_SERVICE)) {
            mESMServiceState = ServiceState.DISCONNECTED;
        }
        boolean isBound = getApplicationContext().bindService(esmBindIntent, new ServiceConnection() {
            public void onServiceConnected(ComponentName name, IBinder binder) {
                if (binder == null) {
                    if (DEBUG) GLog.w(TAG, "ESM service binder is null");
                    mESMServiceState = ServiceState.DISCONNECTED;
                    return;
                }
                ExtSrvManager.setBinder(binder);
                mServiceImpl.setBinder(binder, ServiceType.ESM);
                if (DEBUG) GLog.d(TAG, "ESM service connected");
                mESMServiceState = ServiceState.CONNECTED;
            }

            public void onServiceDisconnected(ComponentName name) {
                mESMServiceState = ServiceState.CONNECTING;
                if (DEBUG) GLog.d(TAG, "ESM service disconnected");
                mServiceImpl.setBinder(null, ServiceType.ESM);
                //Re-connect ESM dependent services
                mDDCServiceState = ServiceState.DISCONNECTED;
                mVPMServiceState = ServiceState.DISCONNECTED;
                mPopupServiceState = ServiceState.DISCONNECTED;
                mHandler.post(() -> initializeServiceConnections());
            }

            @Override
            public void onBindingDied(ComponentName name) {
                mESMServiceState = ServiceState.DISCONNECTED;
                if (DEBUG) GLog.d(TAG, "ESM service disconnected");
                mServiceImpl.setBinder(null, ServiceType.ESM);
                //Re-connect ESM dependent services
                mDDCServiceState = ServiceState.DISCONNECTED;
                mVPMServiceState = ServiceState.DISCONNECTED;
                mPopupServiceState = ServiceState.DISCONNECTED;
                mVehicleConfigServiceConnectionState = ServiceState.DISCONNECTED;
                mHandler.post(() -> initializeServiceConnections());
            }
        }, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mESMServiceState = ServiceState.DISCONNECTED;
        }
    }

    private void connectToDeviceManager() {
        if (DEBUG) GLog.d(TAG, "connectToDeviceManager()");
        if (!isServiceRunning(DMS_SERVICE)) {
            mDeviceManagerConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        final Intent intent = new Intent();
        intent.setClassName(DEVICE_MANAGER_PACKAGE_NAME, DMS_SERVICE);
        boolean isBound = getApplicationContext().bindService(intent, new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                if (DEBUG) GLog.d(TAG, "DM Connected");
                if (iBinder == null) {
                    mDeviceManagerConnectionState = ServiceState.DISCONNECTED;
                    return;
                }
                mServiceImpl.setBinder(iBinder, ServiceType.DeviceManager);
                mDeviceManagerConnectionState = ServiceState.CONNECTED;
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {
                if (DEBUG) GLog.d(TAG, "DM Disconnected");
                mDeviceManagerConnectionState = ServiceState.DISCONNECTED;
                mServiceImpl.setBinder(null, ServiceType.DeviceManager);
            }
        }, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mDeviceManagerConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private void connectToTbmErrorsService() {
        if (DEBUG) GLog.d(TAG, "connectToTbmErrorsService()");
        if (!mIsLastModeReady.get() || !isServiceRunning(TBM_SERVICE_CLASS)) {
            mTbmErrorsServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        ComponentName componentName = new ComponentName(TBM_SERVICE_PACKAGE, TBM_SERVICE_CLASS);
        Intent intent = new Intent();
        intent.setComponent(componentName);
        boolean serviceStatus = getApplicationContext().bindService(intent, new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                GLog.d(TAG, "TbmErrorsService has successfully connected");
                if (service == null) {
                    mTbmErrorsServiceConnectionState = ServiceState.DISCONNECTED;
                    return;
                }
                mServiceImpl.setBinder(service, ServiceType.TbmErrorsService);
                mTbmErrorsServiceConnectionState = ServiceState.CONNECTED;
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                GLog.d(TAG, "TbmErrorsService Disconnected");
                mTbmErrorsServiceConnectionState = ServiceState.DISCONNECTED;
                mServiceImpl.setBinder(null, ServiceType.TbmErrorsService);
            }
        }, Context.BIND_EXTERNAL_SERVICE);
        if (!serviceStatus) {
            mTbmErrorsServiceConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private void subscribeLastMode(IInfotainmentStateManagerService service) {
        try {
            GLog.d(TAG, "subscribeLastMode()");
            service.subscribeHmiLastModeReady(new IHmiLastModeReadyListener.Stub() {
                @Override
                public void notifyLastModeReady() {
                    GLog.d(TAG, "lastModeReady()");
                    mIsLastModeReady.set(true);
                }
            });
        } catch (RemoteException e) {
            GLog.d(TAG, "subscribeHmiLastModeReady() failed");
        }
    }

    private void connectToFSService() {
        if (DEBUG) GLog.d(TAG, "connectToFSService()");
        if (mVPMServiceState != ServiceState.CONNECTED) {
            mFSSConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        if (!isServiceRunning(FEATURE_SET_SERVICE_CLASS_NAME)) {
            mFSSConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        final Intent featureSetServiceIntent = new Intent();
        featureSetServiceIntent.setClassName(
                FEATURE_SET_SERVICE_PACKAGE, FEATURE_SET_SERVICE_CLASS_NAME);
        boolean isBound = getApplicationContext().bindService(featureSetServiceIntent,
                mFeatureSetServiceConnection, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mFSSConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private ServiceConnection mFeatureSetServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (DEBUG) GLog.d(TAG, "FeatureSetService: onServiceConnected()");
            mServiceImpl.setBinder(binder, ServiceType.FFS);
            mFSSConnectionState = ServiceState.CONNECTED;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (DEBUG) GLog.d(TAG, "FeatureSetService: onServiceDisconnected()");
            mFSSConnectionState = ServiceState.CONNECTING;
            mServiceImpl.setBinder(null, ServiceType.FFS);
        }

        @Override
        public void onBindingDied(ComponentName name) {
            if (DEBUG) GLog.d(TAG, "FeatureSetService: onBindingDied()");
            mFSSConnectionState = ServiceState.DISCONNECTED;
            mServiceImpl.setBinder(null, ServiceType.FFS);
        }
    };

    private void connectToPersonalAccountService() {
        if (DEBUG) GLog.d(TAG, "connectToPersonalAccountService()");
        if (mVPMServiceState != ServiceState.CONNECTED) {
            mPersonalAccountConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        String serviceName = PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME +
                PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME;
        if (!isServiceRunning(serviceName)) {
            mPersonalAccountConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        final Intent profileServiceIntent = new Intent();
        profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
        profileServiceIntent.setClassName(PersonalAccountListenerConstants
                .PROFILE_SERVICE_PACKAGE_NAME, PersonalAccountListenerConstants
                .PROFILE_SERVICE_PACKAGE_NAME + PersonalAccountListenerConstants
                .PROFILE_SERVICE_CLASS_NAME);
        profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
        boolean isBound = getApplicationContext().bindService(profileServiceIntent,
                mPersonalAccountServiceConnection, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mPersonalAccountConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private ServiceConnection mPersonalAccountServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (DEBUG) GLog.d(TAG, "PersonalAccountService: onServiceConnected()");
            mServiceImpl.setBinder(binder, ServiceType.PersonalAccount);
            mPersonalAccountConnectionState = ServiceState.CONNECTED;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (DEBUG) GLog.d(TAG, "PersonalAccountService: onServiceDisconnected()");
            mPersonalAccountConnectionState = ServiceState.CONNECTING;
            mServiceImpl.setBinder(null, ServiceType.PersonalAccount);
        }

        @Override
        public void onBindingDied(ComponentName name) {
            if (DEBUG) GLog.d(TAG, "PersonalAccountService: onBindingDied()");
            mPersonalAccountConnectionState = ServiceState.DISCONNECTED;
            mServiceImpl.setBinder(null, ServiceType.PersonalAccount);
        }
    };

    private void connectToISMService() {
        if (mVPMServiceState != ServiceState.CONNECTED) {
            //If VPM is not connected yet, there is no way we can check ISM service presence
            //thus try again later.
            mISMServiceState = ServiceState.DISCONNECTED;
            return;
        }

        if (!isServiceRunning(ISM_SERVICE)) {
            mISMServiceState = ServiceState.DISCONNECTED;
            return;
        }

        Intent ismBindIntent = new Intent();
        ismBindIntent.setClassName(ISM_PACKAGE, ISM_SERVICE);
        boolean isBound = getApplicationContext().bindService(ismBindIntent, new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                if (DEBUG) GLog.d(TAG, "ISM service connected");

                if (iBinder == null) {
                    GLog.w(TAG, "ISM service binder is null");
                    mISMServiceState = ServiceState.DISCONNECTED;
                    return;
                }
                mServiceImpl.setBinder(iBinder, ServiceType.ISM);
                mISMServiceState = ServiceState.CONNECTED;
                subscribeLastMode(IInfotainmentStateManagerService.Stub.asInterface(iBinder));
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {
                mISMServiceState = ServiceState.CONNECTING;
                mServiceImpl.setBinder(null, ServiceType.ISM);
                if (DEBUG) GLog.d(TAG, "ISM service disconnected");
            }

            @Override
            public void onBindingDied(ComponentName name) {
                mISMServiceState = ServiceState.DISCONNECTED;
                mServiceImpl.setBinder(null, ServiceType.ISM);
                if (DEBUG) GLog.d(TAG, "ISM service disconnected");
            }
        }, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mISMServiceState = ServiceState.DISCONNECTED;
        }
    }

    private void connectToExternalInputKeyService() {
        if (DEBUG) GLog.d(TAG, "connectToExternalInputKeyService()");
        if (mESMServiceState != ServiceState.CONNECTED) {
            mExternalInputKeyServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        IBinder externalKeyInputServiceBinder =
                ExtSrvManager.getInstance().getService(EXTERNAL_INPUT_KEY_SERVICE);

        if (externalKeyInputServiceBinder == null) {
            GLog.w(TAG, "ExternalInputKey service binder is null");
            mExternalInputKeyServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        mServiceImpl.setBinder(externalKeyInputServiceBinder, ServiceType.ExternalInputKey);
        if (DEBUG) GLog.d(TAG, "ExternalInputKey service connected");
        mExternalInputKeyServiceConnectionState = ServiceState.CONNECTED;
    }

    private void connectToVehicleConfigService() {
        if (DEBUG) GLog.d(TAG, "connectToVehicleConfigService()");
        if (mESMServiceState != ServiceState.CONNECTED) {
            mVehicleConfigServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        IBinder vehicleConfigBinder =
                ExtSrvManager.getInstance().getService(VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigBinder == null) {
            GLog.w(TAG, "Vehicle config binder is null");
            mVehicleConfigServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }
        mServiceImpl.setBinder(vehicleConfigBinder, ServiceType.VehicleConfig);
        if (DEBUG) GLog.d(TAG, "Vehicle config service connected");
        mVehicleConfigServiceConnectionState = ServiceState.CONNECTED;
    }

    private void connectToDdc() {
        if (DEBUG) GLog.d(TAG, "connectToDdc()");
        if (mESMServiceState != ServiceState.CONNECTED) {
            mDDCServiceState = ServiceState.DISCONNECTED;
            return;
        }

        IBinder binder = ExtSrvManager.getInstance().getService(DRIVER_DISTRACTION_CONTROL_SERVICE);
        if (binder == null) {
            GLog.w(TAG, "DDcontrol binder is null");
            mDDCServiceState = ServiceState.DISCONNECTED;
            return;
        }
        DdControlServiceManager.setBinder(binder);
        mServiceImpl.setBinder(binder, ServiceType.DDC);
        if (DEBUG) GLog.d(TAG, "DDControl service connected");
        mDDCServiceState = ServiceState.CONNECTED;
    }

    private void connectToVPM() {
        if (mESMServiceState != ServiceState.CONNECTED) {
            mVPMServiceState = ServiceState.DISCONNECTED;
            return;
        }
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager == null) {
            GLog.w(TAG, "ESM service manager is null");
            mVPMServiceState = ServiceState.DISCONNECTED;
            return;
        }

        IBinder vehiclePowerService = extSrvManager.getService(VEHICLE_POWER_SERVICE);
        if (vehiclePowerService == null) {
            GLog.w(TAG, "Unable to retrieve VehiclePowerService from ESM");
            mVPMServiceState = ServiceState.DISCONNECTED;
            return;
        }

        VehiclePowerServiceManager.setBinder(vehiclePowerService);
        try {
            if (VehiclePowerServiceManager.getInstance().isAllEfwServicesStarted()) {
                if (DEBUG) GLog.d(TAG, "VPM service connected");
                mVPMServiceState = ServiceState.CONNECTED;
                mServiceImpl.setBinder(vehiclePowerService, ServiceType.VPM);
            } else {
                GLog.d(TAG, "FW services not started yet");
                mVPMServiceState = ServiceState.DISCONNECTED;
            }
        } catch (RemoteException ignored) {
            GLog.w(TAG, "allFwServicesStarted() - remoteException");
            mVPMServiceState = ServiceState.DISCONNECTED;
        }
    }

    private void connectToPopupService() {
        if (mESMServiceState != ServiceState.CONNECTED) {
            mPopupServiceState = ServiceState.DISCONNECTED;
            return;
        }
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager == null) {
            GLog.w(TAG, "ESM service manager is null");
            mPopupServiceState = ServiceState.DISCONNECTED;
            return;
        }
        IBinder popupServiceBinder = extSrvManager.getService(POPUP_SERVICE);
        if (popupServiceBinder == null) {
            GLog.w(TAG, "Unable to retrieve PopupService from ESM");
            mPopupServiceState = ServiceState.DISCONNECTED;
            return;
        }
        PopupManager.setBinder(popupServiceBinder);
        mServiceImpl.setBinder(popupServiceBinder, ServiceType.Popup);
        if (DEBUG) GLog.d(TAG, "PopupService connected");
        mPopupServiceState = ServiceState.CONNECTED;
    }

    private void connectToSystemSettingsService() {
        if (!isServiceRunning(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME)) {
            mSystemSettingsServiceConnectionState = ServiceState.DISCONNECTED;
            return;
        }

        Intent intent = new Intent();
        intent.setClassName(
                SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                        + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
        intent.putExtra(SYSTEM_SETTINGS_SERVICE_BINDER_TYPE,
                SYSTEM_SETTINGS_SERVICE_DEFAULT_BUNDLE_INT_VALUE);
        boolean isBound = getApplicationContext().bindService(intent, new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        if (DEBUG) GLog.d(TAG, "SystemSettings service connected");

                        if (service == null) {
                            GLog.w(TAG, "SystemSettings service binder is null");
                            mSystemSettingsServiceConnectionState = ServiceState.DISCONNECTED;
                            return;
                        }
                        mServiceImpl.setBinder(service, ServiceType.SystemSettings);
                        mSystemSettingsServiceConnectionState = ServiceState.CONNECTED;
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        mSystemSettingsServiceConnectionState = ServiceState.CONNECTING;
                        mServiceImpl.setBinder(null, ServiceType.SystemSettings);
                        if (DEBUG) GLog.d(TAG, "SystemSettings service disconnected");
                    }

                    @Override
                    public void onBindingDied(ComponentName name) {
                        mSystemSettingsServiceConnectionState = ServiceState.DISCONNECTED;
                        mServiceImpl.setBinder(null, ServiceType.SystemSettings);
                        if (DEBUG) GLog.d(TAG, "SystemSettings service disconnected");
                    }
                },
                Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mSystemSettingsServiceConnectionState = ServiceState.DISCONNECTED;
        }
    }

    private void connectToCpuComService() {
        GLog.d(TAG, "connectToCpuComService()");
        if (mESMServiceState != ServiceState.CONNECTED) {
            mCpuComServiceState = ServiceState.DISCONNECTED;
            return;
        }
        IBinder cpuComServiceBinder =
                ExtSrvManager.getInstance().getService(CPU_COM_SERVICE);

        if (cpuComServiceBinder == null) {
            GLog.w(TAG, "CpuCom service binder is null");
            mCpuComServiceState = ServiceState.DISCONNECTED;
            return;
        }
        mServiceImpl.setBinder(cpuComServiceBinder, ServiceType.CpuCom);
        GLog.d(TAG, "CpuCom service connected");
        mCpuComServiceState = ServiceState.CONNECTED;
    }

    private void connectToLidDataProvider() {
        if (DEBUG) GLog.d(TAG, "connectToLidDataProvider()");

        if (!mIsLastModeReady.get()) {
            mLidDataProviderState = ServiceState.DISCONNECTED;
            return;
        }

        Intent intent = new Intent();
        intent.setComponent(new ComponentName(LID_DATA_PROVIDER_PACKAGE, LID_DATA_PROVIDER_CLASS));
        boolean isBound = getApplicationContext().bindService(intent, new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                GLog.d(TAG, "LidDataProvider service connected");
                if (iBinder == null) {
                    GLog.d(TAG, "LidDataProvider binder is null");
                    mLidDataProviderState = ServiceState.DISCONNECTED;
                    return;
                }
                mLidDataProviderState = ServiceState.CONNECTED;
                mServiceImpl.setBinder(iBinder, ServiceType.LidDataProvider);
            }

            @Override
            public void onServiceDisconnected(ComponentName componentName) {
                GLog.d(TAG, "LidDataProvider service disconnected");
                mLidDataProviderState = ServiceState.CONNECTING;
                mServiceImpl.setBinder(null, ServiceType.LidDataProvider);
            }

            @Override
            public void onBindingDied(ComponentName name) {
                GLog.d(TAG, "LidDataProvider service disconnected");
                mLidDataProviderState = ServiceState.DISCONNECTED;
                mServiceImpl.setBinder(null, ServiceType.LidDataProvider);
            }
        }, Context.BIND_AUTO_CREATE);
        if (!isBound) {
            mLidDataProviderState = ServiceState.DISCONNECTED;
        }
    }

    private void initHandler() {
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("HT");
            mHandlerThread.start();
            mHandler = new BackgroundHandler(
                    mHandlerThread.getLooper());
        }
    }

    private void tearDownHandler() {
        mHandler.sendEmptyMessage(MSG_STOP_HANDLER_THREAD);
    }

    private void registerAppServiceRestartBroadcastReceiver() {
        getApplicationContext().registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getExtras() != null) {
                    if (DEBUG) GLog.d(TAG, "App service restarted");
                    for (String key : intent.getExtras().keySet()) {
                        if (DEBUG) GLog.d(TAG, key);
                        ServiceType serviceType = null;
                        switch (key) {
                            case DRIVER_DISTRACTION_CONTROL_SERVICE:
                                serviceType = ServiceType.DDC;
                                break;
                            case VEHICLE_CONFIG_READER_SERVICE:
                                serviceType = ServiceType.VehicleConfig;
                                break;
                            case POPUP_SERVICE:
                                serviceType = ServiceType.Popup;
                                break;
                            case VEHICLE_POWER_SERVICE:
                                serviceType = ServiceType.VPM;
                                break;
                            case EXTERNAL_INPUT_KEY_SERVICE:
                                serviceType = ServiceType.ExternalInputKey;
                                break;
                            case AUDIO_MODE_SERVICE:
                                serviceType = ServiceType.AudioManager;
                                break;
                        }
                        if (serviceType != null) {
                            mServiceImpl.setBinder(intent.getExtras().getBinder(key), serviceType);
                        }
                    }
                }
            }
        }, new IntentFilter(APP_SERVICE_RESTARTED_ACTION));
    }

    private class BackgroundHandler extends Handler {
        private BackgroundHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == MSG_STOP_HANDLER_THREAD) {
                mHandlerThread.quit();
                mHandlerThread = null;
                mHandler = null;
                if (DEBUG) GLog.d(TAG, "HT quit");
            }
        }
    }
}
