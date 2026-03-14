/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteCallbackList;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileService;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.GenResolverFactory;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;

import java.net.URI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Created by Dmytro Shevchenko on 17-DEC-2019
 */
public final class FcaProfileService extends Service implements IServiceConnectionHandler {

    private static final String FCA_PERMISSION_PROFILE_READ_HIGH =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH";
    private static final String FCA_PERMISSION_PROFILE_WRITE_HIGH =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH";
    private static final String FCA_PACKAGE_NAME_BASE = "com.fca.uconnect.";
    private static final String EMPTY_STRING = "";

    /**
     * The list of fca fail callbacks must be separated for each application by package name
     * in order to let the particular 2ndPartyApp to be notified rather than to perform wide
     * broadcast. So, it will help to notify a particular app about the result of the operation
     * that has been initiated by this app. Other applications that are not aware of this operation
     * must not receive any notifications.
     */
    private final Map<String,RemoteCallbackList<IFcaFailCallback>> mIFcaFailCallback =
            new ConcurrentHashMap<>();

    private final RemoteCallbackList<IFcaProfileChangeCallback> mIFcaProfileChangeCallback =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IFcaSyncTypeCallback> mIFcaSyncTypeCallback =
            new RemoteCallbackList<>();

    private final static String PROFILE_MANAGER_CALLBACK_HANDLER_NAME =
            "PROFILE_MANAGER_CALLBACK_HANDLER_THREAD";
    private Handler mAidlCallbacksEventsHandler = null;

    private final ESMServiceConnector mEsmConnectorVCR = new ESMServiceConnector(this,
            FcaProfileService.class.getSimpleName(), this,
            new ComponentName("", Const.VEHICLE_CONFIG_READER_SERVICE));

    private static IGenSwitchCallback sGenSwitchCallback =
            new IGenSwitchCallback() {
                @Override
                public void onGenSwitch(@NonNull EGeneration gen) {
                    ProfileDataConverter.resolveGenDependentKeys(gen);
                }
            };

