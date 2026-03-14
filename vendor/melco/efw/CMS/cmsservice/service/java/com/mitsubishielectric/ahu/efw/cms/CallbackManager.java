/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.getObjectAsString;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.ON_CAPABILITY_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.ON_CAPABILITY_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.ON_USB_PORT_POWER_LOAD_CHANGE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.ON_USB_PORT_USAGE_CHANGE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.REGISTER_INTERNAL_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CallbackManagerEnum.UNREGISTER_INTERNAL_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CALLBACK_MANAGER;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityStateChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalEventListener;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/** Class that realised callback mechanism for ConnectionManagerService. */
public class CallbackManager implements ICallbackManager, IInternalCallbackManager {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CALLBACK_MANAGER);
    private static final int REQUEST_CAP_UPDATE_TIMEOUT_IN_MS = 6000;
    private static final AtomicInteger sRequestCapUpdateCounter = new AtomicInteger(0);
    private final ICmsContext mContext;
    private final IRemoteCallbackList mRemoteCallbackList;
    private final IUsbPortChangeCallbackList mUsbPortChangeCallbackList;
    private final List<IInternalEventListener> mInternalEventListeners;

    /** Handler to queue messages and process them in a separated thread */
    private final Handler mHandler;

    public CallbackManager(
            @NonNull ICmsContext context,
            @NonNull IRemoteCallbackList remoteCallbackList,
            @NonNull IUsbPortChangeCallbackList usbPortChangeCallbackList,
            @NonNull Handler handler) {
        mContext = context;
        mRemoteCallbackList = remoteCallbackList;
        mUsbPortChangeCallbackList = Objects.requireNonNull(usbPortChangeCallbackList);
        mHandler = handler;
        mInternalEventListeners = new ArrayList<>();
    }

    @Override
    public void registerListener(@NonNull IConnectionManagementServiceListener listener) {
        mLogdog.m(CallbackManagerEnum.REGISTER_LISTENER, listener);
        mRemoteCallbackList.registerListener(listener);
    }

    @Override
    public void unregisterListener(@NonNull IConnectionManagementServiceListener listener) {
        mLogdog.m(CallbackManagerEnum.UNREGISTER_LISTENER, listener);
        mRemoteCallbackList.unregisterListener(listener);
    }

    @Override
    public boolean registerUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        boolean result = false;
        mLogdog.m(
                CallbackManagerEnum.REGISTER_USB_PORT_CHANGE_CALLBACK, getObjectAsString(callback));

        if (callback != null) {
            result = mUsbPortChangeCallbackList.registerUsbPortChangeCallback(callback);
        }
        return result;
    }

    @Override
    public boolean unregisterUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        boolean result = false;
        mLogdog.m(
                CallbackManagerEnum.UNREGISTER_USB_PORT_CHANGE_CALLBACK,
                getObjectAsString(callback));

        if (callback != null) {
            result = mUsbPortChangeCallbackList.unregisterUsbPortChangeCallback(callback);
        }
        return result;
    }

    /**
     * Used to reduce duplicated code
     *
     * @param c Callable object
     */
    private void broadcast(@NonNull IRemoteCallbackList.Consumer c) {
        mRemoteCallbackList.broadcast(c);
    }

    /**
     * Used to reduce duplicated code
     *
     * @param c Callable object
     */
    private void broadcastUsbPortChange(@NonNull IUsbPortChangeCallbackList.Consumer c) {
        mUsbPortChangeCallbackList.broadcast(c);
    }

    @NonNull
    private static String usb2str(@Nullable UsbDevice d) {
        return d != null ? (d.getProductId() + ":" + d.getDeviceName()) : "error: null usb";
    }

    @Override
    public void onUsbDeviceAttach(
            int devId, @Nullable UsbDevice device, boolean isRoleSwitchOrReset, int portNum) {
        String devName = usb2str(device);
        if (mContext.isRejectStateMachineRequest()) {
            mLogdog.m(
                    CallbackManagerEnum.ON_USB_DEVICE_ATTACH,
                    "Skip broadcast UsbDeviceAttach during APP_STOP for " + devName);
        } else {
            mLogdog.m(
                    CallbackManagerEnum.ON_USB_DEVICE_ATTACH,
                    devId,
                    devName,
                    isRoleSwitchOrReset,
                    portNum);
            broadcast(l -> l.onUsbDeviceAttach(devId, device, isRoleSwitchOrReset, portNum));
        }
    }

    @Override
    public void onUsbDeviceDetach(
            int devId, @Nullable UsbDevice device, boolean isRoleSwitchOrReset, int portNum) {
        String devName = usb2str(device);
        if (mContext.isRejectStateMachineRequest()) {
            mLogdog.m(
                    CallbackManagerEnum.ON_USB_DEVICE_DETACH,
                    "Skip broadcast UsbDeviceDetach during APP_STOP for " + devName);
        } else {
            mLogdog.m(
                    CallbackManagerEnum.ON_USB_DEVICE_DETACH,
                    devId,
                    devName,
                    isRoleSwitchOrReset,
                    portNum);
            broadcast(l -> l.onUsbDeviceDetach(devId, device, isRoleSwitchOrReset, portNum));
        }
    }

    public void onBluetoothDeviceAttach(int devId, @Nullable BluetoothDevice device) {
        mLogdog.m(CallbackManagerEnum.ON_BLUETOOTH_DEVICE_ATTACH, devId, device);
        broadcast(l -> l.onBluetoothDeviceAttach(devId, device));
    }

    public void onBluetoothDeviceDetach(int devId, @Nullable BluetoothDevice device) {
        mLogdog.m(CallbackManagerEnum.ON_BLUETOOTH_DEVICE_DETACH, devId, device);
        broadcast(l -> l.onBluetoothDeviceDetach(devId, device));
    }

    public void notifyWifiApInfo(@Nullable WifiConfiguration config, int status) {
        String log = "config: null";
        if (config != null) {
            log =
                    "SSID:"
                            + config.SSID
                            + ",ch:"
                            + config.apChannel
                            + ",psw:"
                            + config.preSharedKey
                            + ",b:"
                            + config.apBand
                            + ",st:"
                            + status;
        }
        mLogdog.m(CallbackManagerEnum.NOTIFY_WIFI_AP_INFO, log);
        broadcast(l -> l.notifyWifiApInfo(config, status));
    }

    @Override
    public void notifyWifiApClientConnected(@NonNull String mac, @NonNull String txMac) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_WIFI_AP_CLIENT_CONNECTED2, mac, txMac);
        broadcast(l -> l.notifyWifiApClientConnected(mac, txMac));
    }

    @Override
    public void notifyWifiApClientDisconnected(
            @NonNull String mac, @NonNull String txMac, int reason) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_WIFI_AP_CLIENT_DISCONNECTED, mac, txMac, reason);
        broadcast(l -> l.notifyWifiApClientDisconnected(mac, txMac, reason));
    }

    public void notifyOtherBtDevicesStatus(@Nullable String devices) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_OTHER_BT_DEVICES_STATUS, devices);
        broadcast(l -> l.notifyOtherBtDevicesStatus(devices));
    }

    public void notifyBtDeviceDeleted(@Nullable BluetoothDevice device) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BT_DEVICE_DELETED, device);
        broadcast(l -> l.notifyBtDeviceDeleted(device));
    }

    public void notifyBtVisibleStatus(int scanMode) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BT_VISIBLE_STATUS, scanMode);
        broadcast(l -> l.notifyBtVisibleStatus(scanMode));
    }

    public void notifyBluetoothPairingRequest(@Nullable String mac, @Nullable String passKey) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BLUETOOTH_PAIRING_REQUEST, mac, passKey);
        broadcast(l -> l.notifyBluetoothPairingRequest(mac, passKey));
    }

    public void notifyBluetoothHfpConnected(@Nullable BluetoothDevice device) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BLUETOOTH_HFP_CONNECTED, device);
        broadcast(l -> l.notifyBluetoothHfpConnected(device));
    }

    public void notifyDiscoveryFinished() {
        mLogdog.m(CallbackManagerEnum.NOTIFY_DISCOVERY_FINISHED);
        broadcast(l -> l.notifyDiscoveryFinished());
    }

    public void notifyBtDisconnected(@Nullable BluetoothDevice device, int status) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BT_DISCONNECTED, device, status);
        broadcast(l -> l.notifyBtDisconnected(device, status));
    }

    public void notifyOobPairComplete(@Nullable BluetoothDevice device, int status) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_OOB_PAIR_COMPLETE, device, status);
        broadcast(l -> l.notifyOobPairComplete(device, status));
    }

    public void notifyOtherBtDevicesDisconnected() {
        mLogdog.m(CallbackManagerEnum.NOTIFY_OTHER_BT_DEVICES_DISCONNECTED);
        broadcast(l -> l.notifyOtherBtDevicesDisconnected());
    }

    public void notifyProjectionDone() {
        mLogdog.m(CallbackManagerEnum.NOTIFY_PROJECTION_DONE);
        broadcast(l -> l.notifyProjectionDone());
    }

    public void changedDeviceList(@NonNull DeviceEvent event) {
        Objects.requireNonNull(event);
        mLogdog.m(CallbackManagerEnum.CHANGED_DEVICE_LIST, event.getDeviceId());
        broadcast(l -> l.changedDeviceList(event));
        List<IInternalEventListener> list = new ArrayList<>(mInternalEventListeners);
        for (IInternalEventListener listener : list) {
            listener.onDeviceListChanged(event);
        }
    }

    @Override
    public void changedDeviceStatus(int deviceId, int reason, @Nullable DeviceInformation device) {
        mLogdog.m(CallbackManagerEnum.CHANGED_DEVICE_STATUS2, deviceId, reason, device);
        broadcast(l -> l.changedDeviceStatus(deviceId, reason, device));
    }

    public void notifyActFail(int deviceId) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_ACT_FAIL, deviceId);
        broadcast(l -> l.notifyActFail(deviceId));
    }

    public void notifyBtPairingSucceed(@Nullable String mac) {
        mLogdog.m(CallbackManagerEnum.NOTIFY_BT_PAIRING_SUCCEED, mac);
        broadcast(l -> l.notifyAboutSuccessfulBluetoothPairingRequest(mac));
    }

    public void requestCapabilitiesUpdate(int deviceId) {
        int callbacksAmount = mRemoteCallbackList.getRegisteredCallbackCount();
        UpdateStatusProcessor updateListener = new UpdateStatusProcessor(callbacksAmount, deviceId);
        Iterator<UpdateCapabilitiesCallback> callbacks = updateListener.getCallbackIterator();

        mLogdog.m(
                CallbackManagerEnum.REQUEST_CAPABILITIES_UPDATE,
                "cb:" + callbacksAmount + ", d:" + deviceId);
        broadcast(
                l -> {
                    if (callbacks.hasNext()) {
                        l.requestCapabilitiesUpdate(deviceId, callbacks.next());
                    }
                });

        updateListener.startTimer(REQUEST_CAP_UPDATE_TIMEOUT_IN_MS);
    }

    @Override
    public void onUsbPortUsageChange(@NonNull String usbID, int usage) {
        mLogdog.m(ON_USB_PORT_USAGE_CHANGE, usbID, usage);
        broadcastUsbPortChange(l -> l.onUSBPortUsageChange(Objects.requireNonNull(usbID), usage));
    }

    @Override
    public void onUsbPortPowerLoadChange(@NonNull String usbID, float powerLoad) {
        mLogdog.m(ON_USB_PORT_POWER_LOAD_CHANGE, usbID, powerLoad);
        broadcastUsbPortChange(
                l -> l.onPowerPlugLoadChange(Objects.requireNonNull(usbID), powerLoad));
    }

    private void notifyRequestCapabilitiesUpdateDone(int deviceId, int status) {
        mLogdog.m(
                CallbackManagerEnum.NOTIFY_REQUEST_CAPABILITIES_UPDATE_DONE,
                "d: " + deviceId + ", st: " + status);
        broadcast(l -> l.notifyRequestCapabilitiesUpdateDone(deviceId, status));
    }

    public void destroy() {
        mLogdog.m(CallbackManagerEnum.DESTROY);
        mHandler.removeCallbacksAndMessages(null);
        mRemoteCallbackList.kill();
    }

    @Override
    public void registerInternalListener(@NonNull IInternalEventListener listener) {
        mLogdog.m(REGISTER_INTERNAL_LISTENER, listener);
        mInternalEventListeners.add(Objects.requireNonNull(listener));
    }

    @Override
    public void unregisterInternalListener(@NonNull IInternalEventListener listener) {
        mLogdog.m(UNREGISTER_INTERNAL_LISTENER, listener);
        mInternalEventListeners.remove(Objects.requireNonNull(listener));
    }

    @Override
    public void onCapabilityChanged(@NonNull CapabilityChangedEvent event) {
        mLogdog.m(ON_CAPABILITY_CHANGED, event);
        Objects.requireNonNull(event);
        List<IInternalEventListener> list = new ArrayList<>(mInternalEventListeners);
        for (IInternalEventListener listener : list) {
            listener.onCapabilityChanged(event);
        }
    }

    @Override
    public void onCapabilityStateChanged(@NonNull CapabilityStateChangedEvent event) {
        mLogdog.m(ON_CAPABILITY_STATE_CHANGED, event);
        Objects.requireNonNull(event);
        List<IInternalEventListener> list = new ArrayList<>(mInternalEventListeners);
        for (IInternalEventListener listener : list) {
            listener.onCapabilityStateChanged(event);
        }
    }

    /**
     * Produces callback for {@link
     * IConnectionManagementServiceListener#notifyRequestCapabilitiesUpdateDone(int, int)} and then
     * listening them for response. Will call {@link
     * CallbackManager#notifyRequestCapabilitiesUpdateDone(int, int)} in the following cases: 1) all
     * callbacks was invoked 2) one of callback's result is {@link Constants#FAILURE_STATUS} in this
     * case there is no reason to wait another callbacks. 3) if timeout limit is exceeded
     */
    private final class UpdateStatusProcessor {
        private final int mDeviceId;
        private volatile int mResponseCounter;
        private final int mId = sRequestCapUpdateCounter.getAndIncrement();

        private UpdateStatusProcessor(int callbacksAmount, int deviceId) {
            mResponseCounter = callbacksAmount;
            mDeviceId = deviceId;
        }

        @NonNull
        private Iterator<UpdateCapabilitiesCallback> getCallbackIterator() {
            ArrayList<UpdateCapabilitiesCallback> result = new ArrayList<>();
            for (int i = 0; i < mResponseCounter; i++) {
                result.add(new UpdateCapabilitiesCallback(this));
            }
            return result.iterator();
        }

        private void requestUpdateDone(int status) {
            synchronized (this) {
                mLogdog.m(
                        CallbackManagerEnum.NOTIFY_REQUEST_CAPABILITIES_UPDATE_DONE,
                        "id: " + mId + ", cnt:" + mResponseCounter + ", st:" + status);
                if (mResponseCounter == 0) {
                    return;
                }

                if (status == Constants.FAILURE_STATUS) {
                    mResponseCounter = 0;
                } else {
                    mResponseCounter--;
                }

                if (mResponseCounter <= 0) {
                    notifyRequestCapabilitiesUpdateDone(mDeviceId, status);
                }
            }
        }

        private void timeoutUpdate() {
            synchronized (this) {
                mLogdog.m(
                        CallbackManagerEnum.NOTIFY_REQUEST_CAPABILITIES_UPDATE_DONE,
                        "timeout update. id: " + mId + ", cnt:" + mResponseCounter);
                if (mResponseCounter == 0) {
                    return;
                }
                mResponseCounter = 0;
                notifyRequestCapabilitiesUpdateDone(mDeviceId, Constants.FAILURE_STATUS);
            }
        }

        private void startTimer(int timeoutInMs) {
            mHandler.postDelayed(this::timeoutUpdate, timeoutInMs);
        }
    }

    /**
     * Notify parent {@link UpdateStatusProcessor} about status of the requested capabilities update
     * operation from {@link IConnectionManagementServiceListener}.
     */
    private static final class UpdateCapabilitiesCallback
            extends IConnectionManagementServiceCallback.Stub {

        private final UpdateStatusProcessor mStatusProcessor;

        private UpdateCapabilitiesCallback(@NonNull UpdateStatusProcessor owner) {
            mStatusProcessor = owner;
        }

        @Override
        public void onFinish(int status) {
            mStatusProcessor.requestUpdateDone(status);
        }
    }
}
