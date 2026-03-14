/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import android.annotation.NonNull;
import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFcaUserDataService;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FcaUserDataService extends Service implements IServiceConnectionHandler {

    private final RemoteCallbackList<IFCAIUserDataCallback> mAidlUserDataCallbacks
            = new RemoteCallbackList<>();

    private final static String USER_DATA_CALLBACK_HANDLER_NAME =
            "USER_DATA_CALLBACK_HANDLER_THREAD";
    private Handler mAidlCallbacksEventsHandler = null;

    private static final String FCA_PERMISSION_USER_DATA_READ_LOW
            = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW";

    private static final String DMS_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice";
    private static final String DMS_SERVICE =
            DMS_PACKAGE_NAME + ".DeviceManagerService";

    private static final String PHONE_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.phoneservice";
    private static final String PHONE_SERVICE_CLASS_NAME =
            PHONE_SERVICE_PACKAGE_NAME + ".PhoneService";

    private static final String DEVICE_MIRROR_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection";
    private static final String DEVICE_MIRROR_SERVICE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";

    private final ESMServiceConnector mEsmConnectorCMS = new ESMServiceConnector(this,
            FcaUserDataService.class.getSimpleName(), this,
            new ComponentName("", Const.CMS_SERVICE));
    private final ServiceConnector mServiceConnectorDMS = new ServiceConnector(this,
            FcaUserDataService.class.getSimpleName(), this,
            new ComponentName(DMS_PACKAGE_NAME, DMS_SERVICE));
    private final ServiceConnector mServiceConnectorPS = new ServiceConnector(this,
            FcaUserDataService.class.getSimpleName(), this,
            new ComponentName(PHONE_SERVICE_PACKAGE_NAME, PHONE_SERVICE_CLASS_NAME));
    private final ServiceConnector mServiceConnectorDMM = new ServiceConnector(this,
            FcaUserDataService.class.getSimpleName(), this,
            new ComponentName(DEVICE_MIRROR_PACKAGE_NAME, DEVICE_MIRROR_SERVICE_NAME));

    /**********************************************************************************************
     * Connectivity to external dependencies
     */

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
        if (Const.CMS_SERVICE.equals(className)) {
            if (binder == null) {
                result = CmsManagerAdapter.getInstance().terminateConnection();
            } else {
                IConnectionManagementService cmsBinder =
                        IConnectionManagementService.Stub.asInterface(binder);
                result = CmsManagerAdapter.getInstance().initializeConnection(cmsBinder);
            }
        } else if (DMS_SERVICE.equals(className)) {
            if (binder == null) {
                result = DeviceManagerAdapter.getInstance().terminateConnection();
            } else {
                IDeviceManagerService dmBinder = IDeviceManagerService.Stub.asInterface(binder);
                result = DeviceManagerAdapter.getInstance().initializeConnection(dmBinder);
            }
        } else if (PHONE_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = PhoneManagerAdapter.getInstance().terminateConnection();
            } else {
                IPhoneService phoneBinder =
                        IPhoneService.Stub.asInterface(binder);
                result = PhoneManagerAdapter.getInstance().initializeConnection(phoneBinder);
            }
        } else if (DEVICE_MIRROR_SERVICE_NAME.equals(className)) {
            if (binder == null) {
                result = SmartProjectionAdapter.getInstance().terminateConnection();
            } else {
                DeviceMirrorManager.setBinder(binder);
                result = SmartProjectionAdapter.getInstance().initializeConnection(
                        DeviceMirrorManager.getInstance());
            }
        } else {
            MLog.w(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                    className);
        }
        return result;

    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**********************************************************************************************
     * SAM status acquisition and FCA permissions checking
     */
    private AtomicBoolean mSamStatusAtomic = new AtomicBoolean(false);
    private AtomicBoolean mSamStatusReceivedAtomic = new AtomicBoolean(false);

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_ON_SAM_STATUS_RECEIVED);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatusAtomic.set(
                            intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false));
                    mSamStatusReceivedAtomic.set(true);

                    MLog.i(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_SAM_CURRENT_SAM_STATUS,
                            mSamStatusAtomic.get() ? 1 : 0);
                }
            }
        }
    };

    private void registerSamStatusBroadcastReceiver() {
        // register broadcast receiver to accept intents on SAM status updates
        this.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                        AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        if (!mSamStatusReceivedAtomic.get()) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, this.getPackageName());
                this.sendBroadcast(intent);
                MLog.i(FcaUserDataServiceLog.FUNC_ID,
                        FcaUserDataServiceLog.LOG_ID_SAM_STATUS_REQUEST_SENT);
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatusAtomic.get()) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }


    /**********************************************************************************************
     * FcaUserDataService binder implementation
     */
    private IFcaUserDataService.Stub mBinder = new IFcaUserDataService.Stub() {

        @Override
        public boolean getProjectionStatus() {

            boolean projectionStatus = ActivityManagerAdapter.getInstance().getProjectionStatus();

            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_PROJECTION_STATUS,
                    projectionStatus ? 1 : 0);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "getProjectionStatus()");

            return projectionStatus;
        }

        @Override
        public HashMap<String, Float> getUSBPowerLoadStatus() {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_USB_POWER_LOAD_STATUS);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "getUSBPowerLoadStatus()");

            return CmsManagerAdapter.getInstance().getUSBPowerLoadStatus();
        }

        @Override
        public HashMap<String, Integer> getUSBPortUsage() {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_USB_PORT_USAGE);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "getUSBPortUsage()");

            return CmsManagerAdapter.getInstance().getUSBPortUsage();
        }

        @Override
        public HashMap<String, Integer> getConnectedDevices() {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_CONNECTED_DEVICES);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "getConnectedDevices()");

            return DeviceManagerAdapter.getInstance().getConnectedDevices();
        }

        @Override
        @NonNull
        public HashMap<String, Integer> getDevicePhoneCallStatus() {
            Map<String, Integer> result = new HashMap<String, Integer>();
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_GET_DEVICE_PHONE_CALL_STATUS);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "getDevicePhoneCallStatus()");
            DeviceManagerAdapter.ConnectionType connectionType = DeviceManagerAdapter.getInstance().
                    getTypeOfCurrentConnectedDevice();

            switch (connectionType) {
                case HFP_PROTOCOL_CONNECTION:
                    result = PhoneManagerAdapter.getInstance().getDevicePhoneCallStatus();
                    break;
                case PROJECTION_CONNECTION:
                    result = SmartProjectionAdapter.getInstance().getDevicePhoneCallStatus();
                    break;
                default:
                    MLog.i(FcaUserDataServiceLog.FUNC_ID,
                            FcaUserDataServiceLog.LOG_ID_THERE_ARE_NO_CONNECTED_DEVICES);
                    break;
            }

            return (HashMap<String, Integer>)result;
        }

        @Override
        public boolean registerUserDataCallback(IFCAIUserDataCallback callback) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_REGISTER_USER_DATA_CALLBACK);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "registerUserDataCallback()");

            if (callback == null ) {
                return false;
            }

            // RemoteCallbacksList.register() returns true
            // even if it already contains the passed callback
            return mAidlUserDataCallbacks.register(callback);
        }

        @Override
        public boolean unregisterUserDataCallback(IFCAIUserDataCallback callback) {
            MLog.i(FcaUserDataServiceLog.FUNC_ID,
                    FcaUserDataServiceLog.LOG_ID_UNREGISTER_USER_DATA_CALLBACK);

            checkPermission(
                    FCA_PERMISSION_USER_DATA_READ_LOW,
                    "unregisterUserDataCallback()");

            if (callback == null ) {
                return false;
            }

            return mAidlUserDataCallbacks.unregister(callback);
        }
    };

    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();

        return mBinder;
    }

    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        MLog.initialize(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.logMessageFormats);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_CREATE);
        super.onCreate();

        /**
         * Create thread-pool with one thread to process all events for UserData callback
         * inside this thread.
         */
        HandlerThread handlerThread = new HandlerThread(USER_DATA_CALLBACK_HANDLER_NAME);
        handlerThread.start();
        mAidlCallbacksEventsHandler = new Handler(handlerThread.getLooper());

        registerSamStatusBroadcastReceiver();

        // initialize service managers
        IActivityManager am = ActivityManager.getService();
        ActivityManagerAdapter.getInstance().initializeCallback(mAidlCallbacksEventsHandler,
                mAidlUserDataCallbacks);
        ActivityManagerAdapter.getInstance().initializeConnection(am);

        DeviceManagerAdapter.getInstance().initializeCallback(mAidlCallbacksEventsHandler,
                mAidlUserDataCallbacks);
        mServiceConnectorDMS.connectToService();

        CmsManagerAdapter.getInstance().initializeCallback(mAidlCallbacksEventsHandler,
                mAidlUserDataCallbacks);
        mEsmConnectorCMS.connectToService();

        PhoneManagerAdapter.getInstance().initializeCallback(mAidlCallbacksEventsHandler,
                mAidlUserDataCallbacks);
        mServiceConnectorPS.connectToService();

        SmartProjectionAdapter.getInstance().initializeCallback(mAidlCallbacksEventsHandler,
                mAidlUserDataCallbacks);
        mServiceConnectorDMM.connectToService();
    }

    @Override
    public void onDestroy() {
        MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaUserDataServiceLog.FUNC_ID);
        super.onDestroy();

        this.unregisterReceiver(mSamStatusReceiver);

        // terminate service managers
        ActivityManagerAdapter.getInstance().terminateConnection();
        DeviceManagerAdapter.getInstance().terminateConnection();
        CmsManagerAdapter.getInstance().terminateConnection();
        PhoneManagerAdapter.getInstance().terminateConnection();
        SmartProjectionAdapter.getInstance().terminateConnection();

        mServiceConnectorDMM.disconnectFromService();
        mServiceConnectorDMS.disconnectFromService();
        mEsmConnectorCMS.disconnectFromService();
        mServiceConnectorPS.disconnectFromService();

        mAidlCallbacksEventsHandler.getLooper().quit();
    }
}