    /**********************************************************************************************
     * SAM status acquisition and FCA permissions checking
     */
    private AtomicBoolean mSamStatus = new AtomicBoolean(false);
    private AtomicBoolean mSamStatusReceived = new AtomicBoolean(false);

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_SAM_ONRECEIVE);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus.set(intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false));
                    mSamStatusReceived.set(true);

                    MLog.i(FcaProfileServiceLog.FUNC_ID,
                            mSamStatus.get() ? FcaProfileServiceLog.LOG_ID_SAM_ENABLED
                            : FcaProfileServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);
        if (!mSamStatusReceived.get()) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, getPackageName());
            sendBroadcast(intent);
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus.get()) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }


    /**********************************************************************************************
     * FcaProfileService implementation
     */
    private final IFcaProfileService.Stub mBinder = new IFcaProfileService.Stub() {

        /**
         * Gets the current profile
         *
         * @return an FCAProfile
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @throws IllegalStateException if PersonalAccountService is locked
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public ParselFCAProfile getCurrentProfile() {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_GET_CURRENT_PROFILE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "getCurrentProfile()");

            return PersonalAccountAdapter.getInstance().getCurrentProfile();
        }

        /**
         * Gets the current profile lists.
         *
         * @return a list of FCAProfiles.
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @throws IllegalStateException if PersonalAccountService is locked
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public ParselFCAProfile[] getProfileList() {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_GET_PROFILE_LIST);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "getProfileList()");

            return PersonalAccountAdapter.getInstance().getProfileList();
        }

        /**
         * Gets the current profile Data
         *
         * @param type of profile data. Differential or full.
         * @return key value pairs for profile data
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @throws IllegalStateException if PersonalAccountService is locked
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public Map getConnectedProfileData(int type) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_GET_CONNECTED_PROFILE_DATA, type);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "getConnectedProfileData()");

            return PersonalAccountAdapter.getInstance().getConnectedProfileData(type);
        }

        /**
         * Sets the current profile data.
         *
         * The profile will become active when the vehicle is stopped (not driving).
         * @param key value pairs for profile data.
         * @param type of profile data. Differential or full.
         * @return true if method executed successfully
         * @triggers onSetConnectedProfileDataFailed()
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @throws IllegalStateException if PersonalAccountService is locked
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        @Override
        public boolean setConnectedProfileData(Map data, int type) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_SET_CONNECTED_PROFILE_DATA, type);

            checkPermission(
                FCA_PERMISSION_PROFILE_WRITE_HIGH,
                "setConnectedProfileData()");

            boolean res = false;
            String packageName = determineCallingPackageName();

            // if the package name has not been determined, the 2ndPartyApp
            // cannot be notified about setProfileDataError
            if (!packageName.isEmpty()) {
                // package is passed to notify specifically this app on error occurrence
                res = PersonalAccountAdapter.getInstance()
                        .setConnectedProfileData(data, type, packageName);
            }

            return res;
        }

        /**
         * Get the upload sync type.
         *
         * @return manual or auto integer indicators
         * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public int getUploadSyncType() {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_GET_UPLOAD_SYNC_TYPE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "getUploadSyncType()");

            return PersonalAccountAdapter.getInstance().getUploadSyncType();
        }

        /**
         * Set the upload sync type.
         *
         * @param sync type for uploads
         * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
         * @return manual or auto integer indicators
         * @triggers onUploadSyncTypeChange
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        @Override
        public boolean setUploadSyncType(int type) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_SET_UPLOAD_SYNC_TYPE);

            checkPermission(
                FCA_PERMISSION_PROFILE_WRITE_HIGH,
                "setUploadSyncType()");

            return PersonalAccountAdapter.getInstance().setUploadSyncType(type);
        }

        /**
         * Get the download sync type.
         *
         * @return manual or auto integer indicators
         * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public int getDownloadSyncType() {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_GET_DOWNLOAD_SYNC_TYPE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "getDownloadSyncType()");

            return PersonalAccountAdapter.getInstance().getDownloadSyncType();
        }

        /**
         * Set the download sync type.
         *
         * @param sync type for uploads
         * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
         * @return manual or auto integer indicators
         * @triggers onDownloadSyncTypeChange
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        @Override
        public boolean setDownloadSyncType(int type) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_SET_DOWNLOAD_SYNC_TYPE);

            checkPermission(
                FCA_PERMISSION_PROFILE_WRITE_HIGH,
                "setDownloadSyncType()");

            return PersonalAccountAdapter.getInstance().setDownloadSyncType(type);
        }

        /**
         * Registers callback for changes to sync type.
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean registerSyncTypeChange(IFcaSyncTypeCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_REGISTER_SYNC_TYPE_CHANGE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "registerSyncTypeChange()");

            return mIFcaSyncTypeCallback.register(callback);
        }

        /**
         * Unregisters callback for changes to sync type.
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean unregisterSyncTypeChange(IFcaSyncTypeCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_UNREGISTER_SYNC_TYPE_CHANGE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "unregisterSyncTypeChange()");

            return mIFcaSyncTypeCallback.unregister(callback);
        }

        /**
         * Registers callback for profile changes.
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean registerProfileChange(IFcaProfileChangeCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_REGISTER_PROFILE_CHANGE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "registerProfileChange()");

           return mIFcaProfileChangeCallback.register(callback);
        }

        /**
         * Unregisters callback for profile changes.
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean unregisterProfileChange(IFcaProfileChangeCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_UNREGISTER_PROFILE_CHANGE);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "unregisterProfileChange()");

            return mIFcaProfileChangeCallback.unregister(callback);
        }

        /**
         * Registers listening fail profile
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean registerFailCallback(IFcaFailCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_REGISTER_FAIL_CALLBACK);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "registerFailCallback()");

            boolean res = false;
            String pkg = determineCallingPackageName();

            if (!pkg.isEmpty()) {
                res = mIFcaFailCallback.computeIfAbsent(pkg, k -> new RemoteCallbackList<>())
                        .register(callback);
            }

            return res;
        }

        /**
         * Unregisters listening fail profile.
         *
         * @param callback
         * @return boolean value to determine success
         * @throws PropertyNotSupported if the method is not implemented on a platform
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        @Override
        public boolean unregisterFailCallback(IFcaFailCallback callback) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_UNREGISTER_FAIL_CALLBACK);

            checkPermission(
                FCA_PERMISSION_PROFILE_READ_HIGH,
                "unregisterFailCallback()");

            boolean res = false;
            String callingPackage = determineCallingPackageName();

            if (mIFcaFailCallback.containsKey(callingPackage)) {
                res = mIFcaFailCallback.get(callingPackage).unregister(callback);
            }

            return res;
        }
    };

    private BroadcastReceiver mRtnEventReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null &&
                    AppManagerConstants.ACTION_RTN_EVENT.equals(intent.getAction())) {
                ProfilesDataStorageManager.getInstance().removeAllCachedData();
                MLog.i(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_RTN_EVENT_RECEIVED);
            }
        }
    };

    private IServiceConnector mPersonalAccoutConnector;
    private ServiceConnector mFeatureSetConnector;

    public static final String PAS_SERVICE_CLASS_NAME =
            PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                    + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME;

    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = FEATURE_SET_SERVICE_PACKAGE_NAME
            + ".FeatureSetService";

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
       
        if (FEATURE_SET_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = FeatureSetAdapter.getInstance().terminateConnection();
            } else {
                IFeatureSetService fssBinder = IFeatureSetService.Stub.asInterface(binder);
                result = FeatureSetAdapter.getInstance().initializeConnection(fssBinder);
            }
        } else if (PAS_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = PersonalAccountAdapter.getInstance().terminateConnection();
            } else {
                final IPersonalAccountServiceCallback callback =
                        IPersonalAccountServiceCallback.Stub.asInterface(binder);
                result = PersonalAccountAdapter.getInstance().initializeConnection(callback);
            }
        } else if (Const.VEHICLE_CONFIG_READER_SERVICE.equals(className)) {
            if (binder == null) {
                result = VehicleConfigManagerAdapter.getInstance().terminateConnection();
            } else {
                VehicleConfigManager.setReaderBinder(binder);
                result = VehicleConfigManagerAdapter.getInstance()
                            .initializeConnection(VehicleConfigManager.getInstance());

                final IGenResolver genResolver = GenResolverFactory.createDynamicResolver(
                        VehicleConfigManagerAdapter.getInstance(), sGenSwitchCallback);
                ProfileDataConverter.resolveGenDependentKeys(genResolver.getGeneration());
            }
        } else {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_UNKNOWN_CLASS_NAME);
        }
        return result;
    }

    private void connectToPersonalAccountService() {
        Intent intent = new Intent();
        intent.setClassName(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                PAS_SERVICE_CLASS_NAME);
        intent.putExtra(
                PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_PERSONAL_ACCOUNT_HMI_TYPE);
        mPersonalAccoutConnector = new ServiceConnector(
                this, FcaProfileService.class.getSimpleName(), this, intent);
        mPersonalAccoutConnector.connectToService();
    }

    private void connectToFeatureSetService() {
        mFeatureSetConnector = new ServiceConnector(this,
                FcaProfileService.class.getSimpleName(), this, new ComponentName(
                FEATURE_SET_SERVICE_PACKAGE_NAME, FEATURE_SET_SERVICE_CLASS_NAME));
        mFeatureSetConnector.connectToService();
    }

    private String determineCallingPackageName() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_DETERMINE_CALLING_PACKAGE_NAME);

        String res = EMPTY_STRING;

        try {
            int uid = Binder.getCallingUidOrThrow();

            PackageManager pm = getPackageManager();
            String[] packages = pm.getPackagesForUid(uid);

            if (packages != null) {
                for (String packageName : packages) {
                    if (packageName.startsWith(FCA_PACKAGE_NAME_BASE)) {
                        res = packageName;
                        MLog.i(FcaProfileServiceLog.FUNC_ID,
                                FcaProfileServiceLog
                                        .LOG_ID_DETERMINE_CALLING_PACKAGE_NAME_SELECTED_NAME,
                                res);
                    }
                }
            } else {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PACKAGES_IS_NULL);
            }
        } catch (IllegalStateException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_ILLEGAL_STATE_EXCEPTION);
        }

        return res;
    }

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaProfileServiceLog.FUNC_ID, FcaProfileServiceLog.logMessageFormats);
        MLog.initialize(FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA,
                FcaProfileServiceLog.caeProfileData);
        MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_ON_CREATE);

        registerIntentReceiver();
        registerReceiver(mRtnEventReceiver,
                new IntentFilter(AppManagerConstants.ACTION_RTN_EVENT),
                AppManagerConstants.PERMISSION_RTN_EVENT, null);

        /**
         * Start a separate thread and create a single-thread pool
         * to manage incoming events for ProfilesManager callbacks.
         */
        HandlerThread handlerThread = new HandlerThread(PROFILE_MANAGER_CALLBACK_HANDLER_NAME);
        handlerThread.start();
        mAidlCallbacksEventsHandler = new Handler(handlerThread.getLooper());

        PersonalAccountAdapter.getInstance()
                .setCallbacksHandler(mAidlCallbacksEventsHandler)
                .setFailCallbacks(mIFcaFailCallback)
                .setProfileChangeCallbacks(mIFcaProfileChangeCallback)
                .setSyncTypeCallbacks(mIFcaSyncTypeCallback);
        connectToPersonalAccountService();
        connectToFeatureSetService();

        mEsmConnectorVCR.connectToService();

        super.onCreate();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
               FcaProfileServiceLog.LOG_ID_ON_DESTROY);

        FeatureSetAdapter.getInstance().terminateConnection();
        PersonalAccountAdapter.getInstance().terminateConnection();
        VehicleConfigManagerAdapter.getInstance().terminateConnection();

        mFeatureSetConnector.disconnectFromService();
        mPersonalAccoutConnector.disconnectFromService();
        mEsmConnectorVCR.disconnectFromService();

        mAidlCallbacksEventsHandler.getLooper().quit();

        MLog.terminate(FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA);
        MLog.terminate(FcaProfileServiceLog.FUNC_ID);

        unregisterReceiver(mRtnEventReceiver);
        unregisterReceiver(mSamStatusReceiver);
        super.onDestroy();
    }
}
