/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.getObjectAsString;
import static com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager.TO_REMOVE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.CANCEL_ACTIVATING_PROJECTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.CHANGE_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.CLEAR_ACTION_QUEUE2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.CONNECT_HFP_DEVICE_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.DISCONNECT_BT_DEVICES_BY_QUERY_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.DISCONNECT_OTHER_BT_DEVICES_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.ENFORCE_CMS_SERVICE_PERMISSION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.FINISH_REQUEST_PROJECTION3;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.FORCE_RESET_PROJECTION_CALLBACK;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.FORCE_WIRELESS_DISABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.FORCE_WIRELESS_ENABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.FORGET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_AND_DEC_SUSPEND_WIRELESS_NUM;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_AP_INTERFACE_NAME;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_AVAILABLE_BLUETOOTH_DEVICES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_BLUETOOTH_OOB_INFO;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_DEVICES_BY_QUERY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_MEDIA_HUB_DESCRIPTORS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_USB_CONNECTED_DEVICES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.GET_USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.INC_AND_GET_SUSPEND_WIRELESS_NUM;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.IS_ROLE_SWITCH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.ON_COLD_BOOT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.QUEUE_ACTION1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.RELEASE_PROJECTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_ACTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_ACTION_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_PROJECTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_PROJECTION_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_SWITCH_WIFI;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_SWITCH_WIFI_ADAPTERS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.REQUEST_USB_MODE2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.RESTORE_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SETUP_WIFI_AP_WITH_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SET_PROJECTION_CHANNEL_FOR_DEBUG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SET_SWITCH_MODE_FLAG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SET_USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.STOP_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SUSPEND_WIRELESS1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SWITCH_BT_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.SWITCH_WIFI_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.TURN_OFF_BLUETOOTH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.TURN_OFF_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.TURN_ON_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.UNSET_SWITCH_MODE_FLAG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.UPDATE_BT_CONNECTION_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.UPDATE_BT_DEVICES_INFO_LIST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.ConnectionManagementServiceImplEnum.UPDATE_CAPABILITY_STATES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CONNECTION_MANAGEMENT_SERVICE_IMPL;
import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_NAME_EXISTS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ACCESS_MELCO_CMS_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.BAND_IS_NOT_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_MERGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.CountryCodeTableSpecialValues.MODE_NOT_SUPPORTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.MERGED_FROM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_START;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_NCM_IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_MTP_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_5HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.ALL_CAPABILITIES;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.getProjectionCapabilities;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.getWirelessProjectionCapabilities;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;
import static java.util.Arrays.asList;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.IBluetooth;
import android.bluetooth.IBluetoothManager;
import android.bluetooth.IBluetoothManagerCallback;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.usb.UsbDevice;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Pair;
import android.util.SparseArray;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListener;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.CountryCodeSubstitutor;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.OffModeController;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.ActionConsumer;
import com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiModeCbWrapper;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.BtHfpDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiParameter;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/** IConnectionManagementService implementation */
public class ConnectionManagementServiceImpl extends IConnectionManagementService.Stub
        implements IStateMachine {

    private static final LogCMS mLog = new LogCMS("CMSI", "CMSImpl");
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CONNECTION_MANAGEMENT_SERVICE_IMPL);
    private static final String EXCEPTION_TEXT =
            "Permission " + ACCESS_MELCO_CMS_WIFI + " is required to ";

    private static final int TBM_VID = 0x2be9;
    private static final int SETUP_WIFI_AP_TIMEOUT_IN_MS = 5000;
    private static final int BLUETOOTH_ACTION_WAITING_TIMEOUT_IN_MS = 10000;
    private static final int BLUETOOTH_FILTER_DEBOUNCE_IN_MS = 30000;
    private static final int CREATION_DELAY_IN_MS = 200;

    public static final String OFF_MODE_SAVED_BAND = ".cms.off_mode_band";
    public static final String OFF_MODE_SAVED_CAP = ".cms.off_mode_cap";

    private static final String SUSPEND_NUMBER_KEY = "suspend_number_key";

    public static final String WHITESPACE = "[ ]+";

    private final ConnectionManagementService mContext;
    private final CallbackManager mCallbackManager;
    private final CmsActionBroadcastReceiver mActionBroadcastReceiver;
    private SparseArray<UsbDevice> mProjectionUsbDevice;
    private final Object mRoleSwitchDevicesLock = new Object();

    private boolean mDeviceMirrorManagerRegistered = false;
    private DeviceMirrorManager mDeviceMirrorManager = null;
    private IDeviceManagerService mDeviceManager = null;
    private DeviceMirrorListenerImpl mDeviceMirrorListenerProxy;
    private ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    private Pair<Integer, LockableCmsCallback> mLockableCmsCallback;
    private DeviceMirrorDevice mDeviceMirrorDevice;

    private String mLastWifiApCapability = CAP_WIFI_CARPLAY;
    private int mLastWifiApBand = WIFI_5HGZ_BAND;

    /** Callback is used to connect to IBluetooth */
    private final DeviceInformationManager mDeviceInformationManager;

    private final Handler mRequestHandler;

    private boolean mSuspended = false;

    private final OffModeController mOffModeController;

    private final DeferredActionsHandler mDeferredActionsHandler = new DeferredActionsHandler();

    private final Map<String, Runnable> mAutoCancelingPairingRequests = new HashMap<>();

    public ConnectionManagementServiceImpl(
            ConnectionManagementService context,
            CallbackManager callbackManager,
            CmsActionBroadcastReceiver receiver,
            DeviceInformationManager manager) {
        mContext = context;
        mCallbackManager = callbackManager;
        mActionBroadcastReceiver = receiver;
        mDeviceInformationManager = manager;
        mDeviceMirrorListenerProxy = new DeviceMirrorListenerImpl(context, this);
        mRequestHandler = mContext.createHandler();
        mProjectionUsbDevice = new SparseArray<>();
        mOffModeController = new OffModeController(mContext);
    }

    void stop() {
        mLog.d("#stop");
        int methodNum = ConnectionManagementServiceImplEnum.STOP.ordinal();
        if (mDeviceMirrorManager != null) {
            mLog.uml1("CMS->DMM:unregisterListener()");
            mDeviceMirrorManager.unregisterListener(mDeviceMirrorListenerProxy);
        } else {
            mLogdog.w(methodNum, "mDeviceMirrorManager == null");
            mLog.umle1("CMS->DMM:error unregisterListener mDeviceMirrorManager == null");
        }
        mRequestHandler.removeCallbacksAndMessages(null);
    }

    /**
     * Reset state of all device of CMS and drop action queue.
     *
     * @param onlyProjection should be true if only projection requests should be dropped from
     *     action queue.
     */
    protected void resetCms(boolean onlyProjection) {
        mLogdog.m(ConnectionManagementServiceImplEnum.RESET_CMS2);
        clearActionQueue(onlyProjection);
        forceResetProjectionCallback();
    }

    @NonNull
    public CallbackManager getCallbackManager() {
        return mCallbackManager;
    }

    @NonNull
    public DeviceMirrorListenerImpl getDeviceMirrorListenerImpl() {
        return mDeviceMirrorListenerProxy;
    }

    /**
     * Get bluetooth Oob information from bt adapter.
     *
     * @return BluetoothOobInfo
     */
    @Override
    @NonNull
    public BluetoothOobInfo getBluetoothOobInfo() {
        mLog.d("call getBluetoothOobInfo()");
        mLogdog.m(GET_BLUETOOTH_OOB_INFO, "call getBluetoothOobInfo()");

        IBtManager defaultAdapter = mContext.getLocalService(IBtManager.class);
        String name = defaultAdapter.getName();
        String address = defaultAdapter.getAddress();
        IBinder btBinder = mContext.getService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);
        IBluetoothManagerCallback btCallback =
                new IBluetoothManagerCallback.Stub() {

                    @Override
                    public void onBluetoothServiceUp(IBluetooth iBluetooth) {}

                    @Override
                    public void onBluetoothServiceDown() {}

                    @Override
                    public void onBrEdrDown() {}
                };

        int deviceClass = 0;
        if (btBinder != null) {
            IBluetoothManager iBluetoothManager = getIBluetoothManagerFromBinder(btBinder);
            try {
                IBluetooth iBluetooth = iBluetoothManager.registerAdapter(btCallback);
                if (iBluetooth != null) {
                    BluetoothClass bluetoothClass = iBluetooth.getBluetoothClass();
                    if (bluetoothClass != null) {
                        deviceClass = bluetoothClass.getClassOfDevice();
                    } else {
                        /* TODO: Research why iBluetooth service(AOSP) returns null bluetoothClass*/
                        mLog.d("bluetoothClass is null, but iBluetooth is " + iBluetooth);
                        mLogdog.w(
                                GET_BLUETOOTH_OOB_INFO,
                                "bluetoothClass is null, but iBluetooth is " + iBluetooth);
                    }
                }
                iBluetoothManager.unregisterAdapter(btCallback);
            } catch (RemoteException re) {
                mLog.e("IBluetooth cannot be achieved", re);
                mLogdog.m(GET_BLUETOOTH_OOB_INFO, "IBluetooth cannot be achieved", re);
            }
        }
        if (name == null) {
            name = "";
            mLogdog.w(GET_BLUETOOTH_OOB_INFO, "BluetoothAdapter's name is null!");
        }
        if (address == null) {
            address = "";
            mLogdog.w(GET_BLUETOOTH_OOB_INFO, "BluetoothAdapter's address is null!");
        }
        return new BluetoothOobInfo(name, address, deviceClass);
    }

    @NonNull
    protected IBluetoothManager getIBluetoothManagerFromBinder(@NonNull IBinder btBinder) {
        return IBluetoothManager.Stub.asInterface(btBinder);
    }

    /**
     * Write information about remote bluetooth device to the bt_config.conf
     *
     * @param name is a name of the remote bluetooth device
     * @param mac is a MAC address of the remote bluetooth device, should be in Big Endian
     * @param linkKey is a link key of the remote bluetooth device
     * @param linkKeyType is a pair information of Link Key
     * @return <code>false</code> if we have no reference to {@link IDeviceManagerService} or result
     *     of {@link IDeviceManagerService#setBluetoothOobInfo(String, String, String, int)}
     * @see {@link IConnectionManagementService#setBluetoothOobInfo(String, String, String, int)}
     */
    @Override
    public boolean setBluetoothOobInfo(
            @Nullable String name, @Nullable String linkKey, @Nullable String mac, int linkKeyType)
            throws RemoteException {
        boolean result = false;
        if (mDeviceManager != null) {
            mLogdog.m(
                    ConnectionManagementServiceImplEnum.SET_BLUETOOTH_OOB_INFO,
                    name,
                    linkKey,
                    mac,
                    linkKeyType);
            mLog.uml1("CMS->DM:setBluetoothOobInfo(" + name + "," + linkKey + "," + mac + ")");
            result = mDeviceManager.setBluetoothOobInfo(name, mac, linkKey, linkKeyType);
        }
        return result;
    }

    /**
     * Start hotspot with required band and AA/CP wireless restrictions
     *
     * <p>Also this is asynchronous operation.
     *
     * @param band can be {@link Constants#WIFI_5HGZ_BAND} to start soft AP with 5HGz or {@link
     *     Constants#WIFI_2HGZ_BAND} to start 2.4HGz.
     * @param cap can be {@link DeviceCapability#CAP_WIFI_ANDROIDAUTO} or {@link
     *     DeviceCapability#CAP_WIFI_ANDROIDAUTO} to start soft AP with respective country
     *     restrictions. If parameter capability is null then it will be assigned to the current
     *     STAND_BY projection capability.
     * @return return status of operation. If status is {@link Constants#SUCCESS_STATUS} then
     *     operation has been added to the queue and will be invoked. If status is {@link
     *     Constants#BAND_IS_NOT_ALLOWED} then it means soft AP cannot be started with passed band
     *     and operation will not be done.
     * @see {@link IConnectionManagementService#setupWifiApWithMode(int, String)}
     */
    @Override
    public int setupWifiApWithMode(int band, @Nullable String cap) {
        mLogdog.m(SETUP_WIFI_AP_WITH_MODE, band, cap == null ? "null" : cap);
        int result = BAND_IS_NOT_ALLOWED;

        int modeOffState = mOffModeController.setupWifiAp().getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(
                    SETUP_WIFI_AP_WITH_MODE,
                    "Setup WiFi AP with mode could not be done due to active off mode");
            mContext.getProperties().setProperty(OFF_MODE_SAVED_BAND, Integer.toString(band));
            mContext.getProperties().setProperty(OFF_MODE_SAVED_CAP, cap);
            result = STATUS_ONHOLD_DUE_TO_OFF_MODE;
        } else {
            CountryCodeRecord countryRecord =
                    mContext.getLocalService(IWifiManager.class).getCountryCodeRecord();
            if (cap == null) {
                cap = mDeviceInformationManager.getCurrentStandByWirelessCapability();
            }
            if (CAP_INVALID.equals(cap)) {
                cap = mLastWifiApCapability;
            }
            mLogdog.i(SETUP_WIFI_AP_WITH_MODE, "cap: " + cap + " countryRecord: " + countryRecord);
            if (cap != null && countryRecord != null) {
                if (countryRecord.getBand(cap, band) != MODE_NOT_SUPPORTED) {
                    IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
                    mLastWifiApBand = band;
                    mLastWifiApCapability = cap;
                    result = wifiManager.setupWifiApWithMode(band, cap);
                } else {
                    mLogdog.i(SETUP_WIFI_AP_WITH_MODE, "MODE_NOT_SUPPORTED");
                }
            }
        }
        return result;
    }

    /**
     * Start hotspot with required band.
     *
     * <p>Also this is asynchronous operation.
     *
     * @param band can be {@link Constants#WIFI_5HGZ_BAND} to start soft AP with 5HGz or {@link
     *     Constants#WIFI_2HGZ_BAND} to start 2.4HGz.
     * @return return status of operation. If status is {@link Constants#SUCCESS_STATUS} then
     *     operation has been added to the queue and will be invoked. If status is {@link
     *     Constants#BAND_IS_NOT_ALLOWED} then it means soft AP cannot be started with passed band
     *     and operation will not be done.
     * @see {@link IConnectionManagementService#setupWifiAp(int)}
     */
    @Override
    public int setupWifiAp(int band) {
        mLogdog.m(ConnectionManagementServiceImplEnum.SETUP_WIFI_AP, band);
        mLog.d("call setupWifiAp(band=" + band + ")");
        return setupWifiApWithMode(band, null);
    }

    /** Stop Wi-Fi hotspot. */
    @Override
    public void stopWifiAp() {
        mLogdog.m(STOP_WIFI_AP);
        OffModeResult offMode = mOffModeController.stopWifiAp();
        if (OffModeResult.OFF_MODE_ENABLED != offMode.getOffModeState()) {
            mContext.getLocalService(IWifiManager.class).stopWirelessLocalHotspot();
        } else {
            mLogdog.i(STOP_WIFI_AP, "Stop Wifi AP is rejected due to off mode");
        }
    }

    /**
     * Generate new Wi-Fi hotspot password and reinit AP. This is asynchronous operation
     *
     * @param callback will be called and result of operation will be passed. Valid operation
     *     results are {@link Constants#SUCCESS_STATUS} and {@link Constants#FAILURE_STATUS}
     */
    @Override
    public void resetWifiPasswordForProjection(
            @Nullable IConnectionManagementServiceCallback callback) {
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        mRequestHandler.post(() -> wifiManager.resetWifiPasswordForProjectionInternal(callback));
    }

    @Override
    public boolean switchWifiMode(int mode, boolean auto) {
        mLogdog.m(SWITCH_WIFI_MODE, mode, auto);
        boolean result;

        enforceCmsServicePermission("switchWifiMode()");

        WirelessModeInfo info = new WirelessModeInfo();
        info.setPermissions(mode);
        if (auto) {
            info.setEnabled(mode);
        }
        int modeOffState = mOffModeController.switchWifiMode(info).getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(
                    SWITCH_WIFI_MODE, "Switch WI-FI mode could not be done due to active off mode");
            result = false;
        } else {
            result = mContext.getLocalService(IWifiManager.class).switchWifiMode(info);
        }
        mLogdog.i(SWITCH_WIFI_MODE, Boolean.toString(result));
        return result;
    }

    @Override
    public boolean switchBtMode(int mode, boolean auto) {
        boolean result;
        mLogdog.m(SWITCH_BT_MODE, mode, Boolean.toString(auto));
        int modeOffState = mOffModeController.getOffMode().getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(SWITCH_BT_MODE, "Switch BT mode could not be done due to active off mode");
            result = false;
        } else {
            WirelessModeInfo info = new WirelessModeInfo();
            info.setPermissions(mode);
            if (auto) {
                info.setEnabled(mode);
            }
            result = mContext.getLocalService(IBtManager.class).switchBtMode(info);
        }
        mLogdog.i(SWITCH_BT_MODE, Boolean.toString(result));
        return result;
    }

    @Override
    @NonNull
    public WirelessModeInfo getWirelessMode() {
        WirelessModeInfo result = new WirelessModeInfo();

        WirelessModeInfo wifi = mContext.getLocalService(IWifiManager.class).getWirelessMode();
        result.replaceWifiInfo(wifi);

        WirelessModeInfo bt = mContext.getLocalService(IBtManager.class).getWirelessMode();
        result.replaceBtInfo(bt);

        return result;
    }

    /**
     * Returns list of paired and connected bt devices by Headset and A2DPSink bluetooth profiles.
     *
     * @see {@link IConnectionManagementService#getPairedAndConnectedBtDevices()}
     */
    @Override
    @NonNull
    public List<BtHfpDevice> getPairedAndConnectedBtDevices() {
        int methodNum =
                ConnectionManagementServiceImplEnum.GET_PAIRED_AND_CONNECTED_BT_DEVICES.ordinal();
        mLogdog.m(
                ConnectionManagementServiceImplEnum.GET_PAIRED_AND_CONNECTED_BT_DEVICES, methodNum);
        mLog.d("call getPairedAndConnectedBtDevices()");
        List<BtHfpDevice> pairedAndConnected =
                getAvailableBluetoothDevices().stream()
                        .filter(device -> device.getBluetoothDevice().isConnected())
                        .collect(Collectors.toList());

        mLogdog.i(methodNum, "return " + pairedAndConnected);
        mLog.d("return getPairedAndConnectedBtDevices: " + pairedAndConnected);
        return pairedAndConnected;
    }

    @Override
    public void registerListener(@NonNull IConnectionManagementServiceListener listener) {
        mLogdog.m(ConnectionManagementServiceImplEnum.REGISTER_LISTENER, listener);
        mLog.d("call registerListener(listener=" + listener + ")");
        mCallbackManager.registerListener(listener);
    }

    @Override
    public void cancelActivatingProjection() {
        mLogdog.m(CANCEL_ACTIVATING_PROJECTION);
        DeviceMirrorDevice device = mDeviceMirrorDevice;
        if (device != null) {
            BiFunction<DeviceMirrorDevice, Integer, Boolean> disconnector =
                    (mirrorDevice, linkStatus) -> {
                        boolean res = false;
                        if (mirrorDevice.getDeviceId() == device.getDeviceId()) {
                            if (LINK_STATUS_ACTIVATED.ordinal() == linkStatus) {
                                mLogdog.i(CANCEL_ACTIVATING_PROJECTION, "device : " + device);
                                boolean result = mDeviceMirrorManager.disconnect(mirrorDevice);
                                mLogdog.i(
                                        CANCEL_ACTIVATING_PROJECTION, "disconnect res: " + result);
                                res = true;
                            } else {
                                res = LINK_STATUS_DEACTIVATED.ordinal() == linkStatus;
                            }
                        }
                        return res;
                    };
            mDeviceMirrorListenerProxy.setDeviceDisconnector(disconnector);
            mDeviceMirrorManager.cancelDeviceConnection(device);
            mDeviceMirrorDevice = null;
        }
        mLogdog.i(CANCEL_ACTIVATING_PROJECTION, "device=" + device);
    }

    @Override
    public void requestProjection(
            int deviceId, int action, @Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(REQUEST_PROJECTION, deviceId, action, callback);
        int result;

        TransitionEvent event = TransitionEvent.findEventById(action);
        if (event == null) {
            result = Constants.UNKNOWN_EVENT_STATUS;
        } else if (isMtpForTbm(deviceId, action)) {
            result = Constants.CANNOT_START_MTP_FOR_TBM;
        } else if (CmsUtils.isProjectionRestricted(mContext)) {
            result = Constants.CMS_IS_NOT_READY_FOR_USING;
        } else if (isForbiddenInSuspend(event)) {
            result = FAILURE_STATUS;
        } else if (sForbiddenWireless(event)) {
            result = Constants.WIFI_AP_IS_NOT_PERMITTED;
        } else {
            result = SUCCESS_STATUS;
            requestAction(deviceId, event, callback);
        }

        if (result != SUCCESS_STATUS) {
            mLogdog.i(REQUEST_PROJECTION, "Is not performed: " + result);
            CmsUtils.safeOnFinish(callback, result);
        }
    }

    private boolean sForbiddenWireless(@NonNull TransitionEvent event) {
        boolean result = false;
        if (event.getLinkType() == DEVICE_MIRROR_TYPE_WIRELESS) {
            int permissions = getWirelessMode().getPermissions();
            int wifiApPermMask = WirelessModeInfo.WirelessMode.MODE_WIFI_AP.getMask();
            result = (permissions & wifiApPermMask) == 0;
        }
        return result;
    }

    private boolean isForbiddenInSuspend(@NonNull TransitionEvent event) {
        return mSuspended && CmsUtils.isActionForbiddenInSuspend(event);
    }

    private boolean isMtpForTbm(int deviceId, int action) {
        boolean result = false;
        if (action == EV_START_MTP_FORCE) {
            String vendorIdStr = mDeviceInformationManager.getExtraData(deviceId, USB_IDVENDOR);
            int vendorId = CmsUtils.getIntegerFromString(vendorIdStr, -1);
            result = TBM_VID == vendorId;
        }
        return result;
    }

    @Deprecated
    @Override
    public void listenRfcomm() {
        int methodNum = ConnectionManagementServiceImplEnum.LISTEN_RFCOMM.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.LISTEN_RFCOMM, methodNum);
        mLog.d("call listenRfcomm()");
        mRequestHandler.post(() -> listenRfcommInternal());
    }

    @Override
    public void unregisterListener(@NonNull IConnectionManagementServiceListener listener) {
        mLogdog.m(ConnectionManagementServiceImplEnum.UNREGISTER_LISTENER, listener);
        mLog.d("call unregisterListener(listener=" + listener + ")");
        mCallbackManager.unregisterListener(listener);
    }

    @Override
    public boolean registerUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        mLogdog.m(
                ConnectionManagementServiceImplEnum.REGISTER_USB_PORT_CHANGE_CALLBACK,
                getObjectAsString(callback));
        return mCallbackManager.registerUsbPortChangeCallback(callback);
    }

    @Override
    public boolean unregisterUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        mLogdog.m(
                ConnectionManagementServiceImplEnum.UNREGISTER_USB_PORT_CHANGE_CALLBACK,
                getObjectAsString(callback));
        return mCallbackManager.unregisterUsbPortChangeCallback(callback);
    }

    /**
     * Disconnect all bt devices connected by Headset or A2DPSink profiles except devices passes by
     * parameter.
     *
     * <p>Also this is an asynchronous operation.
     *
     * @see {@link IConnectionManagementService#disconnectOtherBtDevices(String)}
     */
    @Override
    public void disconnectOtherBtDevices(@NonNull String devices) {
        mLogdog.m(ConnectionManagementServiceImplEnum.DISCONNECT_OTHER_BT_DEVICES, devices);
        mLog.d("call disconnectOtherBtDevices(devices=" + devices + ")");
        mRequestHandler.post(() -> disconnectOtherBtDevicesInternal(devices));
    }

    /**
     * Set capabilities for device by id.
     *
     * @param deviceId
     * @param capabilities space separated list of capability
     * @see {@link DeviceCapability}
     */
    @Override
    public void setCapability(int deviceId, @NonNull String capabilities) {
        mLogdog.m(ConnectionManagementServiceImplEnum.SET_CAPABILITY, deviceId, capabilities);
        mLog.d("call setCapability(dev=" + deviceId + ",cap=" + capabilities + ")");

        if (mDeviceInformationManager.setCapability(deviceId, capabilities, true)) {
            mCallbackManager.changedDeviceStatus(
                    deviceId,
                    NOTIFY_CHANGED_CAPABILITY,
                    mDeviceInformationManager.getDeviceInformation(deviceId));
        }
    }

    /**
     * Will update capabilities and notify listeners about it. At the first the unsetCap will be
     * processed and only then setCap will be applied. The last operation will be notification
     * listeners that capabilities have been changed. Notification always will be send even if
     * capabilities already set or unset.
     *
     * @param id is an device information id
     * @param setCap is a capability set separated with space char e.g. "wifi_AA map". Parameter can
     *     empty string but should be never null
     * @param unsetCap is a string with capability set which are separated with space char e.g.
     *     "usb_ipod carplay". Parameter can empty string but should be never null.
     */
    @Override
    public void changeCapability(int id, @NonNull String setCap, @NonNull String unsetCap) {
        mLogdog.m(CHANGE_CAPABILITY, id, setCap, unsetCap);
        DeviceInformation info = mDeviceInformationManager.getDeviceInformation(id);
        if (info != null) {
            DeviceInformationManager infoManager =
                    (DeviceInformationManager) mContext.getLocalService(IDeviceInfoManager.class);
            for (String cap : unsetCap.split(WHITESPACE)) {
                if (ALL_CAPABILITIES.contains(cap)) {
                    infoManager.unsetCapability(info.getId(), cap);
                }
            }
            for (String cap : setCap.split(WHITESPACE)) {
                if (ALL_CAPABILITIES.contains(cap)) {
                    infoManager.setCapability(info.getId(), cap);
                }
            }
            mCallbackManager.changedDeviceStatus(id, NOTIFY_CHANGED_CAPABILITY, info);
        }
    }

    /**
     * Init for capability update sequence. CMS will ask all listeners to update capabilities.
     *
     * @param deviceId is a id of the device wich should be updated.
     */
    public void forceCapabilitiesUpdate(int deviceId) {
        mLogdog.m(ConnectionManagementServiceImplEnum.FORCE_CAPABILITIES_UPDATE, deviceId);
        mCallbackManager.requestCapabilitiesUpdate(deviceId);
    }

    /**
     * Remove device capability
     *
     * @param deviceId is a device id
     * @param capabilities is a capability key
     */
    @Override
    public void unsetCapability(int deviceId, @NonNull String capabilities) {
        if (mDeviceInformationManager.setCapability(deviceId, capabilities, false)) {
            mCallbackManager.changedDeviceStatus(
                    deviceId,
                    NOTIFY_CHANGED_CAPABILITY,
                    mDeviceInformationManager.getDeviceInformation(deviceId));
        }
    }

    @Override
    @NonNull
    public String getApInterfaceName() {
        mLogdog.m(GET_AP_INTERFACE_NAME);
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        String result = wifiManager.getApInterfaceName();
        mLogdog.i(GET_AP_INTERFACE_NAME, result);
        return result;
    }

    public boolean setCapabilityState(int deviceId, @NonNull String cap, int state) {
        mLog.d("setCapabilityState(" + deviceId + ", cap: " + cap + ", state: " + state + ")");
        mLogdog.m(ConnectionManagementServiceImplEnum.SET_CAPABILITY_STATE, deviceId, cap, state);

        boolean result = mDeviceInformationManager.setCapabilityState(deviceId, cap, state);
        if (result) {
            mCallbackManager.changedDeviceStatus(
                    deviceId,
                    Constants.ChangedStatusReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY,
                    mDeviceInformationManager.getDeviceInformation(deviceId));

            Pair<Integer, LockableCmsCallback> projectionCallback = mLockableCmsCallback;

            if (projectionCallback != null) {
                boolean projectionCap = getProjectionCapabilities().contains(cap);
                boolean activated = (ACTIVE & state) != 0;
                boolean deactivated = DISACTIVE == state;

                if (activated && getWirelessProjectionCapabilities().contains(cap)) {
                    mContext.getSharedPreferences()
                            .edit()
                            .putString(CmsUtils.LAST_AP_CAP_PREF, mLastWifiApCapability)
                            .commit();
                }

                if (projectionCap && (activated || deactivated)) {
                    String usbDev = mDeviceInformationManager.getExtraData(deviceId, MERGED_FROM);
                    int btDevice = CmsUtils.getIntegerFromString(usbDev, INVALID_DEVICE_ID);
                    if (projectionCallback.first == deviceId
                            || projectionCallback.first == btDevice) {
                        finishRequestProjection(cap, activated, projectionCallback);
                    }
                }
            }
        }
        return result;
    }

    private void finishRequestProjection(
            @NonNull String cap,
            boolean activated,
            @NonNull Pair<Integer, LockableCmsCallback> callback) {
        DeviceInformation di = mDeviceInformationManager.getDeviceInformation(callback.first);
        int status = -1;

        if (di == null) {
            mLogdog.w(
                    FINISH_REQUEST_PROJECTION3,
                    "Device information is null! Maybe devId is wrong?");
        } else {
            if (cap.equals(di.getExtraData(PROJECTION_START))) {
                if (activated) {
                    status = SUCCESS_STATUS;
                } else {
                    status = FAILURE_STATUS;
                }
            } else {
                if (cap.equals(di.getExtraData(PROJECTION_STOP))) {
                    if (activated) {
                        status = FAILURE_STATUS;
                    } else {
                        status = SUCCESS_STATUS;
                    }
                }
            }
        }
        if (status != -1) {
            releaseProjection(status, callback);
        }
    }

    private void releaseProjection(
            int status, @NonNull Pair<Integer, LockableCmsCallback> callback) {
        mLog.d("requestProjection: release [" + callback.first + "] status: " + status);
        mLogdog.m(RELEASE_PROJECTION, callback);
        CmsUtils.safeOnFinish(callback.second, status);
        mDeviceInformationManager.setRuntimeData(callback.first, PROJECTION_START, null);
        mDeviceInformationManager.setRuntimeData(callback.first, PROJECTION_STOP, null);
        mDeviceMirrorDevice = null;
        mLockableCmsCallback = null;
    }

    protected void forceResetProjectionCallback() {
        mLogdog.m(FORCE_RESET_PROJECTION_CALLBACK);
        Pair<Integer, LockableCmsCallback> callback = mLockableCmsCallback;
        if (callback != null) {
            releaseProjection(FAILURE_STATUS, callback);
        }
    }

    @Override
    public void setBtVisibleForPairAndConnect(@Nullable String mac, boolean isVisible) {
        mLog.d("call setBtVisibleForPairAndConnect(mac=" + mac + "," + isVisible + ")");
        mRequestHandler.post(() -> setBtVisibleForPairAndConnectInternal(mac, isVisible));
    }

    /**
     * Accept pairing from bluetooth device with given MAC address.
     *
     * <p>Also this is asynchronous operation.
     *
     * @param mac is a bluetooth MAC address of the remote device.
     * @see {@link IConnectionManagementService#acceptBluetoothPairingRequest(String)}
     */
    @Override
    public void acceptBluetoothPairingRequest(@NonNull String mac) {
        mLogdog.m(ConnectionManagementServiceImplEnum.ACCEPT_BLUETOOTH_PAIRING_REQUEST, mac);
        mLog.d("call acceptBluetoothPairingRequest(mac=" + mac + ")");
        mRequestHandler.post(() -> acceptBluetoothPairingRequestInternal(mac));
    }

    @Override
    @NonNull
    public List<UsbDevice> getUsbConnectedDevices() {
        mLogdog.m(GET_USB_CONNECTED_DEVICES);

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        return usbManager.getDeviceList();
    }

    /** Get UsbDevice structure by internal int id */
    @Nullable
    public UsbDevice getUsbDeviceById(int devId) {
        return mContext.getLocalService(IUsbManager.class).getUsbDeviceById(devId);
    }

    /** @see IConnectionManagementService#getMediaHubDescriptors() */
    @Override
    @NonNull
    public List<MediaHubDescriptor> getMediaHubDescriptors() {
        List<MediaHubDescriptor> result =
                mContext.getLocalService(IUsbManager.class).getMediaHubDescriptors();
        mLogdog.i(GET_MEDIA_HUB_DESCRIPTORS, result);
        return result;
    }

    @Override
    public boolean forceCheckSuspendedUsbState() {
        return mContext.getLocalService(IUsbManager.class).checkSuspendConnection();
    }

    /**
     * Start bluetooth discovery. If bluetooth adapter is disabled then make it enabled and change
     * visibility to connectable and discoverable.
     *
     * <p>Also this is asynchronous operation.
     */
    @Override
    public void startBluetoothServiceDiscovery() {
        int methodNum =
                ConnectionManagementServiceImplEnum.START_BLUETOOTH_SERVICE_DISCOVERY.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.START_BLUETOOTH_SERVICE_DISCOVERY, methodNum);
        mLog.d("call startBluetoothServiceDiscovery()");
        mRequestHandler.post(() -> startBluetoothServiceDiscoveryInternal());
    }

    /**
     * Connect bonded bluetooth device via HFP profile.
     *
     * <p>Also this is asynchronoues operation.
     *
     * @param device is a bluetooth MAC of the required device.
     * @see {@link IConnectionManagementService#connectHfpDevice(String)}
     */
    @Override
    public void connectHfpDevice(@NonNull String device) {
        mLogdog.m(ConnectionManagementServiceImplEnum.CONNECT_HFP_DEVICE, device);
        mLog.d("call connectHfpDevice(device=" + device + ")");
        mRequestHandler.post(() -> connectHfpDeviceInternal(device));
    }

    /**
     * Get available bluetooth devices connected via Headset and A2DPSink profiles.
     *
     * @return non <code>null</code> list of {@link BtHfpDevice}.
     * @see {@link IConnectionManagementService#getAvailableBluetoothDevices()}
     */
    @Override
    @NonNull
    public List<BtHfpDevice> getAvailableBluetoothDevices() {
        mLogdog.m(GET_AVAILABLE_BLUETOOTH_DEVICES);
        BluetoothProfileListenerAdapter btProfileAdapter =
                mContext.getLocalService(IBtManager.class).getBtProfileAdapter();

        List<BluetoothDevice> headsetDevices =
                btProfileAdapter
                        .getProfileListener(BluetoothProfile.HEADSET_CLIENT)
                        .getConnectedDevices();
        List<BluetoothDevice> a2dpDevices =
                btProfileAdapter
                        .getProfileListener(BluetoothProfile.A2DP_SINK)
                        .getConnectedDevices();

        List<BtHfpDevice> hfpDevices = new ArrayList<>();
        Set<BluetoothDevice> devices = mContext.getBtAdapter().getBondedDevices();
        if (devices != null) {
            for (BluetoothDevice device : devices) {
                boolean isHeadset = headsetDevices.contains(device);
                boolean isa2dp = a2dpDevices.contains(device);
                boolean isRfComm = (isHeadset || isa2dp) ^ device.isConnected();
                hfpDevices.add(new BtHfpDevice(device, isHeadset, isa2dp, isRfComm));
            }
        } else {
            mLogdog.w(GET_AVAILABLE_BLUETOOTH_DEVICES, "BoundedDevices are null!");
        }
        mLogdog.i(GET_AVAILABLE_BLUETOOTH_DEVICES, "return hfpDevices=" + hfpDevices);
        return hfpDevices;
    }

    @Override
    @NonNull
    public List<DeviceInformation> getDevices() {
        return getDevicesByQuery(new DeviceQuery());
    }

    /**
     * Returns devices based on DeviceQuery filter rules
     *
     * @see IConnectionManagementService#getDevicesByQuery(DeviceQuery)
     */
    @Override
    @NonNull
    public List<DeviceInformation> getDevicesByQuery(@NonNull DeviceQuery query) {
        mLogdog.m(GET_DEVICES_BY_QUERY, query);
        List<DeviceInformation> all = mDeviceInformationManager.getDevices();
        List<DeviceInformation> ret = query.eval(all);
        // device merged to another one and should not be available for clients
        ret.removeIf(di -> di.getFlag(TO_REMOVE));

        mLogdog.i(GET_DEVICES_BY_QUERY, "return=" + ret.size());
        mLogdog.i(GET_DEVICES_BY_QUERY, "return=" + ret);
        return ret;
    }

    /**
     * Returns single device information
     *
     * @param devId is a device information ID
     * @return DeviceInformation instance or null if devId is wrong
     */
    @Nullable
    @Override
    public DeviceInformation getDeviceInformation(int devId) {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_DEVICE_INFORMATION, devId);
        DeviceInformation info = mDeviceInformationManager.getDeviceInformation(devId);
        if (info != null && info.getFlag(TO_REMOVE)) {
            // device merged to another one and should not be available for clients
            info = null;
        }
        mLogdog.i(ConnectionManagementServiceImplEnum.GET_DEVICE_INFORMATION, "return=" + info);
        if (info != null) {
            String extra = info.getExtraData().toString();
            for (int start = 0; start < extra.length(); start += 127) {
                int end = Math.min(start + 127, extra.length());
                String extraPart = extra.substring(start, end);
                mLogdog.i(ConnectionManagementServiceImplEnum.GET_DEVICE_INFORMATION, extraPart);
            }
        }
        return info;
    }

    @Override
    public void setDeviceExtraData(int deviceId, @NonNull String key, @Nullable String value) {
        mLogdog.m(ConnectionManagementServiceImplEnum.SET_DEVICE_EXTRA_DATA1, deviceId, key, value);
        mLog.d("call setDeviceExtraData(dev=" + deviceId + ",key=" + key + ",value=" + value + ")");
        mDeviceInformationManager.setExtraData(deviceId, key, value);

        if (BT_ADDRESS.equals(key)) {
            DeferredActionsHandler defer =
                    mContext.getLocalService(IStateMachine.class).getDeferredHandler();
            defer.notifyBtDeviceAddForUsbConnectedDevice(value, deviceId);
        }
    }

    @Override
    public void setSwitchModeFlag(int deviceId) {
        mLogdog.m(SET_SWITCH_MODE_FLAG, deviceId);

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);

        usbManager.setSwitchModeFlag(deviceId);

        IVehicleInfoProvider vehicleInfo = mContext.getMelcoService(IVehicleInfoProvider.class);
        VehicleLine vehicleLine = vehicleInfo.getVehicleLine();
        if (UsbUtils.isNcmRoleSwitchSupported(vehicleLine)) {
            mLogdog.i(SET_SWITCH_MODE_FLAG, "line supported:" + vehicleLine);

            mContext.getLocalService(IDeviceInfoManager.class)
                    .setRuntimeData(deviceId, USB_NCM_IFNAME, usbManager.getNcmInterface());

            new Thread(
                            () -> {
                                mContext.getMelcoService(FirewallWrapper.class)
                                        .firewallAct(deviceId, true);
                            })
                    .start();
        }
    }

    @Override
    public void unsetSwitchModeFlag(int deviceId) {
        mLogdog.m(UNSET_SWITCH_MODE_FLAG, deviceId);
        synchronized (mRoleSwitchDevicesLock) {
            mContext.getLocalService(IUsbManager.class).unsetSwitchModeFlag(deviceId);
        }

        DeviceInformation di = mDeviceInformationManager.getDeviceInformation(deviceId);
        if (di != null) {
            if (di.getFlag(TO_REMOVE)) {
                removeDevice(deviceId);
            }
        }
    }

    public boolean isRoleSwitch(int deviceId) {
        mLogdog.m(IS_ROLE_SWITCH, deviceId);
        return mContext.getLocalService(IUsbManager.class).isRoleSwitch(deviceId);
    }

    @NonNull
    public DeviceInformation createDevice() {
        int methodNum = ConnectionManagementServiceImplEnum.CREATE_DEVICE.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.CREATE_DEVICE, methodNum);
        mLog.d("call createDevice()");

        DeviceInformation info;
        synchronized (this) {
            info = mDeviceInformationManager.createDevice();
            DeviceEvent deviceEvent = new DeviceEvent(info, ChangedStatusReason.DEVICE_CREATED);
            mCallbackManager.changedDeviceList(deviceEvent);
        }

        mLogdog.i(methodNum, "return " + info);
        mLog.d("return createDevice: " + info);
        return info;
    }

    @Override
    public boolean mergeDevices(@NonNull String mac, int deviceId) {
        int methodNum = ConnectionManagementServiceImplEnum.MERGE_DEVICES.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.MERGE_DEVICES, mac, deviceId);
        mLog.d("call mergeDevices(mac=" + mac + ",deviceId=" + deviceId + ")");

        boolean isMerged = false;
        synchronized (this) {
            DeviceInformation btDevice =
                    getDevicesByQuery(new DeviceQuery().eqBTMac(mac)).stream()
                            .findFirst()
                            .orElse(null);
            DeviceInformation usbDevice = getDeviceInformation(deviceId);

            StatePriorityTable table = mContext.getStatePriorityTable();

            if (btDevice != null && usbDevice != null && table != null) {
                Set<String> capabilities = new ArraySet<>();
                capabilities.addAll(usbDevice.getCapabilities());

                String name = usbDevice.getName();

                isMerged = mDeviceInformationManager.mergeDevices(mac, deviceId, table);

                if (isMerged) {
                    DeviceEvent de = new DeviceEvent(btDevice, DEVICE_MERGED | DEVICE_REMOVED);
                    mCallbackManager.changedDeviceList(de);

                    if (!capabilities.equals(usbDevice.getCapabilities())) {
                        mCallbackManager.changedDeviceStatus(
                                usbDevice.getId(), NOTIFY_CHANGED_CAPABILITY, usbDevice);
                    }
                    if (!TextUtils.equals(name, usbDevice.getName())) {
                        mCallbackManager.changedDeviceStatus(
                                usbDevice.getId(),
                                ChangedStatusReason.NOTIFY_CHANGED_NAME,
                                usbDevice);
                    }

                    queueAction(() -> mDeviceInformationManager.removeDevice(btDevice.getId()));

                    DeferredActionsHandler deferredActionsHandler =
                            mContext.getLocalService(IStateMachine.class).getDeferredHandler();
                    deferredActionsHandler.notifyBtDeviceAddForUsbConnectedDevice(mac, deviceId);
                }
            }
        }
        mLogdog.i(methodNum, "return=" + (isMerged ? "OK" : "Error"));
        mLog.d("return mergeDevices: " + (isMerged ? "OK" : "Error"));
        return isMerged;
    }

    /**
     * Add Bt device information to the ConnectionManagementService storage
     *
     * @param name paired bluetooth device name
     * @param mac paired bluetooth MAC address
     * @return non <code>null</code> of {@link AddBtDeviceResult} instance with device id and result
     *     descriptor.
     */
    @Override
    @NonNull
    public AddBtDeviceResult addBtDevice(@Nullable String name, @Nullable String mac) {
        int methodNum = ConnectionManagementServiceImplEnum.ADD_BT_DEVICE.ordinal();
        mLog.d("call addBtDevice(name=" + name + ",mac=" + mac + ")");
        mLogdog.m(ConnectionManagementServiceImplEnum.ADD_BT_DEVICE, name, mac);

        AddBtDeviceResult result = null;
        synchronized (this) {
            mac = mac == null ? "" : mac;
            DeviceInformation info =
                    getDevicesByQuery(new DeviceQuery().eqBTMac(mac)).stream()
                            .findFirst()
                            .orElse(null);

            name = name == null ? "" : name;
            boolean emptyName = name.isEmpty();

            if (info != null) {
                if (emptyName) {
                    result = new AddBtDeviceResult(info.getId(), BT_DEVICE_RESULT_NAME_EXISTS);
                } else {
                    result = updateDeviceName(info, name);
                }
            } else {
                if (!mac.isEmpty()) {
                    if (emptyName) {
                        mLog.e("addBtDevice: warning: createNewDevice without name");
                    }
                    result = createNewDevice(name, mac);
                }
            }
        }

        if (result == null) {
            result = new AddBtDeviceResult(INVALID_DEVICE_ID, BT_DEVICE_RESULT_ERROR);
        } else {
            if (result.getResult() == BT_DEVICE_RESULT_DEVICE_CREATED) {
                DeviceInformation info =
                        mDeviceInformationManager.getDeviceInformation(result.getDeviceId());
                if (info != null) {
                    BluetoothDevice btDevice = mContext.getBtAdapter().getRemoteDevice(mac);
                    if (btDevice != null) {
                        BluetoothProfileListenerAdapter btAdapter =
                                mContext.getLocalService(IBtManager.class).getBtProfileAdapter();
                        updateBtConnectionState(
                                info,
                                btDevice,
                                btAdapter.getA2dpListener(),
                                TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER,
                                CONN_A2DP);
                        updateBtConnectionState(
                                info,
                                btDevice,
                                btAdapter.getHeadsetListener(),
                                TransitionEvent.EV_CONNECTED_HFP_BY_PHONE,
                                CONN_HFP);

                        DeviceEvent de = new DeviceEvent(info, ChangedStatusReason.DEVICE_CREATED);
                        mRequestHandler.postDelayed(
                                () -> mCallbackManager.changedDeviceList(de), CREATION_DELAY_IN_MS);
                    }
                }
            }
        }

        mLogdog.i(methodNum, "return=" + result.getDeviceId() + "," + result.getResult());
        mLog.d("return addBtDevice: " + result);
        return result;
    }

    private void updateBtConnectionState(
            @NonNull DeviceInformation deviceInfo,
            @NonNull BluetoothDevice btDevice,
            @NonNull BluetoothProfileListener btProfile,
            @NonNull TransitionEvent event,
            @NonNull String conn) {
        mLogdog.m(UPDATE_BT_CONNECTION_STATE, deviceInfo.getId(), event);
        int state = btProfile.getConnectionState(btDevice);
        if (state == BluetoothProfile.STATE_CONNECTED) {
            deviceInfo.setConnected(conn);
            deviceInfo.setConnected(CONN_BT);
            requestAction(deviceInfo.getId(), event, null);
        }
    }

    /**
     * Create new device and set name and Bt Mac address
     *
     * @param name of the added device. Must not be <code>null</code>
     * @param mac is a Bt Mac address of the added device. Must not be <code>null</code>
     * @return <code>null</code> if new {@link DeviceInformation} cannot be created or properties
     *     for cannot be set. Will return {@link AddBtDeviceResult} instance with device id of the
     *     new device and result {@link AddBtDeviceResult#BT_DEVICE_RESULT_DEVICE_CREATED}
     */
    @Nullable
    private AddBtDeviceResult createNewDevice(@NonNull String name, @NonNull String mac) {
        AddBtDeviceResult result = null;
        DeviceInformation di = mDeviceInformationManager.createDevice();

        int deviceId = di.getId();
        if (mDeviceInformationManager.setDeviceName(deviceId, name)
                && mDeviceInformationManager.setExtraData(deviceId, BT_ADDRESS, mac)) {
            result =
                    new AddBtDeviceResult(
                            deviceId, AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED);
        } else {
            mLog.e("Name: " + name + " or extra data: " + mac + " cannot be set");
            mDeviceInformationManager.removeDevice(deviceId);
        }

        return result;
    }

    /**
     * Update device name by Bt Mac address.
     *
     * @param info is the device for update.
     * @param name is a new name for device.
     * @return <code>null</code> if name of the reqired device cannot be updated or instance of
     *     {@link AddBtDeviceResult} with result {@link
     *     AddBtDeviceResult#BT_DEVICE_RESULT_NAME_UPDATED}.
     */
    @Nullable
    private AddBtDeviceResult updateDeviceName(
            @NonNull DeviceInformation info, @NonNull String name) {
        AddBtDeviceResult result = null;

        int deviceId = info.getId();
        if (mDeviceInformationManager.setDeviceName(deviceId, name)) {
            mCallbackManager.changedDeviceStatus(
                    deviceId, ChangedStatusReason.NOTIFY_CHANGED_NAME, info);

            result =
                    new AddBtDeviceResult(
                            deviceId, AddBtDeviceResult.BT_DEVICE_RESULT_NAME_UPDATED);
        }

        return result;
    }

    /**
     * Remove device from list by identifier.
     *
     * @param deviceId is an id of device to be removed
     * @return one of the value defined in {@link Constants.RemoveDeviceStatus}
     */
    @Override
    public int removeDevice(int deviceId) {
        int result;
        int methodNum = ConnectionManagementServiceImplEnum.REMOVE_DEVICE.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.REMOVE_DEVICE, deviceId);
        mLog.d("call removeDevice(dev=" + deviceId + ")");

        IBtManager btManager = mContext.getLocalService(IBtManager.class);
        btManager.removeBond(deviceId);

        boolean canBeRemoved;
        synchronized (mRoleSwitchDevicesLock) {
            mDeviceInformationManager.setExtraData(deviceId, TO_REMOVE, Boolean.TRUE.toString());
            canBeRemoved = !isRoleSwitch(deviceId);

            mContext.getMelcoService(FirewallWrapper.class).cleanUpDevice(deviceId);
        }

        result = canBeRemoved ? doRemove(deviceId) : Constants.RemoveDeviceStatus.REMOVE_LATER;

        mLogdog.i(methodNum, "return " + result);
        mLog.d("return removeDevice: " + result);
        return result;
    }

    private int doRemove(int deviceId) {
        int result = Constants.RemoveDeviceStatus.ERROR;
        DeviceInformation di = mDeviceInformationManager.getDeviceInformation(deviceId);
        if (di != null) {
            for (String cap : di.getCapabilityStatus().keySet()) {
                setCapabilityState(deviceId, cap, DeviceCapabilityState.DISACTIVE);
            }

            synchronized (this) {
                if (mDeviceInformationManager.removeDevice(deviceId)) {
                    result = Constants.RemoveDeviceStatus.REMOVED;

                    DeviceEvent event = new DeviceEvent(di, DEVICE_REMOVED);
                    mCallbackManager.changedDeviceList(event);
                } else {
                    result = Constants.RemoveDeviceStatus.ERROR;
                }
            }
        }
        return result;
    }

    /**
     * Notify if some device asks for pairing with passKey
     *
     * @param mac of device which asks for pairing
     * @param passKey passKey is key which was passed for pairing
     */
    @Override
    public void notifyBluetoothPairingRequest(@NonNull String mac, @NonNull String passKey) {
        int methodNum =
                ConnectionManagementServiceImplEnum.NOTIFY_BLUETOOTH_PAIRING_REQUEST1.ordinal();
        mLogdog.m(
                ConnectionManagementServiceImplEnum.NOTIFY_BLUETOOTH_PAIRING_REQUEST1,
                mac,
                passKey);
        mLog.d("call notifyBluetoothPairingRequest(mac=" + mac + ",passKey=" + passKey + ")");
        if (mac.isEmpty() || passKey.isEmpty()) {
            mLog.e("notifyBluetoothPairingRequest. Empty mac or passKey values.");
            mLogdog.i(methodNum, "Empty mac or passKey values.");
            return;
        }
        mCallbackManager.notifyBluetoothPairingRequest(mac, passKey);
    }

    /**
     * Return last used device id regarding the capability
     *
     * @param capability
     * @return deviceId, if none return {@link Constants#INVALID_DEVICE_ID}
     */
    @Override
    public int getLastUsedDeviceId(@NonNull String capability) {
        int methodNum = ConnectionManagementServiceImplEnum.GET_LAST_USED_DEVICE_ID.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_LAST_USED_DEVICE_ID, capability);
        mLog.d("call getLastUsedDeviceId(capability=" + capability + ")");
        int lastUsedDeviceId = mDeviceInformationManager.getLastUsedDeviceId(capability);
        mLogdog.i(methodNum, "return " + lastUsedDeviceId);
        mLog.d("return getLastUsedDeviceId: " + lastUsedDeviceId);
        return lastUsedDeviceId;
    }

    /**
     * Return last active capability regarding the device
     *
     * @param deviceId
     * @return active capability, if none return {@link
     *     DeviceInformation.DeviceCapability#CAP_INVALID}
     */
    @Override
    @NonNull
    public String getLastActivedCapability(int deviceId) {
        int methodNum = ConnectionManagementServiceImplEnum.GET_LAST_ACTIVED_CAPABILITY.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_LAST_ACTIVED_CAPABILITY, deviceId);
        mLog.d("call getLastActivedCapability(dev=" + deviceId + ")");
        String lastActivedCapability = mDeviceInformationManager.getLastActivedCapability(deviceId);
        mLogdog.i(methodNum, "return lastActivedCapability=" + lastActivedCapability);
        mLog.d("return getLastActivedCapability: " + lastActivedCapability);
        return lastActivedCapability;
    }

    /**
     * Clear last used device id regarding the capability
     *
     * @param capability
     */
    @Override
    public void clearLastUsedDeviceId(@NonNull String capability) {
        mLogdog.m(ConnectionManagementServiceImplEnum.CLEAR_LAST_USED_DEVICE_ID, capability);
        mLog.d("call clearLastUsedDeviceId(capability=" + capability + ")");
        mDeviceInformationManager.clearLastUsedDeviceId(capability);
    }

    /**
     * Clear last active capability regarding the device
     *
     * @param deviceId
     */
    @Override
    public void clearLastActivedCapability(int deviceId) {
        mLogdog.m(ConnectionManagementServiceImplEnum.CLEAR_LAST_ACTIVED_CAPABILITY, deviceId);
        mLog.d("call clearLastActivedCapability(dev=" + deviceId + ")");
        mDeviceInformationManager.clearLastActivedCapability(deviceId);
    }

    /**
     * Turn on Wi-Fi AP and Bluetooth
     *
     * @param stateResolver - callback for checking wireless modules state, called for each adapter
     *     separately (two times)
     * @see {@link Constants.WirelessSwitcherEvent}
     */
    @Override
    public void turnOnWireless(@Nullable IConnectionManagementServiceCallback stateResolver) {
        mLogdog.m(TURN_ON_WIRELESS, stateResolver != null ? stateResolver : "null");
        OffModeResult offMode = mOffModeController.turnOnWireless();
        if (OffModeResult.OFF_MODE_ENABLED != offMode.getOffModeState()) {
            mContext.getLocalService(IBtManager.class).turnOnWireless(stateResolver);
            mContext.getLocalService(IWifiManager.class).turnOnWireless(stateResolver);
        } else {
            mLogdog.i(TURN_ON_WIRELESS, "Turn on wireless is delayed due to off mode");
            CmsUtils.safeOnFinish(stateResolver, STATUS_ONHOLD_DUE_TO_OFF_MODE);
        }
    }

    /**
     * Turn off Wi-Fi STA and Bluetooth
     *
     * @param stateResolver - callback for checking wireless modules state, called for each adapter
     *     separately (two times)
     * @see {@link Constants.WirelessSwitcherEvent}
     */
    @Override
    public void turnOffWireless(@Nullable IConnectionManagementServiceCallback stateResolver) {
        mLogdog.m(TURN_OFF_WIRELESS, stateResolver);
        OffModeResult offMode = mOffModeController.turnOffWireless();
        if (OffModeResult.OFF_MODE_ENABLED != offMode.getOffModeState()) {
            mContext.getLocalService(IWifiManager.class).turnOffWireless(stateResolver);
            mContext.getLocalService(IBtManager.class).turnOffWireless(stateResolver);
        } else {
            mLogdog.i(TURN_OFF_WIRELESS, "Turn off wireless is delayed due to off mode");
            CmsUtils.safeOnFinish(stateResolver, STATUS_ONHOLD_DUE_TO_OFF_MODE);
        }
    }

    /**
     * @see {@link
     *     IConnectionManagementService#turnOffBluetooth(IConnectionManagementServiceCallback)}
     */
    @Override
    public void turnOffBluetooth(@Nullable IConnectionManagementServiceCallback cb) {
        mLogdog.m(TURN_OFF_BLUETOOTH, cb);
        OffModeResult offMode = mOffModeController.turnOffBluetooth();
        if (OffModeResult.OFF_MODE_ENABLED != offMode.getOffModeState()) {
            mContext.getLocalService(IBtManager.class).turnOffWireless(cb);
        } else {
            mLogdog.i(TURN_OFF_BLUETOOTH, "Turn off bluetooth is delayed due to off mode");
            CmsUtils.safeOnFinish(cb, STATUS_ONHOLD_DUE_TO_OFF_MODE);
        }
    }

    private int incAndGetSuspendWirelessNum() {
        SharedPreferences prefs = mContext.getSharedPreferences();
        int suspendNumber = prefs.getInt(SUSPEND_NUMBER_KEY, 0);
        suspendNumber++;
        prefs.edit().putInt(SUSPEND_NUMBER_KEY, suspendNumber).apply();
        mLogdog.i(INC_AND_GET_SUSPEND_WIRELESS_NUM, suspendNumber);
        return suspendNumber;
    }

    private int getAndDecSuspendWirelessNum() {
        SharedPreferences prefs = mContext.getSharedPreferences();
        int suspendNumber = prefs.getInt(SUSPEND_NUMBER_KEY, 0);
        int result = suspendNumber;
        suspendNumber--;
        if (suspendNumber <= 0) {
            prefs.edit().remove(SUSPEND_NUMBER_KEY).apply();
        } else {
            prefs.edit().putInt(SUSPEND_NUMBER_KEY, suspendNumber).apply();
        }

        mLogdog.i(GET_AND_DEC_SUSPEND_WIRELESS_NUM, result);
        return result;
    }

    @Override
    public void suspendWireless(@Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(SUSPEND_WIRELESS1, callback == null ? "null" : callback.hashCode());
        int modeOffState = mOffModeController.getOffMode().getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(
                    RESTORE_WIRELESS, "Suspend wireless could not be done due to active off mode");
            CmsUtils.safeOnFinish(callback, REJECT_DUE_TO_OFF_MODE);
        } else {
            IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
            IBtManager btManager = mContext.getLocalService(IBtManager.class);
            int suspendNum = incAndGetSuspendWirelessNum();

            wifiManager.suspendWireless(suspendNum, callback);
            btManager.suspendWireless(suspendNum, callback);

            mSuspended = true;
        }
    }

    @Override
    public void restoreWireless(@Nullable IConnectionManagementServiceCallback stateResolver) {
        mLogdog.m(RESTORE_WIRELESS, stateResolver == null ? "null" : stateResolver.hashCode());
        int modeOffState = mOffModeController.getOffMode().getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(
                    RESTORE_WIRELESS, "Restore wireless could not be done due to active off mode");
            CmsUtils.safeOnFinish(stateResolver, REJECT_DUE_TO_OFF_MODE);
        } else {
            IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
            IBtManager btManager = mContext.getLocalService(IBtManager.class);
            int suspendNum = getAndDecSuspendWirelessNum();
            if (suspendNum > 0) {
                wifiManager.restoreWireless(suspendNum, stateResolver);
                btManager.restoreWireless(suspendNum, stateResolver);
            } else {
                mLogdog.i(RESTORE_WIRELESS, "Nothing to restore");
            }
            mSuspended = false;
        }
    }

    public void updateBtDevicesInfoList() {
        BluetoothProfileListenerAdapter btAdapter =
                mContext.getLocalService(IBtManager.class).getBtProfileAdapter();
        BluetoothProfileListener a2dpListener = btAdapter.getA2dpListener();
        BluetoothProfileListener headsetListener = btAdapter.getHeadsetListener();
        for (DeviceInformation info : getDevicesByQuery(new DeviceQuery().hasBTMac())) {
            String mac = info.getExtraData(BT_ADDRESS);
            if (BluetoothAdapter.checkBluetoothAddress(mac)) {
                BluetoothDevice btDevice = mContext.getBtAdapter().getRemoteDevice(mac);
                if (btDevice != null) {
                    updateBtConnectionState(
                            info,
                            btDevice,
                            a2dpListener,
                            TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER,
                            CONN_A2DP);

                    updateBtConnectionState(
                            info,
                            btDevice,
                            headsetListener,
                            TransitionEvent.EV_CONNECTED_HFP_BY_PHONE,
                            CONN_HFP);
                } else {
                    mLogdog.w(UPDATE_BT_DEVICES_INFO_LIST, "btDevice is null!");
                }
            }
        }
    }

    @Override
    public void requestAction(
            int deviceId,
            @NonNull TransitionEvent evt,
            @Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(REQUEST_ACTION, deviceId, Objects.requireNonNull(evt), callback);
        mLogdog.m(REQUEST_ACTION, deviceId, evt, callback);

        int result;

        DeviceInformation device =
                getDevices().stream().filter(d -> d.getId() == deviceId).findFirst().orElse(null);

        String capability = evt.getCapability();
        int capabilityState = DeviceCapabilityState.INVALID_LINKSTATUS;
        if (device != null) {
            capabilityState = device.getCapabilityState(capability);
        }

        mLog.d(
                "requestAction("
                        + deviceId
                        + ","
                        + evt
                        + "), current state:"
                        + (device == null ? "UNKNOWN" : device.getState()));

        if (device == null) {
            mLogdog.i(REQUEST_ACTION, "No device with id: " + deviceId);
            mLog.d("T7 SM:There is no device with id: " + deviceId);
            result = Constants.CMS_IS_NOT_READY_FOR_USING;
        } else if (filterEvent(device, evt)) {
            mLog.d("T7 SM: " + evt + " is ignored for device: " + deviceId);
            mLogdog.i(REQUEST_ACTION, "hfp or a2dp detection is false");
            result = Constants.EVENT_IS_FILTERED;
        } else if (isRoleSwitch(deviceId) && evt.getLinkType() == DEVICE_MIRROR_TYPE_WIRE) {
            mLogdog.i(QUEUE_ACTION1, "Ignore request projection during roleswitch");
            result = Constants.REJECT_PROJECTION_DURING_ROLE_SWITCH;
        } else if (capabilityState == DISPOSING) {
            result = Constants.REJECT_PROJECTION_DUE_TO_CAP_IN_DISPOSING_STATE;
        } else {

            TransitionEvent ntBegin = evt.getNtBegin();
            if (ntBegin != null) {
                mDeviceInformationManager.getDevices().stream()
                        .filter(d -> d.getId() != deviceId)
                        .forEach(d -> requestAction(d.getId(), ntBegin, null));
            }

            TransitionState currentState = TransitionState.findStateByName(device.getState());
            if (currentState == null) {
                currentState = TransitionState.DISCONNECTED_ALL;
                mLogdog.i(
                        REQUEST_ACTION,
                        "State " + device.getState() + " not defined. Set " + currentState);
                mLog.d(
                        "T7 SM:Current device state is not defined in table. State "
                                + device.getState()
                                + ". Set state to default: "
                                + currentState);
                device.setState(currentState.name());
            }

            mLog.d("T7 SM:queueAction(id=" + deviceId + ", ev=" + evt.ordinal() + ", cb)");
            Message msg = mRequestHandler.obtainMessage(0, deviceId, evt.ordinal(), callback);
            queueAction(new RunnableActionExecutor(this, msg));
            result = SUCCESS_STATUS;
        }

        if (result != SUCCESS_STATUS) {
            CmsUtils.safeOnFinish(callback, result);
        }

        mLogdog.i(REQUEST_ACTION, "done with r: " + result);
    }

    @Override
    @NonNull
    public DeferredActionsHandler getDeferredHandler() {
        return mDeferredActionsHandler;
    }

    public void queueAction(@NonNull Runnable action) {
        try {
            mExecutor.execute(action);
        } catch (RejectedExecutionException e) {
            mLogdog.i(QUEUE_ACTION1.ordinal(), "execution rejected: " + e);
        }
    }

    public void clearActionQueue(boolean projectionOnly) {
        mLogdog.m(CLEAR_ACTION_QUEUE2);
        List<Runnable> actions = mExecutor.shutdownNow();
        mExecutor = Executors.newSingleThreadExecutor();
        for (Runnable act : actions) {
            if (act instanceof RunnableActionExecutor) {
                Message message = ((RunnableActionExecutor) act).getMessage();
                TransitionEvent ev = TransitionEvent.findEventByOrdinal(message.arg2);

                boolean capabilityAllowed =
                        (ev != null) && getProjectionCapabilities().contains(ev.getCapability());
                boolean shouldSkipEvent = !projectionOnly || capabilityAllowed;

                if (shouldSkipEvent) {
                    if (message.obj instanceof IConnectionManagementServiceCallback) {
                        IConnectionManagementServiceCallback cb =
                                (IConnectionManagementServiceCallback) message.obj;
                        CmsUtils.safeOnFinish(cb, Constants.ACTION_REJECTED);
                    }
                } else {
                    queueAction(act);
                }
            } else {
                queueAction(act);
            }
        }
    }

    /** Check if {@link TransitionEvent} should be filtered for device. */
    private static boolean filterEvent(
            @NonNull DeviceInformation device, @NonNull TransitionEvent evt) {
        String hfpDetection = device.getExtraData(Constants.DeviceInfoKey.DISABLE_HFP_DETECTION);
        if (Boolean.parseBoolean(hfpDetection)
                && evt == TransitionEvent.EV_CONNECTED_HFP_BY_PHONE) {
            return true;
        }
        String a2dpDetection = device.getExtraData(Constants.DeviceInfoKey.DISABLE_A2DP_DETECTION);
        if (Boolean.parseBoolean(a2dpDetection)
                && evt == TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER) {
            return true;
        }
        return false;
    }

    /**
     * Obtain {@IBinder} of DeviceManager and Device Mirroring Manager services
     *
     * @param serviceId one of {@link Constants.InteractionServiceIdentificator} values
     * @param serviceBinder
     * @return registar status {@link Constants#REGISTER_SERVICE_SUCCESSFULLY} if registration was
     *     success else {@link Constants#REGISTER_SERVICE_FAILED}
     */
    @Override
    public int registerService(int serviceId, @NonNull IBinder serviceBinder) {
        int registerStatus = Constants.REGISTER_SERVICE_FAILED;
        int methodNum = ConnectionManagementServiceImplEnum.REGISTER_SERVICE.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.REGISTER_SERVICE, serviceId, serviceBinder);
        switch (serviceId) {
            case InteractionServiceIdentificator.DEVICE_MIRROR_MANAGER:
                mLog.uml1("DMM->CMS:registerService() DEVICE_MIRROR_MANAGER");
                mLogdog.i(methodNum, "DEVICE_MIRROR_MANAGER");
                mDeviceMirrorManager = getDeviceMirrorManagerFromBinder(serviceBinder);
                mDeviceMirrorManager.registerListener(mDeviceMirrorListenerProxy);
                if (mDeviceMirrorManagerRegistered) {
                    mRequestHandler.post(() -> updateCapabilityStates(mDeviceMirrorManager));
                } else {
                    mDeviceMirrorManagerRegistered = true;
                }
                registerStatus = Constants.REGISTER_SERVICE_SUCCESSFULLY;
                break;

            case InteractionServiceIdentificator.DEVICE_MANAGER:
                mLog.uml1("DM->CMS:registerService() DEVICE_MANAGER");
                mLogdog.i(methodNum, "DEVICE_MANAGER");
                mDeviceManager = getIDeviceManagerFromBinder(serviceBinder);
                registerStatus = Constants.REGISTER_SERVICE_SUCCESSFULLY;
                break;

            default:
                {
                    mLog.e(String.format("registerService() Unknown serviceId = %d", serviceId));
                    mLogdog.i(methodNum, "Unknown serviceId = " + serviceId);
                }
        }
        return registerStatus;
    }

    @Override
    public void setProjectionChannelForDebug(
            int channel, @Nullable IConnectionManagementServiceCallback callback) {
        mLogdog.m(SET_PROJECTION_CHANNEL_FOR_DEBUG, channel);
        int status =
                new CountryCodeSubstitutor(mContext)
                        .updateSubstitutedCountryCodeTableForBand(channel);
        if (status != SUCCESS_STATUS) {
            CmsUtils.safeOnFinish(callback, FAILURE_STATUS);
        }
    }

    @NonNull
    protected IDeviceManagerService getIDeviceManagerFromBinder(@NonNull IBinder binder) {
        return IDeviceManagerService.Stub.asInterface(binder);
    }

    @NonNull
    protected DeviceMirrorManager getDeviceMirrorManagerFromBinder(@Nullable IBinder binder) {
        DeviceMirrorManager.setBinder(binder);
        return DeviceMirrorManager.getInstance();
    }

    protected void updateCapabilityStates(@NonNull DeviceMirrorManager manager) {
        mLogdog.m(UPDATE_CAPABILITY_STATES);

        resetCms(true);
        mContext.getLocalService(IDeviceInfoManager.class).onAppStart();
        mContext.getLocalService(IUsbManager.class).onAppStart();
        updateBtDevicesInfoList();

        DeviceMirrorDevice dmmDevice = manager.getConnectedDevice();
        mLog.d("updateCapabilityStates for dmm device: " + dmmDevice);

        if (dmmDevice != null) {

            DeviceInformation cmsDevice = getDeviceInformation(dmmDevice.getDeviceId());
            mLog.d("updateCapabilityStates for cms device: " + cmsDevice);
            if (cmsDevice != null) {

                int capState = CmsUtils.getLinkCapabilityState(dmmDevice.getStatus());
                String cap = CmsUtils.getActiveCapabilityFromMirrorDevice(dmmDevice);
                mLog.d("updateCapabilityState with cap: " + cap + ", state: " + capState);

                if (capState == DeviceCapabilityState.ACTIVE && cap != null) {
                    mDeviceInformationManager.setCapState(cmsDevice.getId(), cap, capState);
                    TransitionState tState = CmsUtils.getStateForDmmDevice(dmmDevice, cap);

                    if (tState != null) {
                        cmsDevice.setState(tState.toString());
                    }
                }
            }
            if (mDeviceMirrorListenerProxy != null) {
                mDeviceMirrorListenerProxy.resetUsbFinished(dmmDevice);
            }
        }
    }

    /** implementation of {@link #listenRfcomm()} asynchronous operation. */
    private void listenRfcommInternal() {
        int methodNum = ConnectionManagementServiceImplEnum.LISTEN_RFCOMM_INTERNAL.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.LISTEN_RFCOMM_INTERNAL, methodNum);
        mLog.d("call listenRfcommInternal()");
        /* _LK_ DeviceMirrorManager.getInstance().listenRfComm();*/
    }

    private void postSetupWifiApAuto(@Nullable IConnectionManagementServiceCallback callback) {
        CmsActionBroadcastReceiver.ConsumerWithTimeout wrapper =
                new CmsActionBroadcastReceiver.ConsumerWithTimeout(
                        CmsActionBroadcastReceiver.WIFI_AP_STATE_CHANGED,
                        intent -> {
                            int wifiApState =
                                    intent.getIntExtra(
                                            WifiManager.EXTRA_WIFI_AP_STATE,
                                            WifiManager.WIFI_AP_STATE_FAILED);
                            if (wifiApState != WifiManager.WIFI_AP_STATE_FAILED) {
                                CmsUtils.safeOnFinish(callback, SUCCESS_STATUS);
                            }
                        });
        getActionReceiver().addAction(CmsActionBroadcastReceiver.WIFI_AP_STATE_CHANGED, wrapper);

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wrapper.start(SETUP_WIFI_AP_TIMEOUT_IN_MS, intent, getActionReceiver());
    }

    /**
     * Return avaliable wireless modes for current country
     *
     * @return bitmask of {@link Constants.WifiModes}. If no wireless modes are supported {@link
     *     Constants.WifiModes#WIFI_MODE_NONE} returned.
     */
    @Override
    public int getSupportedWirelessModesList() {
        return mContext.getLocalService(IWifiManager.class).getSupportedWirelessModesList();
    }

    /**
     * Return available Wifi band list
     *
     * @param wifiMode {@link Constants.WifiModes} value
     * @param fcaChannelNotSystem if true list of aveliable bands trimmed in dependence of mode else
     *     full available Wifi band list returned
     * @return available Wifi band list
     */
    public int[] getSupportedWiFiChannels(int wifiMode, boolean fcaChannelNotSystem) {
        return mContext.getLocalService(IWifiManager.class)
                .getSupportedWiFiChannels(wifiMode, fcaChannelNotSystem);
    }

    private int[] getSupportedWirelessBandsList() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_SUPPORTED_WIRELESS_BANDS_LIST);
        mLog.d("getSupportedWirelessBandsList()");
        String interfaceName = getApInterfaceName();
        int[] result = new int[0];
        if (!interfaceName.isEmpty()) {
            result = mContext.getLocalService(ICmsdClient.class).getApChannelList(interfaceName);
        }
        mLogdog.i(ConnectionManagementServiceImplEnum.GET_SUPPORTED_WIRELESS_BANDS_LIST, result);
        return result;
    }

    /**
     * This is an implementation of {@link #disconnectOtherBtDevices(String)} asynchronous
     * operation.
     */
    private void disconnectOtherBtDevicesInternal(@NonNull String devices) {
        mLogdog.m(
                ConnectionManagementServiceImplEnum.DISCONNECT_OTHER_BT_DEVICES_INTERNAL, devices);
        String[] remainDevicesList = devices.split("\\s+");
        BtManagerImpl adapter = mContext.getBtAdapter();
        BluetoothProfileListenerAdapter btProfileAdapter =
                mContext.getLocalService(IBtManager.class).getBtProfileAdapter();

        BluetoothProfileListener headsetProfileListener =
                btProfileAdapter.getProfileListener(BluetoothProfile.HEADSET_CLIENT);
        BluetoothProfileListener a2dpProfileListener =
                btProfileAdapter.getProfileListener(BluetoothProfile.A2DP_SINK);

        Set<String> condemnedDevices = new ArraySet<>();
        Set<BluetoothDevice> bondedDevices = adapter.getBondedDevices();
        if (bondedDevices != null) {
            for (BluetoothDevice device : bondedDevices) {
                condemnedDevices.add(device.getAddress());
            }
            condemnedDevices.removeAll(asList(remainDevicesList));
        } else {
            mLogdog.m(DISCONNECT_OTHER_BT_DEVICES_INTERNAL, "BoundedDevices are null!");
        }

        BluetoothDevice device;
        for (String mac : condemnedDevices) {
            device = adapter.getRemoteDevice(mac);
            if (device == null) {
                String message = "Device has been skipped: " + mac;
                mLog.e(message);
                mLogdog.w(DISCONNECT_OTHER_BT_DEVICES_INTERNAL, message);
                continue;
            }
            boolean result = false;
            String log = "disconnectOtherBtDevicesInternal for " + mac + ":";
            String lAdapter = null;

            //noinspection ConstantConditions
            if (headsetProfileListener.getConnectedDevices().contains(device)) {
                lAdapter = "HeadsetListener";
                result = headsetProfileListener.disconnect(device);
            }
            //noinspection ConstantConditions
            if (a2dpProfileListener.getConnectedDevices().contains(device)) {
                lAdapter = "a2dpProfileListener";
                result = a2dpProfileListener.disconnect(device);
            }
            if (lAdapter != null) {
                log += lAdapter + ": disconnect = " + result;
                mLog.d(log);
                mLogdog.i(DISCONNECT_BT_DEVICES_BY_QUERY_INTERNAL, log);
            }
        }

        String addresses =
                String.join(" ", condemnedDevices.toArray(new String[condemnedDevices.size()]));
        mCallbackManager.notifyOtherBtDevicesStatus(addresses);
    }

    /**
     * Disconnect bluetooth devices based on DeviceQuery filter rules and DisconnectProfile flag (
     * All / Headset / A2DPSink profiles)
     *
     * <p>Also this is an asynchronous operation.
     *
     * @see {@link IConnectionManagementService#disconnectBtDevicesByQuery(DeviceQuery, int)}
     */
    @Override
    public void disconnectBtDevicesByQuery(@NonNull DeviceQuery query, int profile) {
        mLogdog.m(
                ConnectionManagementServiceImplEnum.DISCONNECT_BT_DEVICES_BY_QUERY, query, profile);
        mRequestHandler.post(() -> disconnectBtDevicesByQueryInternal(query, profile));
    }

    @Nullable
    @Override
    public WifiParameter getWifiParameter() {
        WifiParameter result = new WifiParameterManager(mContext).collectParameters();
        mLogdog.i(ConnectionManagementServiceImplEnum.GET_WIFI_PARAMETER, "" + result);
        return result;
    }

    @Override
    public void setUsbGroupMode(int groupNum, int groupMode) {
        mLogdog.m(SET_USB_GROUP_MODE, groupNum, groupMode);
        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        mLogdog.m(
                SET_USB_GROUP_MODE,
                "call setUsbGroupMode(groupNum=" + groupNum + ", groupMode=" + groupMode + ")");
        usbManager.setMediaHubGroupMode(groupNum, groupMode);
    }

    @Override
    public int getUsbGroupMode(int group) {
        mLogdog.m(GET_USB_GROUP_MODE, group);
        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        mLogdog.m(GET_USB_GROUP_MODE, "call getMediaHubGroupMode(group=" + group + ")");
        return usbManager.getMediaHubGroupMode(group);
    }

    @Override
    public void requestSwitchWifiAdapters(
            @NonNull WifiModeInfo wifiModeInfo, @Nullable IWifiModeCallback iWifiModeCallback)
            throws RemoteException {
        mLogdog.i(
                REQUEST_SWITCH_WIFI_ADAPTERS, "info: " + wifiModeInfo + "cb: " + iWifiModeCallback);

        enforceCmsServicePermission("requestSwitchWifiAdapters()");

        new Thread(() -> requestSwitchWifi(wifiModeInfo, iWifiModeCallback)).start();
    }

    @Override
    public void requestUsbMode(@Nullable UsbModeRequest request, @Nullable IUsbModeCallback cb) {
        mLogdog.m(REQUEST_USB_MODE2, request, CmsUtils.toHashStr(cb));
        Objects.requireNonNull(request, "Request cannot be empty");
        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        usbManager.requestUsbMode(request, cb);
    }

    @Nullable
    @Override
    public MediaHubInfoResult getMediaHubInformation() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_MEDIA_HUB_INFORMATION);
        MediaHubInfoResult result =
                new MediaHubInfoResult(
                        MediaHubInfoResult.DEFAULT_VID_AND_PID,
                        MediaHubInfoResult.DEFAULT_VID_AND_PID,
                        MediaHubInfoResult.DEFAULT_VID_AND_PID,
                        MediaHubInfoResult.DEFAULT_VID_AND_PID,
                        Collections.emptyList(),
                        MediaHubInfoResult.ErrorCode.BUSY);

        if (!mContext.isRejectStateMachineRequest()) {
            IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
            result = usbManager.getMediaHubInformation();
        }

        mLogdog.i(ConnectionManagementServiceImplEnum.GET_MEDIA_HUB_INFORMATION, result);
        return result;
    }

    /**
     * This is an implementation of {@link #disconnectBtDevicesByQuery(DeviceQuery,int)}
     * asynchronous operation.
     */
    private void disconnectBtDevicesByQueryInternal(@NonNull DeviceQuery query, int profile) {
        mLogdog.m(
                ConnectionManagementServiceImplEnum.DISCONNECT_BT_DEVICES_BY_QUERY_INTERNAL,
                query,
                profile);

        BtManagerImpl adapter = mContext.getBtAdapter();

        Set<String> condemnedDevices = new ArraySet<>();

        List<DeviceInformation> qList = getDevicesByQuery(query);
        for (DeviceInformation info : qList) {
            mLogdog.i(DISCONNECT_BT_DEVICES_BY_QUERY_INTERNAL, "process device: " + info);
            String mac = info.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
            if (!BluetoothAdapter.checkBluetoothAddress(mac)) {
                mLogdog.w(
                        DISCONNECT_BT_DEVICES_BY_QUERY_INTERNAL, "Device mac is not valid: " + mac);
                continue;
            }
            BluetoothDevice device = adapter.getRemoteDevice(mac);
            if (device != null) {
                BluetoothProfileListenerAdapter btProfileAdapter =
                        mContext.getLocalService(IBtManager.class).getBtProfileAdapter();

                List<Boolean> disList =
                        btProfileAdapter.getAllProfiles().stream()
                                .filter(
                                        p ->
                                                (((profile & Constants.BT_PROFILE_HFP) != 0
                                                                        && p.getType()
                                                                                == BluetoothProfile
                                                                                        .HEADSET_CLIENT)
                                                                || ((profile
                                                                                        & Constants
                                                                                                .BT_PROFILE_A2DP)
                                                                                != 0
                                                                        && p.getType()
                                                                                == BluetoothProfile
                                                                                        .A2DP_SINK)
                                                                || (profile
                                                                                == Constants
                                                                                        .BT_PROFILE_ALL
                                                                        && p.getType()
                                                                                == BluetoothProfile
                                                                                        .MAP_CLIENT)
                                                                || (profile
                                                                                == Constants
                                                                                        .BT_PROFILE_ALL
                                                                        && p.getType()
                                                                                == BluetoothProfile
                                                                                        .PBAP_CLIENT))
                                                        && p.isConnected(device))
                                .map(p -> p.disconnect(device))
                                .collect(Collectors.toList());

                if (!disList.isEmpty()) {
                    condemnedDevices.add(mac);
                }
            }
        }

        String addresses =
                String.join(" ", condemnedDevices.toArray(new String[condemnedDevices.size()]));
        mCallbackManager.notifyOtherBtDevicesStatus(addresses);
    }

    private static boolean isProjectionInactive(DeviceInformation info) {
        Set<String> active = info.getActiveCapabilities();
        return !(active.contains(DeviceCapability.CAP_ANDROIDAUTO)
                || active.contains(DeviceCapability.CAP_CARPLAY)
                || active.contains(DeviceCapability.CAP_CARLIFE)
                || active.contains(DeviceCapability.CAP_USB_IPOD)
                || active.contains(DeviceCapability.CAP_WIFI_ANDROIDAUTO)
                || active.contains(DeviceCapability.CAP_WIFI_CARPLAY)
                || active.contains(DeviceCapability.CAP_WIFI_CARLIFE));
    }

    private void setBtVisibleForPairAndConnectInternal(@Nullable String mac, boolean isVisible) {
        mLog.d("call setBtVisibleForPairAndConnectInternal(mac=" + mac + "," + isVisible + ")");
        int methodNum =
                ConnectionManagementServiceImplEnum.SET_BT_VISIBLE_FOR_PAIR_AND_CONNECT_INTERNAL
                        .ordinal();
        mLogdog.m(
                ConnectionManagementServiceImplEnum.SET_BT_VISIBLE_FOR_PAIR_AND_CONNECT_INTERNAL,
                mac,
                isVisible);

        BtManagerImpl adapter = mContext.getBtAdapter();
        if (isVisible) {
            synchronized (getActionReceiver().getLock()) {
                if (adapter.isEnabled()) {
                    mLogdog.i(methodNum, "isEnabled");
                    mLog.d("setBVFPACI isEnabled=true");
                    getActionReceiver().setPairingFilter(mac);
                    if (!adapter.isDiscovering()) {
                        mLogdog.i(methodNum, "!isDiscovering");
                        mLog.d("setBVFPACI isDiscovering=false");

                        setScanMode(BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE);

                        synchronized (mAutoCancelingPairingRequests) {
                            Runnable pairingRequest = mAutoCancelingPairingRequests.get(mac);
                            if (pairingRequest != null) {
                                mRequestHandler.removeCallbacks(pairingRequest);
                            }

                            Runnable cancelPairingRequest =
                                    () -> setBtVisibleForPairAndConnectInternal(mac, false);
                            mAutoCancelingPairingRequests.put(mac, cancelPairingRequest);

                            mRequestHandler.postDelayed(
                                    cancelPairingRequest, BLUETOOTH_FILTER_DEBOUNCE_IN_MS);
                        }
                    }
                } else {
                    mLogdog.i(methodNum, "!isEnabled");
                    mLog.d("setBVFPACI isEnabled=false");
                    adapter.enable();
                    getActionReceiver()
                            .addAction(
                                    CmsActionBroadcastReceiver.BLUETOOTH_ENABLED,
                                    intent -> setBtVisibleForPairAndConnect(mac, true));
                }
            }
        } else {
            synchronized (mAutoCancelingPairingRequests) {
                Runnable pairingRequest = mAutoCancelingPairingRequests.get(mac);
                if (pairingRequest != null) {
                    mRequestHandler.removeCallbacks(pairingRequest);
                }
            }
            mRequestHandler.post(() -> getActionReceiver().setPairingFilter(null));
            setScanMode(BluetoothAdapter.SCAN_MODE_NONE);
        }
    }

    private void setScanMode(int scanMode) {
        int methodNum = ConnectionManagementServiceImplEnum.SET_SCAN_MODE.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.SET_SCAN_MODE, scanMode);
        if (mContext.getBtAdapter().setScanMode(scanMode)) {
            mCallbackManager.notifyBtVisibleStatus(scanMode);
        } else {
            mLog.e("Set scan mode for bluetooth failed. Mode: " + scanMode);
            mLogdog.w(methodNum, "Failed for " + scanMode);
        }
    }

    /** Implementation for {@link #startBluetoothServiceDiscovery()} asynchronous operation. */
    private void startBluetoothServiceDiscoveryInternal() {
        int methodNum =
                ConnectionManagementServiceImplEnum.START_BLUETOOTH_SERVICE_DISCOVERY_INTERNAL
                        .ordinal();
        mLogdog.m(
                ConnectionManagementServiceImplEnum.START_BLUETOOTH_SERVICE_DISCOVERY_INTERNAL,
                methodNum);
        mLog.d("call startBluetoothServiceDiscoveryInternal()");
        BtManagerImpl adapter = mContext.getBtAdapter();

        synchronized (getActionReceiver().getLock()) {
            if (adapter.isEnabled()) {
                mLogdog.i(methodNum, "isEnabled");
                mLog.d("startBluetoothServiceDiscoveryInternal adapter.isEnabled()=true");
                adapter.setScanMode(BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE);
                adapter.startDiscovery();
            } else {
                mLogdog.i(methodNum, "!isEnabled");
                mLog.d("startBluetoothServiceDiscoveryInternal adapter.isEnabled()=false");
                adapter.enable();

                getActionReceiver()
                        .addAction(
                                CmsActionBroadcastReceiver.BLUETOOTH_ENABLED,
                                intent -> startBluetoothServiceDiscovery(),
                                BLUETOOTH_ACTION_WAITING_TIMEOUT_IN_MS);
            }
        }
    }

    /**
     * Implementation for {@link #connectHfpDevice(String)} asynchronous operation
     *
     * @param device is a bluetooth MAC address of device
     */
    private void connectHfpDeviceInternal(@NonNull String device) {
        mLogdog.m(ConnectionManagementServiceImplEnum.CONNECT_HFP_DEVICE_INTERNAL, device);
        BluetoothDevice hfpDevice = mContext.getBtAdapter().getRemoteDevice(device);
        if (hfpDevice != null) {
            mContext.getLocalService(IBtManager.class)
                    .getBtProfileAdapter()
                    .getProfileListener(BluetoothProfile.HEADSET_CLIENT)
                    .connect(hfpDevice);
        } else {
            mLogdog.m(CONNECT_HFP_DEVICE_INTERNAL, "hfpDevice is null!");
        }
    }

    protected void requestProjectionInternal(
            int deviceId, int action, @NonNull LockableCmsCallback callback) {
        int methodNum = REQUEST_PROJECTION_INTERNAL.ordinal();
        mLogdog.m(REQUEST_PROJECTION_INTERNAL, deviceId, action, callback);
        mLog.d("requestProjectionInternal(dev=" + deviceId + ",act=" + action + ",cb)");

        TransitionEvent transitionEvent = TransitionEvent.findEventById(action);
        DeviceInformation cmsDev = getDeviceInformation(deviceId);

        if (cmsDev == null || transitionEvent == null) {
            String log = "Error: no device " + deviceId + " or action " + action;
            mLogdog.w(methodNum, log);
            mLog.e("requestProjectionInternal " + log);
            callback.onFinish(Constants.FAILURE_STATUS);
            return;
        }

        String mac = cmsDev.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
        String usbId = cmsDev.getExtraData(Constants.DeviceInfoKey.USB_ID);
        UsbDevice neededUsbDevice = null;
        BluetoothDevice neededBtDevice =
                BluetoothAdapter.checkBluetoothAddress(mac)
                        ? mContext.getBtAdapter().getRemoteDevice(mac)
                        : null;

        if (usbId != null) {

            if (transitionEvent.isStart()) {
                neededUsbDevice =
                        getUsbConnectedDevices().stream()
                                .filter(
                                        device ->
                                                TextUtils.equals(
                                                        UsbUtils.getSerialNumber(device), usbId))
                                .findAny()
                                .orElse(null);

                mProjectionUsbDevice.append(deviceId, neededUsbDevice);
            } else {
                neededUsbDevice = mProjectionUsbDevice.get(deviceId);
            }

            if (neededUsbDevice == null) {
                mLogdog.i(methodNum, "Error: neededUsbDevice == null");
                mLog.d("T7 SM:Error: neededUsbDevice == null");
                if (transitionEvent.getLinkType() == DEVICE_MIRROR_TYPE_WIRE) {
                    mLog.d("T7 SM:Error: raise usb disconnected");
                    callback.onFinish(Constants.FAILURE_STATUS);
                    DeviceInformation di = mDeviceInformationManager.getDeviceInformation(deviceId);
                    if (di != null) {
                        boolean connected = di.getConnected().contains(CONN_USB);
                        if (connected) {
                            cmsDev.unsetConnected(CONN_USB);
                            mCallbackManager.changedDeviceStatus(
                                    deviceId,
                                    ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED,
                                    cmsDev);
                        }
                    } else {
                        mLogdog.w(REQUEST_PROJECTION_INTERNAL, "DeviceInformation is null!");
                    }
                    requestAction(deviceId, TransitionEvent.EV_DISCONNECT_USB, null);
                    return;
                }
            }
        }

        if (neededBtDevice == null
                && transitionEvent.getLinkType() == DEVICE_MIRROR_TYPE_WIRELESS) {
            mLogdog.w(methodNum, "wireless projection cannot be invoked");
            mLog.e("Error: needed bt device is null and wireless projection cannot be invoked");
            callback.onFinish(Constants.FAILURE_STATUS);
            return;
        }

        int currentMode = transitionEvent.getDeviceMirrorMode();
        DeviceMirrorType linkType = transitionEvent.getLinkType();

        String log1 =
                "T7 SM: currentMode: "
                        + currentMode
                        + ", linkType: "
                        + linkType
                        + ", startEvent:"
                        + transitionEvent.isStart();
        mLogdog.i(methodNum, log1);
        mLog.d(log1);

        DeviceMirrorDevice mirrorDev = new DeviceMirrorDevice();
        mirrorDev.setCurrentMode(currentMode);
        mirrorDev.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT.ordinal());
        mirrorDev.setLinkType(linkType.ordinal());
        mirrorDev.setBluetoothDevice(neededBtDevice);
        mirrorDev.setUsbDevice(neededUsbDevice);
        mirrorDev.setDeviceId(deviceId);

        if (mDeviceMirrorManager != null) {
            String capability = transitionEvent.getCapability();
            int capabilityState = cmsDev.getCapabilityState(capability);

            if (transitionEvent.isStart()) {
                setCapabilityState(deviceId, capability, DeviceCapabilityState.STANDBY);

                mDeviceMirrorDevice = mirrorDev;
                mirrorDev.setConnMode(transitionEvent.getConnectionMode().ordinal());
                mLockableCmsCallback = new Pair<>(deviceId, callback);
                mDeviceInformationManager.setRuntimeData(deviceId, PROJECTION_START, capability);

                boolean connect = false;

                if (linkType == DEVICE_MIRROR_TYPE_WIRELESS) {
                    String log =
                            "CMS->DMM:listenForWirelessDevice("
                                    + mirrorDev
                                    + ","
                                    + currentMode
                                    + ")";
                    mLogdog.i(methodNum, log);
                    mLog.uml1(log);

                    mContext.getMelcoService(FirewallWrapper.class).firewallAct(deviceId, true);
                    connect =
                            mDeviceMirrorManager.listenForWirelessDevice(
                                    mirrorDev, currentMode, transitionEvent.getRequestType());

                } else if (linkType == DEVICE_MIRROR_TYPE_WIRE) {
                    String log = "CMS->DMM:connect(" + mirrorDev + "," + currentMode + ")";
                    mLogdog.i(methodNum, log);
                    mLog.uml1(log);

                    connect = mDeviceMirrorManager.connect(mirrorDev, currentMode);
                } else {
                    mLogdog.i(methodNum, "Unhandled linkType: " + linkType);
                }

                String log =
                        "DMM->CMS: "
                                + (connect ? "OK" : "ERROR")
                                + " for ["
                                + deviceId
                                + "] requestProjection "
                                + capability;
                mLogdog.i(methodNum, log);
                mLog.uml1(log);

                if (!connect) {
                    mContext.getMelcoService(FirewallWrapper.class).firewallAct(deviceId, false);
                    setCapabilityState(deviceId, capability, capabilityState);
                    callback.onFinish(Constants.FAILURE_STATUS);
                    mDeviceMirrorDevice = null;
                    mLockableCmsCallback = null;
                    mDeviceInformationManager.setRuntimeData(deviceId, PROJECTION_START, null);
                }
            } else {
                setCapabilityState(deviceId, capability, DeviceCapabilityState.DISPOSING);

                mLockableCmsCallback = new Pair<>(deviceId, callback);
                mDeviceInformationManager.setRuntimeData(deviceId, PROJECTION_STOP, capability);

                String log = "CMS->DMM:disconnect(" + mirrorDev + ")";
                mLogdog.i(methodNum, log);
                mLog.uml1(log);

                boolean disconnect = mDeviceMirrorManager.disconnect(mirrorDev);

                if (!disconnect) {
                    mLog.uml1("DMM->CMS:error disconnect()");
                    setCapabilityState(deviceId, capability, DISACTIVE);
                }
                mContext.getMelcoService(FirewallWrapper.class).firewallAct(deviceId, false);
            }
        } else {
            mLogdog.w(methodNum, "T7 SM:Lost DeviceMirrorManager binder");
            mLog.umle1("CMS->DMM:error Lost DeviceMirrorManager binder");
            callback.onFinish(Constants.FAILURE_STATUS);
        }
    }

    protected void requestActionInternal(@NonNull Message msg) {
        mLog.uml2("CMS->CMS_SM:requestActionInternal(id: " + msg.arg1 + ", evt: " + msg.arg2 + ")");
        int methodNum = ConnectionManagementServiceImplEnum.REQUEST_ACTION_INTERNAL.ordinal();
        mLogdog.m(ConnectionManagementServiceImplEnum.REQUEST_ACTION_INTERNAL, msg);
        int result = Constants.FAILURE_STATUS;
        String message = "action status failed";

        DeviceInformation device = getDeviceInformation(msg.arg1);

        if (mContext.isRejectStateMachineRequest()) {
            message = "CMS_SM->CMS:Reject transition state actions because of onAppStop";
            result = Constants.ON_APP_STOP_HAS_BEEN_CALLED;
        } else if (device == null) {
            message = "CMS_SM->CMS: Action rejected because required device is null";
            result = Constants.REQUESTED_DEVICE_IS_NULL;
        } else {
            mLog.d("T7 SM:Device for action:" + device);
            mLogdog.i(methodNum, "Device=" + device);

            TransitionState state = TransitionState.findStateByName(device.getState());
            if (state != null) {
                ActionConsumer action =
                        mContext.getTransitionTable().getAction(state.ordinal(), msg.arg2);

                device = new DeviceInformation(device);
                Message actionMessage =
                        mRequestHandler.obtainMessage(msg.what, msg.arg1, 0, device);
                SmActionProvider smDeviceManager =
                        new SmActionProvider(this, mCallbackManager, mContext);

                String deviceAndIdMsg = "(id:" + msg.arg1 + ", ev:" + msg.arg2 + ")";
                String runMsg = "CMS->CMS_SM: run" + deviceAndIdMsg;
                mLog.d(runMsg);
                mLogdog.i(REQUEST_ACTION_INTERNAL.ordinal(), runMsg);
                boolean actionResult = action.run(smDeviceManager, actionMessage);
                if (!actionResult) {
                    String revertMsg = "CMS->CMS_SM: revert" + deviceAndIdMsg;
                    mLog.d(revertMsg);
                    mLogdog.i(REQUEST_ACTION_INTERNAL.ordinal(), revertMsg);

                    action.revert(smDeviceManager, actionMessage);
                } else {
                    result = Constants.SUCCESS_STATUS;
                    message = "Action has been done successfully";
                }
            }
        }

        message = "CMS->CMS_SM: requestAction result=" + result + ", with message: " + message;

        mLog.uml2(message);
        mLogdog.i(methodNum, message);

        if (msg.obj instanceof IConnectionManagementServiceCallback) {
            CmsUtils.safeOnFinish((IConnectionManagementServiceCallback) msg.obj, result);
        }
    }

    /**
     * Implementation for {@link #acceptBluetoothPairingRequest(String)} asynchronous operation.
     *
     * @param mac is a bluetooth MAC address of the device which should be paired
     */
    private void acceptBluetoothPairingRequestInternal(@NonNull String mac) {
        int methodNum =
                ConnectionManagementServiceImplEnum.ACCEPT_BLUETOOTH_PAIRING_REQUEST_INTERNAL
                        .ordinal();
        mLogdog.m(
                ConnectionManagementServiceImplEnum.ACCEPT_BLUETOOTH_PAIRING_REQUEST_INTERNAL, mac);
        mLog.d("call acceptBluetoothPairingRequestInternal " + mac);
        BluetoothDevice btDevice = mContext.getBtAdapter().getRemoteDevice(mac);

        if (mDeviceManager != null) {
            try {
                mLog.uml1("CMS->DM:acceptPairingRequest()");
                mDeviceManager.acceptPairingRequest(btDevice);
                mCallbackManager.notifyBtPairingSucceed(mac);
            } catch (RemoteException e) {
                mLogdog.w(methodNum, "remote exception " + e.getMessage());
                mLog.umle1("DM->CMS:error acceptPairingRequest remote exception", e);
            }
        }
        mLog.d("return acceptBluetoothPairingRequestInternal");
    }

    public void onColdBoot() {
        OffModeResult result = mOffModeController.cleanUpOnColdBoot();
        mLogdog.i(ON_COLD_BOOT, result);
    }

    public void forceWirelessEnable(@Nullable IOffModeCallback cb) {
        mLogdog.m(FORCE_WIRELESS_ENABLE, cb == null ? "null" : cb.hashCode());
        OffModeResult result = mOffModeController.forceWirelessEnable();
        CmsUtils.safeOnFinish(cb, result);
    }

    public void forceWirelessDisable(@Nullable IOffModeCallback cb) {
        mLogdog.m(FORCE_WIRELESS_DISABLE, cb == null ? "null" : cb.hashCode());
        OffModeResult result = mOffModeController.forceWirelessDisable();
        CmsUtils.safeOnFinish(cb, result);
    }

    public OffModeResult getOffMode() {
        return mOffModeController.getOffMode();
    }

    @Override
    public Map<String, Float> getUsbPowerLoadStatus() {
        return mContext.getLocalService(IUsbManager.class).getUsbPowerLoadStatus();
    }

    @Override
    public Map<String, Integer> getUSBPortUsage() {
        return mContext.getLocalService(IUsbManager.class).getUSBPortUsage();
    }

    @NonNull
    protected CmsActionBroadcastReceiver getActionReceiver() {
        return mActionBroadcastReceiver;
    }

    @NonNull
    protected DeviceInformationManager getDeviceInformationManager() {
        return mDeviceInformationManager;
    }

    /**
     * Runnable for invocation {@link #requestActionInternal(Message)} It allows correctly store
     * parameter and process them in case if action queue is cleared.
     */
    private static class RunnableActionExecutor implements Runnable {
        private final Message mMessage;
        private final ConnectionManagementServiceImpl mBinder;

        public RunnableActionExecutor(
                @NonNull ConnectionManagementServiceImpl binder, @NonNull Message message) {
            mBinder = binder;
            mMessage = message;
        }

        @Override
        public void run() {
            mBinder.requestActionInternal(mMessage);
        }

        @NonNull
        public Message getMessage() {
            return mMessage;
        }
    }

    private void requestSwitchWifi(
            @NonNull WifiModeInfo wifiModeInfo, @Nullable IWifiModeCallback iWifiModeCallback) {
        int modeOffState = mOffModeController.requestSwitchWifi(wifiModeInfo).getOffModeState();
        if (OffModeResult.OFF_MODE_ENABLED == modeOffState) {
            mLogdog.i(
                    REQUEST_SWITCH_WIFI,
                    "requestSwitchWifiAdapters could not be done due to active off mode");
            WifiModeCbWrapper wifiCb = new WifiModeCbWrapper(iWifiModeCallback);
            LocalCmsCallback staCb = wifiCb::onStaStateChanged;
            LocalCmsCallback apCb = wifiCb::onApStateChanged;
            boolean staAction = (wifiModeInfo.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_STA) != 0;
            if (staAction) {
                CmsUtils.safeOnFinish(staCb, STATUS_ONHOLD_DUE_TO_OFF_MODE);
            }
            boolean apAction = (wifiModeInfo.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_AP) != 0;
            if (apAction) {
                CmsUtils.safeOnFinish(apCb, STATUS_ONHOLD_DUE_TO_OFF_MODE);
            }
        } else {
            IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
            wifiManager.requestSwitchWifiAdapters(wifiModeInfo, iWifiModeCallback);
        }
    }

    private void enforceCmsServicePermission(@NonNull String caller) {
        try {
            mContext.enforceCallingOrSelfPermission(ACCESS_MELCO_CMS_WIFI, EXCEPTION_TEXT + caller);
        } catch (SecurityException e) {
            mLogdog.w(ENFORCE_CMS_SERVICE_PERMISSION, "Cms permission denied. " + e.getMessage());
            throw e;
        }
    }

    /** Request a scan for access points. */
    @Override
    public boolean startScan() {
        mLogdog.m(ConnectionManagementServiceImplEnum.START_SCAN);
        enforceCmsServicePermission("startScan()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.startScan();
    }

    /** Return a list of all the networks configured for the current foreground user. */
    @Override
    public List<WifiConfiguration> getConfiguredNetworks() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_CONFIGURED_NETWORKS);
        enforceCmsServicePermission("getConfiguredNetworks()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.getConfiguredNetworks();
    }

    /** Return the list of configured networks with real preSharedKey */
    @Override
    public List<WifiConfiguration> getPrivilegedConfiguredNetworks() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_PRIVILEGED_CONFIGURED_NETWORKS);
        enforceCmsServicePermission("getPrivilegedConfiguredNetworks()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.getPrivilegedConfiguredNetworks();
    }

    /** Return dynamic information about the current Wi-Fi connection, if any is active. */
    @Override
    public WifiInfo getConnectionInfo() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_CONNECTION_INFO);
        enforceCmsServicePermission("getConnectionInfo()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.getConnectionInfo();
    }

    /** Return the results of the latest access point scan. */
    @Override
    public List<ScanResult> getScanResults() {
        mLogdog.m(ConnectionManagementServiceImplEnum.GET_SCAN_RESULTS);
        enforceCmsServicePermission("getScanResults()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        return wifiManager.getScanResults();
    }

    @Override
    public void forget(int netId, @Nullable IActionListener listener) {
        mLogdog.m(FORGET, netId, listener == null ? "null" : listener.hashCode());
        enforceCmsServicePermission("forget()");
        IWifiManager wifiManager = mContext.getLocalService(IWifiManager.class);
        wifiManager.forget(netId, listener);
    }
}
