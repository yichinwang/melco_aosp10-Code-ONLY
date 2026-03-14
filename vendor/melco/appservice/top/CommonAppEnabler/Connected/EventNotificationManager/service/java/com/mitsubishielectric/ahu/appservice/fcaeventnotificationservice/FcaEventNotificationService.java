/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import android.annotation.NonNull;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AppManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.FeatureSetAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.PersonalAccountAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.KeyEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.ScreenChangeEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.TouchEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Maryna Chernysh on 03-MAR-2021
 */
public final class FcaEventNotificationService extends Service implements IServiceConnectionHandler {

    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = FEATURE_SET_SERVICE_PACKAGE_NAME
            + ".FeatureSetService";

    private static final String FCA_PERMISSION_EVENT_READ_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_READ_LOW";
    private static final String FCA_PERMISSION_EVENT_WRITE_LOW =
            "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_WRITE_LOW";
    private static final String PROFILE_SERVICE_CLASS_NAME =
            PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
            + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME;

    private final ESMServiceConnector mEsmConnectorPM = new ESMServiceConnector(this,
            FcaEventNotificationService.class.getSimpleName(),
            this, new ComponentName("", Const.POPUP_SERVICE));
    private final ESMServiceConnector mEsmConnectorVCR = new ESMServiceConnector(this,
            FcaEventNotificationService.class.getSimpleName(),
            this, new ComponentName("", Const.VEHICLE_CONFIG_READER_SERVICE));

    private final ServiceConnector mPersonalAccoutConnector = new ServiceConnector(this,
            FcaEventNotificationService.class.getSimpleName(), this,
            new Intent(PersonalAccountListenerConstants.SERVICE_BIND_ACTION).setComponent(
                    new ComponentName(
                            PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                            PROFILE_SERVICE_CLASS_NAME)));

    private final ServiceConnector mAppManagerConnector = new ServiceConnector(this,
            FcaEventNotificationService.class.getSimpleName(), this,
            new Intent(AppManagerConstants.ACTION_MANIFEST_RECEIVER_DECLARATION).setComponent(
                    new ComponentName(
                            AppManagerConstants.PACKAGE_APP_MANAGER,
                            AppManagerConstants.CLASS_APP_MANAGER)));

    private final ServiceConnector mFeatureSetConnector = new ServiceConnector(this,
            FcaEventNotificationService.class.getSimpleName(), this, new ComponentName(
                FEATURE_SET_SERVICE_PACKAGE_NAME, FEATURE_SET_SERVICE_CLASS_NAME));

    /**********************************************************************************************
     * SAM status acquisition and FCA permissions checking
     */
    private AtomicBoolean mSamStatus = new AtomicBoolean(false);
    private AtomicBoolean mSamStatusReceived = new AtomicBoolean(false);

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_SAM_ONRECEIVE);
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus.set(intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false));
                    mSamStatusReceived.set(true);

                    MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                            mSamStatus.get() ? FcaEventNotificationServiceLog.LOG_ID_SAM_ENABLED
                            : FcaEventNotificationServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_IN_REQUEST_SAM_STATUS);
        if (!mSamStatusReceived.get()) {
            Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
            intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
            intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, getPackageName());
            sendBroadcast(intent);
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_SAM_REQUEST_SENT);
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus.get()) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
            enforceCallingPermission(permission, message);
        }
    }

    /**********************************************************************************************
     * FcaEventNotificationService implementation
     */

    private final IFcaEventNotificationService.Stub mBinder =
            new IFcaEventNotificationService.Stub() {

        /**
         * Set the event for the current profile.
         */
        @Override
        public boolean set(int event) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_SET_EVENT, event);

            checkPermission(FCA_PERMISSION_EVENT_WRITE_LOW, "set(int event)");

            return PersonalAccountAdapter.getInstance().set(event);
        }

        /**
         * Remove the event for the current profile.
         */
        @Override
        public boolean remove(int event) {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_REMOVE_EVENT, event);

            checkPermission(FCA_PERMISSION_EVENT_WRITE_LOW, "remove(int event)");

            return PersonalAccountAdapter.getInstance().remove(event);
        }

        /**
         * Gets the list of events associated with the current profile.
         */
        @Override
        public int[] getEvents() {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_ON_GET_EVENTS);

            checkPermission(FCA_PERMISSION_EVENT_READ_LOW, "getEvents()");

            return PersonalAccountAdapter.getInstance().getEvents();
        }
    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_BIND);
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
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
               FcaEventNotificationServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = false;
        if (Const.POPUP_SERVICE.equals(className)) {
            if (binder != null){
                PopupManager.setBinder(binder);
                ScreenChangeEventsHandler.getInstance().initialize(PopupManager.getInstance());
            }
            result = true;
        } else if (Const.VEHICLE_CONFIG_READER_SERVICE.equals(className)) {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                KeyEventsHandler.getInstance().initialize(VehicleConfigManager.getInstance());
            }
            result = true;
        } else if (PROFILE_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = PersonalAccountAdapter.getInstance().terminateConnection();
            } else {
                IPersonalAccountListenerService pasBinder =
                        IPersonalAccountListenerService.Stub.asInterface(binder);
                result = PersonalAccountAdapter.getInstance().
                        initializeConnection(pasBinder);
            }
        } else if (AppManagerConstants.CLASS_APP_MANAGER.equals(className)) {
            if (binder == null) {
                result = AppManagerAdapter.getInstance().terminateConnection();
            } else {
                IManifestReceiverManager amsBinder
                        = IManifestReceiverManager.Stub.asInterface(binder);
                result = AppManagerAdapter.getInstance().initializeConnection(amsBinder);
            }
        } else if (FEATURE_SET_SERVICE_CLASS_NAME.equals(className)) {
            if (binder == null) {
                result = FeatureSetAdapter.getInstance().terminateConnection();
            } else {
                IFeatureSetService fssBinder = IFeatureSetService.Stub.asInterface(binder);
                result = FeatureSetAdapter.getInstance().initializeConnection(fssBinder);
            }
        } else {
            MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME);
        }
        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        MLog.initialize(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.logMessageFormats);
        MLog.initialize(EventNotificationLog.FUNC_ID,
                EventNotificationLog.logMessageFormats);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_CREATE);

        mEsmConnectorPM.connectToService();
        mEsmConnectorVCR.connectToService();

        TouchEventsHandler.getInstance().initialize();
        AospAdapter.getInstance().initializeConnection(this);
        EventsDispatcher.getInstance().initialize(this);

        mPersonalAccoutConnector.connectToService();
        mAppManagerConnector.connectToService();
        mFeatureSetConnector.connectToService();

        registerIntentReceiver();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaEventNotificationServiceLog.FUNC_ID);

        PersonalAccountAdapter.getInstance().terminateConnection();
        AppManagerAdapter.getInstance().terminateConnection();
        FeatureSetAdapter.getInstance().terminateConnection();
        TouchEventsHandler.getInstance().terminate();
        AospAdapter.getInstance().terminateConnection();
        EventsDispatcher.getInstance().terminate();
        KeyEventsHandler.getInstance().terminate();
        ScreenChangeEventsHandler.getInstance().terminate();

        mFeatureSetConnector.disconnectFromService();
        mAppManagerConnector.disconnectFromService();
        mPersonalAccoutConnector.disconnectFromService();
        mEsmConnectorVCR.disconnectFromService();
        mEsmConnectorPM.disconnectFromService();

        unregisterReceiver(mSamStatusReceiver);
        MLog.terminate(EventNotificationLog.FUNC_ID);
        super.onDestroy();
    }
}
