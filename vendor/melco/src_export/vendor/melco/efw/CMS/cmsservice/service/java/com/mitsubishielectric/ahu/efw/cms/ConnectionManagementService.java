/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.WIRELESS_MODE_CONFIG_RESOURCE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.BUILD_EXPLICIT_INTENT_FOR_ESM;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_ANDROID_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_COUNTRY_CODE_TABLE_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_LOCAL_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_MELCO_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_STATE_PRIORITY_TABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.GET_WIRELESS_CONFIG2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.INIT_COMPONENTS2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.INIT_DEVICE_INFORMATION_MANAGER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.ON_CREATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.REGISTER_TO_EXTENDED_SERVICE_MANAGER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SEND_RESTART_INTENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SETUP_EXTERNAL_SERVICES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SETUP_FIREWALL_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SETUP_VEHICLE_CONFIG_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SET_REJECT_STATE_MACHINE_REQUEST_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.SET_SYSTEM_PROPERTY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceEnum.VPS_START_COMPLETE_NOTIFICATION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CONNECTION_MANAGEMENT_SERVICE;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineData.EVENTS;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineData.STATES;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.StateMachineData.TABLE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.LINUX_USB_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.USB_HUB_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.COUNTRY_CODE_TABLE_ROOT_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUBSTITUTE_COUNTRY_CODE_TABLE_NAME;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FIREWALL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.android.CmsRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.CmsBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.ICmsBrReceiver;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsSocketThread;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsdClientImpl;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsSocket;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.IJniCallWrapper;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.IJniConnector;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.JniCallWrapperImpl;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.JniConnector;
import com.mitsubishielectric.ahu.efw.cms.database.SqlDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.CppClient;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.INetworkController;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl;
import com.mitsubishielectric.ahu.efw.cms.service.EventReceiver;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.UserSwitchListener;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StateTransitionTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.ClientWifiConnectionManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ConnectionManagementService is an Melco extended framework service which provides extended
 * control of connected devices, also provides additional information (events) about current device
 * connection state for another Melco services. Participates in the flow control of CarPlay and
 * Android Auto connections
 */
public class ConnectionManagementService extends Service implements ICmsContext {

