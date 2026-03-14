/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.broadcastreceiver;

import static android.net.wifi.WifiConfiguration.AP_BAND_2GHZ;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.HANDLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.HANDLE_BT_PROFILE_EVENT2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.HANDLE_USB_ATTACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.HANDLE_USB_DETACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.HANDLE_WIFI_AP_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsBroadcastReceiverEnum.ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMS_BROADCAST_RECEIVER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_CLASS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_PORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INCORRECT_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USB_DEVICE_CONNECTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USB_DEVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_FAILED;

import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.ClientWifiConnectionManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsUsbDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

/** Class for handling system events and use them to change CMS state. */
public final class CmsBroadcastReceiver extends BroadcastReceiver implements ICmsBrReceiver {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CMS_BROADCAST_RECEIVER);

    /** Callback manager for sending notifications */
    private final CallbackManager mCallbackManager;

    /** Instance for CMS service implementation */
    private final ConnectionManagementServiceImpl mServiceImpl;

    /** Service context for getting system services */
    private final ICmsContext mContext;

    private static final int INVALID_STATE = -1;
    /** Added in CACDF-20028, delay for dnsmasq startup wait */
    private static final int WIFI_NOTIFICATION_DELAY_MS = 2000;

    /**
     * DeviceInformation manager to change connection states of the devices and manage their
     * capabilities
     */
    private final DeviceInformationManager mDeviceInformationManager;

    /** Used to perform post actions */
    private final Handler mHandler = new Handler();

    /** Used perform actions without blocking parent thread */
    private final ExecutorService mExecutor;

    public CmsBroadcastReceiver(
            @NonNull ICmsContext ctx,
            @NonNull ConnectionManagementServiceImpl service,
            @NonNull CallbackManager cbManager,
            @NonNull DeviceInformationManager deviceInformationManager) {
        mLogdog.m(CmsBroadcastReceiverEnum.CMS_BROADCAST_RECEIVER);
        mContext = ctx;
        mServiceImpl = service;
        mCallbackManager = cbManager;
        mDeviceInformationManager = deviceInformationManager;
        mExecutor =
                ctx.getSingleThreadExecutorByName(
                        ConnectionManagementService.CMS_RECEIVER_EXECUTOR);
    }

    /** Prepare IntentFilter for registering CmsBroadcastReceiver */
    @NonNull
    public static IntentFilter getFilter() {
        mLogdog.m(CmsBroadcastReceiverEnum.GET_FILTER);
        IntentFilter result = new IntentFilter();
        result.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        result.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        result.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        result.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        result.addAction(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        result.addAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        result.addAction(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        return result;
    }

    @Override
    public void onAppStop() {
        mLogdog.m(ON_APP_STOP);
    }

    /** @see BroadcastReceiver#onReceive(Context, Intent) */
    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        String intentString = toString(intent);
        mLogdog.m(CmsBroadcastReceiverEnum.ON_RECEIVE, context, intentString);
        mLogdog.i(CmsBroadcastReceiverEnum.ON_RECEIVE, "intent=" + intentString);
        for (int start = 0; start < intentString.length(); start += 127) {
            int end = Math.min(start + 127, intentString.length());
            String extraPart = intentString.substring(start, end);
            mLogdog.i(CmsBroadcastReceiverEnum.ON_RECEIVE, extraPart);
        }

        mExecutor.submit(() -> handle(context, intent));
    }

    @Override
    @NonNull
    public BroadcastReceiver asReceiver() {
        return this;
    }

    public void handle(@NonNull Context context, @NonNull Intent intent) {
        mLogdog.m(CmsBroadcastReceiverEnum.HANDLE, context, toString(intent));

        String action = intent.getAction();

        if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
            handleUsbAttach(intent);
        } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
            handleUsbDetach(intent);

        } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
            mCallbackManager.notifyDiscoveryFinished();
        } else if (WifiManager.WIFI_AP_STATE_CHANGED_ACTION.equals(action)) {
            handleWifiApStateChanged(intent);
        } else if (BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED.equals(action)) {
            handleBtProfileEvent(
                    intent,
                    TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER,
                    TransitionEvent.EV_DISCONNECTED_A2DP_BY_PLAYER,
                    CONN_A2DP);
        } else if (BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED.equals(action)) {
            handleBtProfileEvent(
                    intent,
                    TransitionEvent.EV_CONNECTED_HFP_BY_PHONE,
                    TransitionEvent.EV_DISCONNECTED_HFP_BY_PHONE,
                    CONN_HFP);
        } else {
            mLogdog.i(HANDLE, "Unhandled action: " + action);
        }
        mLogdog.i(CmsBroadcastReceiverEnum.HANDLE, "done");
    }

    private void handleWifiApStateChanged(@NonNull Intent intent) {
        int apState = intent.getIntExtra(WifiManager.EXTRA_WIFI_AP_STATE, WIFI_AP_STATE_FAILED);
        mLogdog.m(HANDLE_WIFI_AP_STATE_CHANGED, CmsUtils.getApState(apState));

        if (WifiManager.WIFI_AP_STATE_ENABLING != apState
                && WifiManager.WIFI_AP_STATE_DISABLING != apState) {

            WifiConfiguration config =
                    mContext.getLocalService(IWifiManager.class).getWifiApConfig();

            boolean delay = false;
            if (apState == WIFI_AP_STATE_ENABLED) {
                delay = config.apBand == AP_BAND_2GHZ;
            } else {
                if (apState != WIFI_AP_STATE_DISABLED) {
                    mLogdog.i(HANDLE_WIFI_AP_STATE_CHANGED, "Unknown state: " + apState);
                }
                if (apState == WIFI_AP_STATE_DISABLED) {
                    wifiClientsDisconnect();
                }
            }

            Runnable notify = () -> mCallbackManager.notifyWifiApInfo(config, apState);
            if (delay) {
                mHandler.postDelayed(notify, WIFI_NOTIFICATION_DELAY_MS);
            } else {
                notify.run();
            }
        }
    }

    private void wifiClientsDisconnect() {
        ClientWifiConnectionManager clientWifiConnectionManager =
                mContext.getLocalService(ClientWifiConnectionManager.class);
        clientWifiConnectionManager.disconnectAll();
    }

    /** Returns USB device from intent and check for serial number in it */
    @Nullable
    private static UsbDevice getUsbDevice(@NonNull Intent intent) {
        UsbDevice result = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
        if (result == null || UsbUtils.getSerialNumber(result) == null) {
            result = null;
        }
        return result;
    }

    /** Create new usb device in device information manager */
    @NonNull
    private DeviceInformation createDevice(@NonNull UsbDevice usbDevice) {
        DeviceInformation info = mServiceImpl.createDevice();

        String product = usbDevice.getProductName();
        String serialNumber = UsbUtils.getSerialNumber(usbDevice);
        String name = CmsUtils.nameForUsb(product, serialNumber);
        name = name == null ? "null" : name;
        mDeviceInformationManager.setDeviceName(info.getId(), name);

        Map<String, String> usbData = new ArrayMap<>();
        usbData.put(USB_ID, UsbUtils.getSerialNumber(usbDevice));
        usbData.put(USB_IDPRODUCT, "" + usbDevice.getProductId());
        usbData.put(USB_IDVENDOR, "" + usbDevice.getVendorId());
        usbData.put(USB_CLASS, "" + usbDevice.getDeviceClass());

        mDeviceInformationManager.setExtraData(info.getId(), usbData);

        return info;
    }

    /** Handle USB device attach */
    public void handleUsbAttach(@NonNull Intent intent) {
        UsbDevice usbDevice = getUsbDevice(intent);
        if (usbDevice == null) {
            mLogdog.i(HANDLE_USB_ATTACH, "UsbDevice does not have serial");
            return;
        }

        mLogdog.m(
                HANDLE_USB_ATTACH,
                "s:"
                        + UsbUtils.getSerialNumber(usbDevice)
                        + ",v:"
                        + usbDevice.getVendorId()
                        + ",p:"
                        + usbDevice.getProductId());

        String serial = UsbUtils.getSerialNumber(usbDevice);
        serial = serial == null ? "null" : serial;
        if (mContext.isRejectStateMachineRequest()) {
            String msg = "Usb event ignored after APP_STOP (" + serial + ")";
            mLogdog.i(HANDLE_USB_ATTACH, msg);
            return;
        }

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);

        if (usbManager.handleNcmAttach(usbDevice)) {
            mLogdog.i(HANDLE_USB_ATTACH, "handleNcmAttach done");
            return;
        }

        /*
         * Try to find DeviceInformation from all infos by extra data value and
         * in case in there is not any device with required data then create a new
         * device and set extra data.
         */
        String finalSerial = serial;
        DeviceInformation info =
                mDeviceInformationManager.getDevices().stream()
                        .filter(d -> finalSerial.equals(d.getExtraData(USB_ID)))
                        .filter(d -> !TextUtils.equals(d.getExtraData(USB_CLASS), "9"))
                        .findFirst()
                        .orElseGet(() -> createDevice(usbDevice));
        int infoId = info.getId();

        boolean roleSwitch = mServiceImpl.isRoleSwitch(infoId);

        usbManager.setConfigured(INVALID_DEVICE_ID);
        if (!roleSwitch) {
            // if usb capability state not DISACTIVE, drop and notify State Machine.
            for (String cap : DeviceCapability.getUsbProjectionCapabilities()) {
                if (info.getCapabilityState(cap) != DeviceCapabilityState.DISACTIVE) {
                    mServiceImpl.setCapabilityState(infoId, cap, DeviceCapabilityState.DISACTIVE);
                }
            }
        }

        UsbDescriptor descriptor = usbManager.handleUsbAttach(infoId, usbDevice);
        int port = descriptor.getHubPort();

        boolean connUpdated =
                mDeviceInformationManager.setConnected(
                        infoId, ConnectionMethodKey.CONN_USB, USB_DEVICE_CONNECTED);
        if (connUpdated) {
            mCallbackManager.changedDeviceStatus(infoId, NOTIFY_CONNECTION_STATUS_CHANGED, info);
        }

        mCallbackManager.onUsbDeviceAttach(infoId, usbDevice, roleSwitch, port);

        mServiceImpl.unsetSwitchModeFlag(infoId);

        TransitionEvent event = TransitionEvent.EV_CONNECT_USB;

        generateTransitionEvent(event, infoId);
        mContext.getLocalService(IUsbManager.class).updateUsbPortPowerLoadStatus(port);
        mContext.getLocalService(IUsbManager.class).updateUsbPortUsageStatus(port);
        mLogdog.i(HANDLE_USB_ATTACH, "done");
    }

    /** Handle USB device detach */
    public void handleUsbDetach(@NonNull Intent intent) {
        mLogdog.m(HANDLE_USB_DETACH);

        UsbDevice usbDevice = getUsbDevice(intent);
        if (usbDevice == null) {
            mLogdog.i(HANDLE_USB_DETACH, "UsbDevice does not have serial");
            return;
        }
        String serial = UsbUtils.getSerialNumber(usbDevice);
        serial = serial == null ? "null" : serial;

        String usbPath = usbDevice.getDeviceName();
        String bus = CmsUtils.getUsbBusNum(usbPath);
        String dev = CmsUtils.getUsbDevNum(usbPath);

        if (mContext.isRejectStateMachineRequest()) {
            String msg = "Usb event ignored after APP_STOP (" + serial + ")";
            mLogdog.i(HANDLE_USB_DETACH, msg);
            return;
        }

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);

        if (usbManager.handleNcmDetach(usbDevice)) {
            return;
        }

        /*
         * Try to find DeviceInformation from all infos by extra data value and
         * in case in there is not any device with required data then create a new
         * device and set extra data.
         */
        String finalSerial = serial;
        Predicate<DeviceInformation> deviceFilter =
                d -> {
                    // CACAQ-6999
                    // sometime during AOAP correct serial cannot be received
                    // and we have compare device by busnum and devnum
                    // but only during detach
                    boolean result = finalSerial.equals(d.getExtraData(USB_ID));
                    if (!result) {
                        result = CmsUtils.checkDevNum(bus, dev, d);
                    }
                    return result;
                };

        DeviceInformation info =
                mDeviceInformationManager.getDevices().stream()
                        .filter(deviceFilter)
                        .findFirst()
                        .orElse(null);
        if (info == null) {
            mDeviceInformationManager.getRemovedDevices().stream()
                    .filter(deviceFilter)
                    .findFirst()
                    .ifPresent(
                            d -> {
                                mCallbackManager.onUsbDeviceDetach(
                                        d.getId(),
                                        usbDevice,
                                        false,
                                        CmsUtils.getIntegerFromString(
                                                d.getExtraData(USB_HUBPORTNUM),
                                                CmsUsbDevice.INVALID_VAL));

                                mDeviceInformationManager.removeFromRemovedDevicesList(d);
                            });

            return;
        }
        int infoId = info.getId();

        boolean roleSwitch = mServiceImpl.isRoleSwitch(infoId);
        boolean configured = usbManager.getConfigured() == infoId;
        boolean disconnectOnRoleSwitch = (roleSwitch || configured);
        if (!disconnectOnRoleSwitch) {
            TransitionEvent event = TransitionEvent.EV_DISCONNECT_USB;

            generateTransitionEvent(event, infoId);
            boolean connUpdated =
                    mDeviceInformationManager.setConnected(
                            infoId, ConnectionMethodKey.CONN_USB, USB_DEVICE_DISCONNECTED);

            if (connUpdated) {
                mCallbackManager.changedDeviceStatus(
                        infoId, NOTIFY_CONNECTION_STATUS_CHANGED, info);
            }
        }

        int port = getUsbPortNumber(info);

        if (!configured) {
            mCallbackManager.onUsbDeviceDetach(infoId, usbDevice, roleSwitch, port);
        }

        if (!roleSwitch) {
            mDeviceInformationManager.setExtraData(infoId, USB_HUBPORTNUM, "" + INCORRECT_PORT_NUM);
            mDeviceInformationManager.setExtraData(infoId, USB_BUSNUM, "" + INCORRECT_PORT_NUM);
            mDeviceInformationManager.setExtraData(infoId, USB_PORTNUM, "" + INCORRECT_PORT_NUM);
        }

        mContext.getLocalService(IUsbManager.class).updateUsbPortPowerLoadStatus(port);
        mContext.getLocalService(IUsbManager.class).updateUsbPortUsageStatus(port);
    }

    /**
     * Used when handle BluetoothProfile events to generate system events
     *
     * @param intent is an intent from BroadcastReceiver
     * @param eventConnect is an event which used when state is BluetoothProfile.STATE_CONNECTED
     * @param eventDisconnect is an event which used when state is BluetoothProfile
     *     .STATE_DISCONNECTED
     * @param conn is BT profile connection type
     */
    private void handleBtProfileEvent(
            @NonNull Intent intent,
            @NonNull TransitionEvent eventConnect,
            @NonNull TransitionEvent eventDisconnect,
            @NonNull String conn) {

        mLogdog.m(HANDLE_BT_PROFILE_EVENT2, intent, conn);

        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        String mac = device.getAddress();
        DeviceInformation info =
                mServiceImpl.getDevicesByQuery(new DeviceQuery().eqBTMac(mac)).stream()
                        .findFirst()
                        .orElse(null);

        if (info != null && info.getId() != INVALID_DEVICE_ID) {
            int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, INVALID_STATE);
            if (state == BluetoothProfile.STATE_CONNECTED) {
                mLogdog.i(HANDLE_BT_PROFILE_EVENT2, "CONNECTED");
                info.setConnected(conn);
                info.setConnected(CONN_BT);
                generateTransitionEvent(eventConnect, info.getId());
            } else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                mLogdog.i(HANDLE_BT_PROFILE_EVENT2, "DISCONNECTED");
                info.unsetConnected(conn);
                Set<String> connected = info.getConnected();
                if (!connected.contains(CONN_A2DP) && !connected.contains(CONN_HFP)) {
                    info.unsetConnected(CONN_BT);
                }
                generateTransitionEvent(eventDisconnect, info.getId());
            } else {
                mLogdog.i(HANDLE_BT_PROFILE_EVENT2, "Unknown state: " + state);
            }
        }
    }

    /**
     * Generate TransitionEvent
     *
     * @param event can be used in state transition table
     * @param deviceId is an id of connected device
     * @throws IllegalArgumentException when event is not handled
     */
    private void generateTransitionEvent(@NonNull TransitionEvent event, int deviceId) {
        mLogdog.m(CmsBroadcastReceiverEnum.GENERATE_TRANSITION_EVENT, event, deviceId);

        mServiceImpl.requestAction(
                deviceId,
                event,
                (LocalCmsCallback)
                        status ->
                                mLogdog.i(
                                        CmsBroadcastReceiverEnum.GENERATE_TRANSITION_EVENT,
                                        "Action is done with result: " + status));
    }

    public static int getUsbPortNumber(@NonNull DeviceInformation info) {
        String portNumString = info.getExtraData(Constants.DeviceInfoKey.USB_HUBPORTNUM);
        return CmsUtils.getIntegerFromString(portNumString, CmsUsbDevice.INVALID_VAL);
    }

    @NonNull
    private static String toString(@Nullable Intent intent) {
        StringBuilder builder = new StringBuilder();
        if (intent != null) {
            String action = intent.getAction();
            if (action == null) {
                action = "null";
            }
            builder.append(action.substring(action.lastIndexOf(".") + 1)).append("extras:");

            Bundle extras = intent.getExtras();
            if (extras != null) {
                extras.keySet()
                        .forEach(
                                key ->
                                        builder.append(" k: ")
                                                .append(key)
                                                .append(" v: ")
                                                .append(extras.get(key)));
            } else {
                builder.append("null");
            }

        } else {
            builder.append("null");
        }
        return builder.toString();
    }
}