    public static final boolean REJECT_SM_REQUESTS_AND_CLEAR_QUEUE = true;
    public static final boolean RETURN_SM_BACK_TO_NORMAL = false;
    public static final String BT_ADAPTER_WRAPPER = "bt_adapter_wrapper";
    public static final String CMS_ACTION_RECEIVER_EXECUTOR = "CmsActionBroadcastReceiverExecutor";
    public static final String CMS_RECEIVER_EXECUTOR = "CmsBroadcastReceiverExecutor";

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CONNECTION_MANAGEMENT_SERVICE);

    private final Handler mHandler = new Handler();

    private final Map<String, ExecutorService> mExecutors = new ConcurrentHashMap<>();

    private final ICmsProperties mProperties =
            new ICmsProperties() {
                private final Map<String, String> mLocalProperties = new ArrayMap<>();

                @Override
                @Nullable
                public String getProperty(@NonNull String key) {
                    return mLocalProperties.get(key);
                }

                @Override
                public void setProperty(@NonNull String key, @Nullable String value) {
                    mLocalProperties.put(key, value);
                }
            };

    // Units of ConnectionManagementService
    private final BluetoothProfileListenerAdapter mBtProfileAdapter =
            new BluetoothProfileListenerAdapter();
    private boolean mRejectState = REJECT_SM_REQUESTS_AND_CLEAR_QUEUE;
    private ConnectionManagementServiceImpl mService;
    private CountryCodeTableEventListener mCountryCodeTableEventListener;
    private CountryCodeTableListener mCountryCodeTableListener;
    private EventReceiver mEventReceiver;
    private CmsActionBroadcastReceiver mActionReceiver;
    private VehiclePowerListenerImpl mVehiclePowerListenerImpl;
    private VehicleInfoProvider mVehicleInfoProvider = new VehicleInfoProvider();

    // Melco services
    private ExtSrvManager mExtSrvManager;
    private FirewallWrapper mFirewallWrapper;
    private VehicleConfigManager mVehicleConfigManager;

    // Components
    private CmsUEventObserver mUEventObserver;
    private StateTransitionTable mStateTransitionTable;
    private CallbackManager mCallbackManager;
    private ICmsBrReceiver mCmsReceiver = null;
    private UserSwitchListener mUserSwitchListener;
    private ICmsdClient mCmsdClient;
    private IUsbManager mUsbManager;
    private IWifiManager mWifiManager;
    private IBtManager mBtManager;
    private DeviceInformationManager mDeviceInformationManager;
    private INetworkController mNetworkController;
    private Properties mWirelessConfigProperties;

    private ClientWifiConnectionManager mClientWifiConnectionManager;

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(@NonNull Context context, @NonNull Intent intent) {
                    registerToExtendedServiceManager(intent);
                }
            };

    public void initComponents(@NonNull ICmsdClient client) {
        initProperties();

        BtAdapterWrapper btAdapterWrapper = (BtAdapterWrapper) getSystemService(BT_ADAPTER_WRAPPER);
        if (btAdapterWrapper == null) {
            mLogdog.e(INIT_COMPONENTS2, BT_ADAPTER_WRAPPER + " is null!");
            throw new IllegalStateException(BT_ADAPTER_WRAPPER + " is null!");
        }
        mBtManager = new BtManagerImpl(this, btAdapterWrapper);
        mBtManager.onRegisterEventListener(getEventReceiver());

        mCmsdClient = client;

        mActionReceiver = new CmsActionBroadcastReceiver(this);
        mUserSwitchListener = new UserSwitchListener(this);
        mStateTransitionTable = new StateTransitionTable(TABLE, EVENTS, STATES);

        mCallbackManager =
                new CallbackManager(
                        this,
                        new CmsRemoteCallbackList(mHandler),
                        new CmsUsbPortChangeCallbackList(mHandler),
                        mHandler);
        mDeviceInformationManager = new DeviceInformationManager(createSqlDeviceStorage(), this);

        mWifiManager = new WifiManagerImpl(this);
        mWifiManager.onRegisterEventListener(getEventReceiver());

        mService =
                new ConnectionManagementServiceImpl(
                        this, mCallbackManager, mActionReceiver, mDeviceInformationManager);

        mCountryCodeTableEventListener = new CountryCodeTableEventListener(this, mService);
        mCountryCodeTableListener =
                new CountryCodeTableListener(mCountryCodeTableEventListener, this);

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);

        mCmsReceiver =
                new CmsBroadcastReceiver(
                        this, mService, mCallbackManager, mDeviceInformationManager);

        UsbObserver usbObserver =
                new UsbObserver(this, mService, mDeviceInformationManager, mCallbackManager);
        mUEventObserver = getLocalService(CmsUEventObserver.class);
        mUEventObserver.setUsbObserver(usbObserver);
        mCountryCodeTableListener.startObserving();
        mUEventObserver.startObserving();

        mFirewallWrapper = new FirewallWrapper(this);

        mClientWifiConnectionManager = new ClientWifiConnectionManager(mCallbackManager);

        registerReceiver(
                new FwServiceRebootReceiver(this),
                FwServiceRebootReceiver.getFilter(),
                Const.ACCESS_MELCO_SERVICES,
                null);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mLogdog.initialize();
        mLogdog.m(ON_CREATE);

        IJniCallWrapper wrapper = new JniCallWrapperImpl();
        IJniConnector jniConnector = new JniConnector(wrapper);
        ICmsSocket socketThread = new CmsSocketThread(jniConnector);
        ICmsdClient cmsdClient = new CmsdClientImpl(socketThread);

        initComponents(cmsdClient);

        mLogdog.i(ON_CREATE, "done");
    }

    /**
     * Always returns <code>null</code> to be sure no one can connect to this service.
     *
     * @see {@link Service#onBind(Intent)}
     */
    @Override
    @Nullable
    public IBinder onBind(@NonNull Intent intent) {
        return null;
    }

    private void vpsStartCompleteNotification() {
        mLogdog.m(VPS_START_COMPLETE_NOTIFICATION);
        IBinder binder = mExtSrvManager.getService(VEHICLE_POWER_SERVICE);
        VehiclePowerServiceManager vpm = getVpsFromBinder(binder);
        if (vpm != null) {
            try {
                mVehiclePowerListenerImpl = new VehiclePowerListenerImpl(this, mService, vpm);
                vpm.subscribeFWService(
                        mVehiclePowerListenerImpl, ConnectionManagementService.class.getName());
            } catch (RemoteException e) {
                mLogdog.w(
                        VPS_START_COMPLETE_NOTIFICATION,
                        "can't send 'start complete' to VPS: " + e);
            }
        } else {
            mLogdog.w(
                    VPS_START_COMPLETE_NOTIFICATION,
                    "Can't send 'start complete' to VPS because it is null!");
        }
    }

    @Nullable
    protected VehiclePowerServiceManager getVpsFromBinder(@Nullable IBinder binder) {
        VehiclePowerServiceManager.setBinder(binder);
        return VehiclePowerServiceManager.getInstance();
    }

    /**
     * Start service handler.
     *
     * @param intent Intent supplied to Context.startService()
     * @param flags additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return value indicates what semantics the system should use for the service's current
     *     started state. Always returns START_REDELIVER_INTENT
     */
    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        mLogdog.m(ON_START_COMMAND, intent, flags, startId);

        initDeviceInformationManager(intent);
        registerReceiverAsUser(
                mCmsReceiver.asReceiver(),
                UserHandle.ALL,
                CmsBroadcastReceiver.getFilter(),
                null,
                null);
        registerReceiverAsUser(
                mActionReceiver,
                UserHandle.ALL,
                CmsActionBroadcastReceiver.getFilter(),
                null,
                null);
        registerReceiverAsUser(
                mUserSwitchListener, UserHandle.ALL, UserSwitchListener.getFilter(), null, null);

        registerToExtendedServiceManager(intent);

        getLocalService(IBtManager.class).getBtProfileAdapter().listenProfiles(this);

        mLogdog.i(ON_START_COMMAND, "START_STICKY");
        return START_STICKY;
    }

    @NonNull
    public EventReceiver getEventReceiver() {
        if (mEventReceiver == null) {
            mEventReceiver = new EventReceiver();
            registerReceiver(mEventReceiver, EventReceiver.getFilter());
        }
        return mEventReceiver;
    }

    @Override
    public void onDestroy() {
        mLogdog.m(ON_DESTROY);
        unregisterReceiver(mActionReceiver);
        unregisterReceiver(mEsmBroadcastReceiver);

        try {
            VehiclePowerServiceManager.getInstance()
                    .unsubscribe(mVehiclePowerListenerImpl, this.getClass().getCanonicalName());
        } catch (RemoteException e) {
            mLogdog.w(ON_DESTROY, "can't unsubscribe from VPM: " + e);
        }

        if (mCmsReceiver != null) {
            unregisterReceiver(mCmsReceiver.asReceiver());
        }

        getLocalService(IBtManager.class).getBtProfileAdapter().stopListeningProfiles(this);

        mHandler.removeCallbacksAndMessages(null);
        mDeviceInformationManager.destroy();
        mCallbackManager.destroy();
        mActionReceiver.destroy();
        mService.stop();

        mCountryCodeTableListener.stopObserving();
        mUEventObserver.stopObserving();

        super.onDestroy();
    }

    @NonNull
    public Handler createHandler() {
        return new Handler();
    }

    private void initDeviceInformationManager(@Nullable Intent intent) {
        mLogdog.m(INIT_DEVICE_INFORMATION_MANAGER, intent);

        mDeviceInformationManager.open(this);
        mDeviceInformationManager.restoreDevices();
    }

    private void registerToExtendedServiceManager(@Nullable Intent intent) {
        mLogdog.m(REGISTER_TO_EXTENDED_SERVICE_MANAGER, intent);

        ServiceConnection connection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(
                            @NonNull ComponentName name, @Nullable IBinder service) {
                        mLogdog.m(
                                REGISTER_TO_EXTENDED_SERVICE_MANAGER,
                                "onServiceConnected name:" + name + ",binder:" + service);
                        setupExternalServices(service);
                        sendRestartIntent();
                        unbindService(this);
                    }

                    @Override
                    public void onServiceDisconnected(@NonNull ComponentName name) {
                        mLogdog.m(
                                REGISTER_TO_EXTENDED_SERVICE_MANAGER,
                                "onServiceDisconnected name:" + name);
                    }
                };
        if (intent != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            setupExternalServices(esmBinder);
            mService.onColdBoot();
        } else { // restart after low-mem killer
            try {
                Intent bindEmsIntent = buildExplicitIntentForEsm();
                boolean result = bindService(bindEmsIntent, connection, Context.BIND_AUTO_CREATE);
                mLogdog.i(
                        REGISTER_TO_EXTENDED_SERVICE_MANAGER,
                        "Esm explicit bindService return " + result);
            } catch (Exception e) {
                mLogdog.w(REGISTER_TO_EXTENDED_SERVICE_MANAGER, "Esm bind failed: " + e);
            }
        }
    }

    @NonNull
    private Intent buildExplicitIntentForEsm() {
        mLogdog.m(BUILD_EXPLICIT_INTENT_FOR_ESM);
        final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.extendedservicemanager";
        final String ESM_SERVICE = ".ExtSrvMngService";
        Intent intent = new Intent(ESM_PACKAGE + ESM_SERVICE);
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + ESM_SERVICE);
        return intent;
    }

    private void setupExternalServices(@Nullable IBinder binder) {
        mLogdog.m(SETUP_EXTERNAL_SERVICES, binder);
        mExtSrvManager = getExtSrvMngFromBinder(binder);

        setupFirewallService();

        mExtSrvManager.addService(Const.CMS_SERVICE, mService);
        vpsStartCompleteNotification();
    }

    @Nullable
    protected ExtSrvManager getExtSrvMngFromBinder(@Nullable IBinder binder) {
        ExtSrvManager.setBinder(binder);
        return ExtSrvManager.getInstance();
    }

    private void setupFirewallService() {
        mLogdog.m(SETUP_FIREWALL_SERVICE);
        new Runnable() {
            public void run() {
                IBinder binder = mExtSrvManager.getService(FIREWALL_SERVICE);
                mLogdog.i(
                        SETUP_EXTERNAL_SERVICES,
                        "firewall binder: " + (binder != null ? "set" : "null"));
                if (binder != null) {
                    mFirewallWrapper.setFirewallBinder(binder);
                } else {
                    mHandler.postDelayed(
                            this, getResources().getInteger(R.integer.service_delay_millis));
                }
            }
        }.run();
    }

    @NonNull
    protected VehicleConfigManager getVehicleConfigService() {
        mLogdog.m(SETUP_VEHICLE_CONFIG_SERVICE);

        if (mVehicleConfigManager == null) {
            IBinder binder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);

            VehicleConfigManager.setReaderBinder(binder);
            mVehicleConfigManager = VehicleConfigManager.getInstance();
        }
        return mVehicleConfigManager;
    }

    private void sendRestartIntent() {
        mLogdog.m(SEND_RESTART_INTENT);
        Intent sendIntent = new Intent();
        sendIntent.setAction(Const.CMS_RESTART_ACTION_INTENT);
        sendBroadcastAsUser(sendIntent, Process.myUserHandle(), Const.ACCESS_MELCO_SERVICES);
    }

    @NonNull
    public BtManagerImpl getBtAdapter() {
        return (BtManagerImpl) getLocalService(IBtManager.class);
    }

    @NonNull
    public Runtime getSystemRuntime() {
        return Runtime.getRuntime();
    }

    @Override
    @Nullable
    public String getSystemProperty(@NonNull String key) {
        return SystemProperties.get(key, null);
    }

    @Override
    public void setSystemProperty(@NonNull String key, @Nullable String val) {
        mLogdog.i(SET_SYSTEM_PROPERTY, "k:" + key + ",v:" + val);
        try {
            SystemProperties.set(key, val);
        } catch (Exception e) {
            mLogdog.w(SET_SYSTEM_PROPERTY, "Exception: " + e);
        }
    }

    @NonNull
    public CountryCodeTableProvider getOriginalCountryCodeTable() {
        mLogdog.i(GET_COUNTRY_CODE_TABLE_PROVIDER, "Regular table was applied");
        return new OriginalCountryCodeTableProvider();
    }

    @Nullable
    protected CountryCodeTableProvider getDealerCountryCodeTable() {
        CountryCodeTableProvider result = null;

        String path =
                getSharedPreferences()
                        .getString(
                                COUNTRY_CODE_TABLE_ROOT_PATH_KEY,
                                DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH);
        File dealerTable = new File(path + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);

        if (dealerTable.exists()) {
            try {
                InputStream is = new FileInputStream(dealerTable);
                result = new CountryCodeTableProvider(is);
                mLogdog.i(GET_COUNTRY_CODE_TABLE_PROVIDER, "Substitute table was applied");
            } catch (IOException e) {
                mLogdog.w(GET_COUNTRY_CODE_TABLE_PROVIDER, e);
            }
        }
        return result;
    }

    @Nullable
    public CountryCodeTableProvider getCountryCodeTableProvider() {
        CountryCodeTableProvider result = getDealerCountryCodeTable();
        if (result == null) {
            result = getOriginalCountryCodeTable();
        }
        return result;
    }

    @Nullable
    public StatePriorityTable getStatePriorityTable() {
        StatePriorityTable result = null;
        try {
            InputStream is = getAssets().open(StatePriorityTableProvider.STATE_PRIORITY_TABLE_NAME);
            result = new StatePriorityTableProvider(is).readTable();
        } catch (IOException e) {
            mLogdog.w(GET_STATE_PRIORITY_TABLE, "StateTransitionTable cannot be read: " + e);
        } catch (TableValidationException e) {
            mLogdog.w(GET_STATE_PRIORITY_TABLE, "Validation table error: " + e);
        }
        return result;
    }

    @Nullable
    public IBinder getService(@Nullable String name) {
        return ServiceManager.getService(name);
    }

    @NonNull
    public FirewallWrapper getFirewall() {
        return getMelcoService(FirewallWrapper.class);
    }

    @Override
    @Nullable
    public Object getSystemService(@Nullable String name) {
        if (BT_ADAPTER_WRAPPER.equals(name)) {
            return new BtAdapterWrapper(BluetoothAdapter::getDefaultAdapter);
        }
        return super.getSystemService(name);
    }

    @Override
    @NonNull
    public <T> T getLocalService(@Nullable Class<T> srvClass) {
        T result;
        if (CmsUEventObserver.class.equals(srvClass)) {
            if (mUEventObserver == null) {
                mUEventObserver = new CmsUEventObserver(this);
            }
            result = srvClass.cast(mUEventObserver);
        } else if (IUsbManager.class.equals(srvClass)) {
            if (mUsbManager == null) {
                mUsbManager = new UsbManagerImpl(this);
            }
            result = srvClass.cast(mUsbManager);
        } else if (IDeviceInfoManager.class.equals(srvClass)) {
            result = srvClass.cast(mDeviceInformationManager);
        } else if (ICmsdClient.class.equals(srvClass)) {
            result = srvClass.cast(mCmsdClient);
        } else if (ICmsBrReceiver.class.equals(srvClass)) {
            result = srvClass.cast(mCmsReceiver);
        } else if (IBtManager.class.equals(srvClass)) {
            result = srvClass.cast(mBtManager);
        } else if (IWifiManager.class.equals(srvClass)) {
            result = srvClass.cast(mWifiManager);
        } else if (CountryCodeTableProvider.class.equals(srvClass)) {
            result = srvClass.cast(getCountryCodeTableProvider());
        } else if (IConnectionManagementService.class.equals(srvClass)) {
            result = srvClass.cast(mService);
        } else if (IStateMachine.class.equals(srvClass)) {
            result = srvClass.cast(mService);
        } else if (ICallbackManager.class.equals(srvClass)) {
            result = srvClass.cast(mCallbackManager);
        } else if (IInternalCallbackManager.class.equals(srvClass)) {
            result = srvClass.cast(mCallbackManager);
        } else if (INetworkController.class.equals(srvClass)) {
            if (mNetworkController == null) {
                mNetworkController = new NetworkControllerImpl(this, new CppClient());
            }
            result = srvClass.cast(mNetworkController);
        } else if (ClientWifiConnectionManager.class.equals(srvClass)) {
            result = srvClass.cast(mClientWifiConnectionManager);
        } else {
            mLogdog.e(GET_LOCAL_SERVICE, "Unknown service type: " + srvClass);
            throw new IllegalArgumentException("Unknown service type: " + srvClass);
        }
        // Throw unchecked exception in case of unknown service
        //noinspection ConstantConditions
        return result;
    }

    @Override
    @NonNull
    public <T> T getMelcoService(@Nullable Class<T> srvClass) {
        T result;
        if (IVehicleInfoProvider.class.equals(srvClass)) {
            if (mVehicleInfoProvider.getVehicleConfigManager() == null) {
                VehicleConfigManager mng = getVehicleConfigService();
                mVehicleInfoProvider.setVehicleConfigManager(mng);
            }
            result = srvClass.cast(mVehicleInfoProvider);
        } else if (FirewallWrapper.class.equals(srvClass)) {
            result = srvClass.cast(mFirewallWrapper);
        } else {
            mLogdog.e(GET_MELCO_SERVICE, "Unknown service type: " + srvClass);
            throw new IllegalArgumentException("Unknown service type: " + srvClass);
        }
        return result;
    }

    @Nullable
    @Override
    public <T> T getAndroidService(@Nullable Class<T> srvClass) {
        T result;
        if (UsbManager.class.equals(srvClass)) {
            result = srvClass.cast(getSystemService(Context.USB_SERVICE));
        } else if (AssetManager.class.equals(srvClass)) {
            result = srvClass.cast(getAssets());
        } else if (WifiManager.class.equals(srvClass)) {
            result = srvClass.cast(getSystemService(Context.WIFI_SERVICE));
        } else {
            mLogdog.e(GET_ANDROID_SERVICE, "Unknown service type: " + srvClass);
            throw new IllegalArgumentException("Unknown service type: " + srvClass);
        }
        return result;
    }

    @Override
    @NonNull
    public Handler getContextHandler() {
        return mHandler;
    }

    @Override
    @NonNull
    public ExecutorService getSingleThreadExecutorByName(@NonNull String name) {
        return mExecutors.computeIfAbsent(name, i -> Executors.newSingleThreadExecutor());
    }

    @NonNull
    public StateTransitionTable getTransitionTable() {
        return mStateTransitionTable;
    }

    @Override
    public boolean checkFileExists(@NonNull String path) {
        return Files.exists(Paths.get(path));
    }

    @NonNull
    protected IDeviceStorage createSqlDeviceStorage() {
        return new SqlDeviceStorage();
    }

    @Override
    @NonNull
    public ICmsProperties getProperties() {
        return mProperties;
    }

    @Override
    @NonNull
    public List<String> getWirelessConfig(@NonNull String key) {
        mLogdog.m(GET_WIRELESS_CONFIG2);
        Objects.requireNonNull(key);
        if (mWirelessConfigProperties == null || mWirelessConfigProperties.isEmpty()) {
            mWirelessConfigProperties =
                    CmsUtils.loadWirelessConfigProperties(
                            this.getResources(),
                            WIRELESS_MODE_CONFIG_RESOURCE,
                            Constants.WIRELESS_MODE_CONFIG_PATH);
        }
        String propertySet = mWirelessConfigProperties.getProperty(key);
        List<String> result = new ArrayList<>();
        if (propertySet != null) {
            result = Arrays.asList(propertySet.split("\\s*,\\s*"));
        }
        mLogdog.i(GET_WIRELESS_CONFIG2, result);
        return result;
    }

    private void initProperties() {
        ICmsProperties properties = getProperties();
        properties.setProperty(USB_HUB_DEVICE_PATH, USB_HUB_DEVICE_PATH);
        properties.setProperty(LINUX_USB_DEVICE_PATH, LINUX_USB_DEVICE_PATH);
    }

    @Override
    public boolean isRejectStateMachineRequest() {
        return mRejectState;
    }

    @Override
    public void setRejectStateMachineRequestState(boolean rejectState) {
        mLogdog.m(SET_REJECT_STATE_MACHINE_REQUEST_STATE, rejectState);
        mRejectState = rejectState;
    }

    @Override
    @NonNull
    public SharedPreferences getSharedPreferences() {
        return getSharedPreferences(
                ConnectionManagementServiceImpl.class.getCanonicalName(), Context.MODE_PRIVATE);
    }
}
