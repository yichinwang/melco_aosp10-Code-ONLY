/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.bluetooth.BluetoothAdapter;
import android.hardware.usb.UsbDevice;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * IBinder wrapper class of ConnectionManagementService.IInterface Connection Management Service
 * Manager is used by Melco apps and services via this class.
 *
 * @author Dmytro Shestakov
 */
public final class ConnectionManagementServiceManager {
    private static IBinder sBinder;
    private static ConnectionManagementServiceManager sInstance;
    private IConnectionManagementService mInterface;
    private String mOwnerName;
    private String mCms2Owner;
    private String mOwner2Cms;

    private static final LogCMS mLog =
            new LogCMS(
                    ConnectionManagementServiceManager.class.getSimpleName(),
                    Constants.LogCatTags.TAG_CMSPUBLIC);
    /**
     * Private constructor. Instance of this class can be obtained using only singleton pattern.
     *
     * @param iBinder IBinder instance of the ConnectionManagementService
     */
    private ConnectionManagementServiceManager(@NonNull IBinder iBinder) {
        mCms2Owner = "";
        mOwner2Cms = "";
        mLog.d("call ConnectionManagementServiceManager(iBinder=" + iBinder + ")");
        setInterface(iBinder);
    }

    /**
     * Creates interface instance
     *
     * @param iBinder IBinder instance of the ConnectionManagerService
     */
    private void setInterface(@NonNull IBinder iBinder) {
        mLog.d("call setInterface(iBinder=" + iBinder + ")");
        if (iBinder instanceof IConnectionManagementService) {
            mInterface = (IConnectionManagementService) iBinder;
        } else {
            mInterface = IConnectionManagementService.Stub.asInterface(iBinder);
        }
    }

    /**
     * Static method. Saves IBinder instance for later use.
     *
     * @param iBinder IBinder instance of the ConnectionManagementService
     */
    public static void setBinder(@NonNull IBinder iBinder) {
        mLog.d("call setBinder(iBinder=" + iBinder + ")");
        sBinder = iBinder;
        synchronized (ConnectionManagementServiceManager.class) {
            if (sInstance != null) {
                mLog.d("setBinder if(sInstance != null)=true");
                sInstance.setInterface(iBinder);
            }
        }
    }

    /**
     * Add Bt device information to the ConnectionManagementService storage
     *
     * @param name paired bluetooth device name
     * @param mac paired bluetooth MAC address
     * @return non <code>null</code> instance of AddBtDeviceResult.
     */
    @NonNull
    public AddBtDeviceResult addBtDevice(@Nullable String name, @Nullable String mac) {
        mLog.uml1(mOwner2Cms + "addBtDevice(" + name + "," + mac + ")");
        AddBtDeviceResult result =
                new AddBtDeviceResult(
                        Constants.INVALID_DEVICE_ID, AddBtDeviceResult.BT_DEVICE_RESULT_ERROR);

        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            if (name == null) {
                name = "";
            }
            try {
                result = mInterface.addBtDevice(name, mac);
                mLog.uml1(mCms2Owner + "addBtDevice=" + result);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "addBtDevice() = error addBtDevice remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "addBtDevice() = error BT mac is invalid: " + mac);
        }
        return result;
    }

    /** @deprecated please use #remove(int) */
    @Deprecated
    public boolean removeDevice(int deviceId) {
        return remove(deviceId) >= 0;
    }

    /**
     * Remove information about device from CMS by id.
     *
     * @param deviceId is an id of device to be removed
     * @return one of the value defined in {@link Constants.RemoveDeviceStatus}
     */
    public int remove(int deviceId) {
        int result;
        try {
            result = mInterface.removeDevice(deviceId);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error remove remote exception", e);
            result = Constants.RemoveDeviceStatus.ERROR;
        }
        return result;
    }

    /**
     * Static method. Returns manager instance using singleton pattern.
     *
     * @return ConnectionManagementServiceManager instance
     */
    @NonNull
    public static synchronized ConnectionManagementServiceManager getInstance() {
        mLog.d("call getInstance()");
        if (sInstance == null) {
            mLog.d("getInstance if(sInstance=null)");
            sInstance = new ConnectionManagementServiceManager(sBinder);
        }
        mLog.d("return getInstance(sInstance=" + sInstance + ")");
        return sInstance;
    }

    /**
     * Get current {@link BluetoothOobInfo} from bluetooth adapter. Request < Get Bluetooth OOB info
     * >
     *
     * @return {@link BluetoothOobInfo} or <code>null</code> if info can't be obtained
     */
    @Nullable
    public BluetoothOobInfo getBluetoothOobInfo() {
        BluetoothOobInfo result = null;
        try {
            mLog.uml1(mOwner2Cms + "getBluetoothOobInfo()");
            result = mInterface.getBluetoothOobInfo();
            mLog.uml1(
                    mCms2Owner
                            + "getBluetoothOobInfo="
                            + (result == null ? "null" : result.getMacAddress()));
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getBluetoothOobInfo remote exception", e);
        }
        return result;
    }

    /**
     * Write information about remote bluetooth device to the bt_config.conf
     *
     * <p>Set current {@link BluetoothOobInfo} information into bluetooth adapter. Request < Set
     * Bluetooth OOB info >
     *
     * @return <code>true</code> if result is successful
     */
    public boolean setBluetoothOobInfo(
            @NonNull String name, @NonNull String linkKey, @Nullable String mac, int linkKeyType) {
        mLog.uml1(
                mOwner2Cms
                        + "setBluetoothOobInfo("
                        + "name="
                        + name
                        + ", linkKey= "
                        + linkKey
                        + ", mac="
                        + mac
                        + ", linkKeyType= "
                        + linkKeyType
                        + ")");

        boolean result = false;

        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            try {
                result = mInterface.setBluetoothOobInfo(name, linkKey, mac, linkKeyType);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error setBluetoothOobInfo remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error BT mac is invalid: " + mac);
        }
        return result;
    }

    /**
     * Start hotspot with required band.
     *
     * @param band can be {@link Constants#WIFI_5HGZ_BAND} to start soft AP with 5HGz or {@link
     *     Constants#WIFI_2HGZ_BAND} to start 2.4HGz.
     * @return return status of operation. If status is {@link Constants#SUCCESS_STATUS} then
     *     operation has been added to the queue and will be invoked. If status is {@link
     *     Constants#BAND_IS_NOT_ALLOWED} then it means soft AP cannot be started with passed band
     *     and operation will not be done. If status is {@link
     *     Constants#COMMUNICATION_WITH_BINDER_ERROR} then error has been occurred during
     *     communication between manager and binder of service and result of operation is unknown.
     * @see {@link IConnectionManagementService#setupWifiAp(int)}
     */
    public int setupWifiAp(int band) {
        mLog.uml1(mOwner2Cms + "setupWifiAp(band=" + band + ")");
        int returnValue;
        try {
            returnValue = mInterface.setupWifiAp(band);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setupWifiAp remote exception", e);
            returnValue = Constants.COMMUNICATION_WITH_BINDER_ERROR;
        }
        return returnValue;
    }

    /**
     * Start hotspot with required band and capability.
     *
     * @param band can be {@link Constants#WIFI_5HGZ_BAND} to start soft AP with 5HGz or {@link
     *     Constants#WIFI_2HGZ_BAND} to start 2.4HGz.
     * @param cap can be {@link DeviceInformation.DeviceCapability#CAP_WIFI_ANDROIDAUTO} or {@link
     *     DeviceInformation.DeviceCapability#CAP_WIFI_ANDROIDAUTO} to start soft AP with respective
     *     country restrictions.
     * @return return status of operation. If status is {@link Constants#SUCCESS_STATUS} then
     *     operation has been added to the queue and will be invoked. If status is {@link
     *     Constants#BAND_IS_NOT_ALLOWED} then it means soft AP cannot be started with passed band
     *     and operation will not be done. If status is {@link
     *     Constants#COMMUNICATION_WITH_BINDER_ERROR} then error has been occurred during
     *     communication between manager and binder of service and result of operation is unknown.
     * @see {@link IConnectionManagementService#setupWifiApWithMode(int, String)}
     */
    public int setupWifiApWithMode(int band, @Nullable String cap) {
        mLog.uml1(mOwner2Cms + "setupWifiAp(band=" + band + ")");
        int returnValue;
        try {
            returnValue = mInterface.setupWifiApWithMode(band, cap);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setupWifiAp remote exception", e);
            returnValue = Constants.COMMUNICATION_WITH_BINDER_ERROR;
        }
        return returnValue;
    }

    /** Stop Wi-Fi hotspot. */
    public void stopWifiAp() {
        mLog.uml1(mOwner2Cms + "setupWifiAp()");
        try {
            mInterface.stopWifiAp();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error stopWifiAp remote exception", e);
        }
    }

    /**
     * Collect and return all paired and connected {@link BtHfpDevice}s Request < Get paired and
     * connected BT devices >
     *
     * @return non <code>null</code> value
     */
    @NonNull
    public List<BtHfpDevice> getPairedAndConnectedBtDevices() {
        List<BtHfpDevice> result = Collections.emptyList();
        mLog.uml1(mOwner2Cms + "getPairedAndConnectedBtDevices()");
        try {
            result = mInterface.getPairedAndConnectedBtDevices();
            mLog.uml1(mCms2Owner + "getPairedAndConnectedBtDevices result_sz=" + result.size());
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getPairedAndConnectedBtDevices remote exception", e);
        }
        return result;
    }

    /**
     * Register {@link IConnectionManagementServiceListener} for notifying it about system events
     * and devices' states
     *
     * @param listener of {@link IConnectionManagementService}
     */
    public void registerListener(@NonNull IConnectionManagementServiceListener listener) {
        mLog.uml1(mOwner2Cms + "registerListener(listener=" + listener + ")");
        try {
            mInterface.registerListener(listener);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error registerListener remote exception", e);
        }
    }

    /**
     * Unregister {@link IConnectionManagementServiceListener} from listening
     * ConnectionManagementService
     *
     * @param listener of {@link IConnectionManagementService} which already was registered before.
     */
    public void unregisterListener(@NonNull IConnectionManagementServiceListener listener) {
        mLog.uml1(mOwner2Cms + "unregisterListener(listener=" + listener + ")");
        try {
            mInterface.unregisterListener(listener);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error unregisterListener remote exception", e);
        }
    }

    /**
     * Register {@link IUsbPortChangeCallback} for notifying it about changes on Usb Ports.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    public boolean registerUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        boolean result;
        try {
            result = mInterface.registerUsbPortChangeCallback(callback);
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    /**
     * Unregister {@link IUsbPortChangeCallback} from listening changes from Usb Ports.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    public boolean unregisterUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback) {
        boolean result;
        try {
            result = mInterface.unregisterUsbPortChangeCallback(callback);
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    /**
     * Disconnect all bluetooth devices which are currenly connected except devices in parameter
     * Request < Clean up other device >
     *
     * @param devices is a <code>String</code> with bluetooth MAC addresses separated with a space
     *     character of the devices which mustn't be disconnected
     */
    public void disconnectOtherBtDevices(@Nullable String devices) {
        mLog.uml1(mOwner2Cms + "disconnectOtherBtDevices(dev=" + devices + ")");

        if (devices != null) {
            devices = devices.toUpperCase();
        } else {
            devices = "";
        }

        String invalidMacs =
                Arrays.stream(devices.split("[ ]+"))
                        .filter(mac -> !BluetoothAdapter.checkBluetoothAddress(mac))
                        .collect(Collectors.joining());
        if (invalidMacs.isEmpty()) {
            try {
                mInterface.disconnectOtherBtDevices(devices);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error disconnectOtherBtDevices remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error BT macs are invalid: " + invalidMacs);
        }
    }

    /**
     * Disconnect bluetooth devices which are currenly connected filtered by DeviceQuery parameter
     * Request < Clean up other device >
     */
    public void disconnectBtDevicesByQuery(@NonNull DeviceQuery query, int profile) {
        mLog.uml1(mOwner2Cms + "disconnectBtDevicesByQuery(p=" + profile + ")");
        try {
            mInterface.disconnectBtDevicesByQuery(query, profile);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error disconnectBtDevicesByQuery remote exception", e);
        }
    }

    /** Canceling activating projection. Can be applied only during starting projection */
    public void cancelActivatingProjection() {
        mLog.uml1(mOwner2Cms + "cancelingActivatingProjection()");
        try {
            mInterface.cancelActivatingProjection();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error cancelingActivatingProjection", e);
        }
    }

    /**
     * Request to perform action
     *
     * @param deviceId is an id of the device
     * @param request is a request id
     * @param callback call callback.onFinish after sending information to Device mirror manager
     * @see {@link Constants} to get request ids
     */
    public void requestProjection(
            int deviceId, int request, @NonNull IConnectionManagementServiceCallback callback) {
        mLog.uml1(mOwner2Cms + "requestProjection(" + deviceId + "," + request + ",cb)");
        try {
            mInterface.requestProjection(deviceId, request, callback);
        } catch (RemoteException e) {
            try {
                mLog.umle1(mCms2Owner + "error requestProjection remote exception", e);
                callback.onFinish(request);
            } catch (RemoteException re) {
                mLog.umle1(mCms2Owner + "error onFinish callBack", re);
            }
        }
    }

    /** Start connection via RF COMM */
    public void listenRfcomm() {
        mLog.uml1(mOwner2Cms + "listenRfcomm()");
        try {
            mInterface.listenRfcomm();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error listenRfcomm remote exception", e);
        }
    }

    /**
     * Set device capability
     *
     * @param deviceId is a device id
     * @param key is a capability key
     */
    public void setCapability(int deviceId, @NonNull String key) {
        mLog.uml1(mOwner2Cms + "setCapability(dev=" + deviceId + ",key=" + key + ")");
        try {
            mInterface.setCapability(deviceId, key);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setCapability remote exception", e);
        }
    }

    /**
     * Remove device capability
     *
     * @param deviceId is a device id
     * @param key is a capability key
     */
    public void unsetCapability(int deviceId, @NonNull String key) {
        mLog.uml1(mOwner2Cms + "unsetCapability(dev=" + deviceId + ",key=" + key + ")");
        try {
            mInterface.unsetCapability(deviceId, key);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error unsetCapability remote exception", e);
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
     *     "usb_ipod carplay". Parameter can empty string but should be never null
     * @return result of operation:<br>
     *     - {@link Constants#SUCCESS_STATUS} in case if operation was successfully done<br>
     *     - {@link Constants#COMMUNICATION_WITH_BINDER_ERROR} if case if binder is dead or call was
     *     not successful.
     */
    public int changeCapability(int id, @NonNull String setCap, @NonNull String unsetCap) {
        int result;
        try {
            mInterface.changeCapability(id, setCap, unsetCap);
            result = Constants.SUCCESS_STATUS;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error changeCapability remote exception", e);
            result = Constants.COMMUNICATION_WITH_BINDER_ERROR;
        }
        return result;
    }

    /**
     * Init for capability update sequence. CMS will ask all listeners to update capabilities.
     *
     * @param deviceId is a id of the device wich should be updated.
     */
    public void forceCapabilitiesUpdate(int deviceId) {
        mLog.uml1(mOwner2Cms + "forceCapabilitiesUpdate(dev=" + deviceId);
        try {
            mInterface.forceCapabilitiesUpdate(deviceId);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error forceCapabilitiesUpdate remote exception", e);
        }
    }

    /** Set bluetooth visible for discovery */
    public void setBtVisibleForPairAndConnect(@Nullable String mac, boolean isActive) {
        mLog.uml1(mOwner2Cms + "setBtVisibleForPairAndConnect(" + mac + "," + isActive + ")");

        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            try {
                mInterface.setBtVisibleForPairAndConnect(mac, isActive);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error setBtVisibleForPairAndConnect remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error BT mac is invalid: " + mac);
        }
    }

    /**
     * Accept pairing request with device with specified MAC
     *
     * @param mac is a bluetooth mac of device
     */
    public void acceptBluetoothPairingRequest(@Nullable String mac) {
        mLog.uml1(mOwner2Cms + "acceptBluetoothPairingRequest(" + mac + ")");
        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            try {
                mInterface.acceptBluetoothPairingRequest(mac);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error acceptBluetoothPairingRequest remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error BT mac is invalid: " + mac);
        }
    }

    /** Get all connected USB devices */
    @NonNull
    public List<UsbDevice> getUsbConnectedDevices() {
        List<UsbDevice> devices = Collections.emptyList();
        try {
            mLog.uml1(mOwner2Cms + "getUsbConnectedDevices()");
            devices = mInterface.getUsbConnectedDevices();
            mLog.uml1(mCms2Owner + "getUsbConnectedDevices sz=" + devices.size());
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getUsbConnectedDevices remote exception", e);
        }
        return devices;
    }

    /** Get UsbDevice structure by internal int id */
    @Nullable
    public UsbDevice getUsbDeviceById(int devId) {
        UsbDevice device = null;
        try {
            mLog.uml1(mOwner2Cms + "getUsbDeviceById(" + devId + ")");
            device = mInterface.getUsbDeviceById(devId);
            mLog.uml1(mCms2Owner + "getUsbDeviceById result=" + device);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getUsbDeviceById remote exception", e);
        }
        return device;
    }

    /**
     * Start bluetooth discovery
     *
     * <p>Request< Start Bluetooth service discovery (Inquiry)>
     */
    public void startBluetoothServiceDiscovery() {
        mLog.uml1(mOwner2Cms + "startBluetoothServiceDiscovery()");
        try {
            mInterface.startBluetoothServiceDiscovery();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error startBluetoothServiceDiscovery remote exception", e);
        }
    }

    /**
     * Request ConnectManager to connect to a specific Bluetooth device. Request < Connect HFP
     * [Dev:A] >
     *
     * @param device is a bluetooth MAC address
     */
    public void connectHfpDevice(@Nullable String device) {
        mLog.uml1(mOwner2Cms + "connectHfpDevice(dev=" + device + ")");

        if (device != null) {
            device = device.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(device)) {
            try {
                mInterface.connectHfpDevice(device);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error connectHfpDevice remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error BT mac is invalid: " + device);
        }
    }

    /**
     * The list of available bluetooth devices, and every device is represented by class
     * BtHfpDevice. Request< get all available BT devices which supports AAP >
     *
     * @return non <code>null</code> value
     */
    @NonNull
    public List<BtHfpDevice> getAvailableBluetoothDevices() {
        List<BtHfpDevice> devices = Collections.emptyList();
        try {
            mLog.uml1(mOwner2Cms + "getAvailableBluetoothDevices()");
            devices = mInterface.getAvailableBluetoothDevices();
            mLog.uml1(mCms2Owner + "getAvailableBluetoothDevices sz=" + devices.size());
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getAvailableBluetoothDevices remote exception", e);
        }
        return devices;
    }

    /**
     * Get devices information
     *
     * @return non <code>null</code> value
     */
    @NonNull
    public List<DeviceInformation> getDevices() {
        List<DeviceInformation> devices = Collections.emptyList();
        try {
            mLog.uml1(mOwner2Cms + "getDevices()");
            devices = mInterface.getDevices();
            if (devices == null) {
                devices = Collections.emptyList();
            }
            mLog.uml1(mCms2Owner + "getDevices sz=" + devices.size());
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getDevices remote exception", e);
        }
        return devices;
    }

    /**
     * Get devices based on DeviceQuery filter rules
     *
     * @return non <code>null</code> value
     */
    @NonNull
    public List<DeviceInformation> getDevicesByQuery(@NonNull DeviceQuery query) {
        List<DeviceInformation> devices = Collections.emptyList();
        try {
            mLog.uml1(mOwner2Cms + "getDevicesByQuery()");
            devices = mInterface.getDevicesByQuery(query);
            mLog.uml1(mCms2Owner + "getDevicesByQuery sz=" + devices.size());
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getDevicesByQuery remote exception", e);
        }
        return devices;
    }

    /**
     * Get single device information
     *
     * @param integer value of device ID
     * @return DeviceInformation instance or null if devId is wrong
     */
    @Nullable
    public DeviceInformation getDeviceInformation(int deviceId) {
        DeviceInformation devInfo = null;
        try {
            mLog.uml1(mOwner2Cms + "getDeviceInformation(" + deviceId + ")");
            devInfo = mInterface.getDeviceInformation(deviceId);
            mLog.uml1(
                    mCms2Owner
                            + "getDeviceInformation="
                            + (devInfo != null ? devInfo.getName() : "null"));
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getDeviceInformation remote exception", e);
        }
        return devInfo;
    }

    /**
     * Save some string value in {@link DeviceInformatino}
     *
     * <p>To unset value just call this method this <code>null</code> value.
     *
     * @param deviceId
     * @param key
     * @param value
     */
    public void setDeviceExtraData(int deviceId, @NonNull String key, @Nullable String value) {
        mLog.uml1(mOwner2Cms + "setDeviceExtraData(" + deviceId + "," + key + "," + value + ")");

        if (Constants.DeviceInfoKey.BT_ADDRESS.equals(key) && value != null) {
            value = value.toUpperCase();
        }
        try {
            mInterface.setDeviceExtraData(deviceId, key, value);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setDeviceExtraData remote exception", e);
        }
    }

    /**
     * Merge of two devices into one. Devices will be merged into Bt device and device with deviceId
     * will be dropped.
     *
     * @param mac is bluetooth MAC address
     * @param deviceId
     * @return <code>true</code> if merge is done successfully. Result will be <code>false</code> in
     *     case if deviceId is incorrect or device already contains mac.
     */
    public boolean mergeDevices(@Nullable String mac, int deviceId) {
        mLog.uml1(mOwner2Cms + "mergeDevices(" + mac + "," + deviceId + ")");

        boolean result = false;
        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            try {
                result = mInterface.mergeDevices(mac, deviceId);
                mLog.uml1(mCms2Owner + "mergeDevices=" + result);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error mergeDevices remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error invalid BT mac=" + mac);
        }
        return result;
    }

    /**
     * Return last used device id regarding the capability
     *
     * @param capability
     * @return deviceId, if none return {@link Constants#INVALID_DEVICE_ID}
     */
    public int getLastUsedDeviceId(@NonNull String capability) {
        int deviceId = Constants.INVALID_DEVICE_ID;
        try {
            mLog.uml1(mOwner2Cms + "getLastUsedDeviceId(cap=" + capability + ")");
            deviceId = mInterface.getLastUsedDeviceId(capability);
            mLog.uml1(mCms2Owner + "getLastUsedDeviceId=" + deviceId);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getLastUsedDeviceId remote exception", e);
        }
        return deviceId;
    }

    /**
     * Return last active capability regarding the device
     *
     * @param deviceId
     * @return active capability, if none return {@link
     *     DeviceInformation.DeviceCapability#CAP_INVALID}
     */
    @NonNull
    public String getLastActivedCapability(int deviceId) {
        String lastActived = DeviceInformation.DeviceCapability.CAP_INVALID;
        try {
            mLog.uml1(mOwner2Cms + "getLastActivedCapability(" + deviceId + ")");
            lastActived = mInterface.getLastActivedCapability(deviceId);
            mLog.uml1(mCms2Owner + "getLastActivedCapability=" + lastActived);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getLastActivedCapability remote exception", e);
        }
        return lastActived;
    }

    /**
     * Return avaliable wireless modes for current country
     *
     * @return bitmask of {@link Constants.WifiModes}. If no wireless modes are supported {@link
     *     Constants.WifiModes#WIFI_MODE_NONE} returned.
     */
    public int getSupportedWirelessModesList() {
        int wirelessCapabilitiesList = Constants.WifiModes.WIFI_MODE_NONE;
        try {
            mLog.uml1(mOwner2Cms + "getSupportedWirelessModesList()");
            wirelessCapabilitiesList = mInterface.getSupportedWirelessModesList();
            mLog.uml1(mCms2Owner + "getSupportedWirelessModesList=" + wirelessCapabilitiesList);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getSupportedWirelessModesList remote exception", e);
        }
        return wirelessCapabilitiesList;
    }

    /**
     * Return avaliable Wifi band list
     *
     * @param wifiMode {@link Constants.WifiModes} value
     * @param filtered if true list of avalible bands trimmed in dependence of mode else full
     *     avaliable Wifi band list returned
     * @return avaliable Wifi band list
     */
    @NonNull
    public int[] getSupportedWiFiChannels(int wifiMode, boolean filtered) {
        int[] result = new int[0];
        mLog.uml1(
                mOwner2Cms
                        + "getSupportedWiFiChannels(mode="
                        + wifiMode
                        + ",filtered="
                        + filtered
                        + ")");
        try {
            result = mInterface.getSupportedWiFiChannels(wifiMode, filtered);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getSupportedWiFiChannels remote exception", e);
        }

        mLog.uml1(mOwner2Cms + "getSupportedWiFiChannels=" + Arrays.asList(result));
        return result;
    }

    /**
     * Clear last used device id regarding the capability
     *
     * @param capability
     */
    public void clearLastUsedDeviceId(@NonNull String capability) {
        mLog.uml1(mOwner2Cms + "clearLastUsedDeviceId(cap=" + capability + ")");
        try {
            mInterface.clearLastUsedDeviceId(capability);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error clearLastUsedDeviceId remote exception", e);
        }
    }

    /**
     * Clear last active capability regarding the device
     *
     * @param deviceId
     */
    public void clearLastActivedCapability(int deviceId) {
        mLog.uml1(mOwner2Cms + "clearLastActivedCapability(dev=" + deviceId + ")");
        try {
            mInterface.clearLastActivedCapability(deviceId);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error clearLastActivedCapability remote exception", e);
        }
    }

    /**
     * Notify if some device asks for pairing with passKey
     *
     * @param mac of device which asks for pairing
     * @param passKey is key which was passed for pairing
     */
    public void notifyBluetoothPairingRequest(@Nullable String mac, @NonNull String passKey) {
        mLog.uml1(mOwner2Cms + "notifyBluetoothPairingRequest(" + mac + "," + passKey + ")");

        if (mac != null) {
            mac = mac.toUpperCase();
        }
        if (BluetoothAdapter.checkBluetoothAddress(mac)) {
            try {
                mInterface.notifyBluetoothPairingRequest(mac, passKey);
            } catch (RemoteException e) {
                mLog.umle1(mCms2Owner + "error notifyBluetoothPairingRequest remote exception", e);
            }
        } else {
            mLog.umle1(mCms2Owner + "error invalid BT mac=" + mac);
        }
    }

    /**
     * Enable Wi-Fi AP and Bluetooth communication
     *
     * @param callback - callback for checking wireless modules state. This callback will be called
     *     twice.
     * @return true on call success
     */
    public boolean turnOnWireless(@Nullable IConnectionManagementServiceCallback callback) {
        boolean status = false;
        mLog.uml1(mOwner2Cms + "turnOnWireless()");
        try {
            mInterface.turnOnWireless(callback);
            status = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error turnOnWireless remote exception", e);
        }
        return status;
    }

    /**
     * Disable Wi-Fi STA and Bluetooth communication
     *
     * @param callback - callback for checking wireless modules state. This callback will be called
     *     twice.
     * @return true on call success
     */
    public boolean turnOffWireless(@Nullable IConnectionManagementServiceCallback callback) {
        boolean status = false;
        mLog.uml1(mOwner2Cms + "turnOffWireless()");
        try {
            mInterface.turnOffWireless(callback);
            status = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error turnOffWireless remote exception", e);
        }
        return status;
    }

    /**
     * @see IConnectionManagementService#turnOffBluetooth(IConnectionManagementServiceCallback)
     * @return true if call has been performed
     */
    public boolean turnOffBluetooth(@Nullable IConnectionManagementServiceCallback callback) {
        boolean result;
        try {
            mInterface.turnOffBluetooth(callback);
            result = true;
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    /**
     * Save wireless connection states according to current state
     *
     * @param callback - callback for checking wireless module's state
     */
    public void suspendWireless(@Nullable IConnectionManagementServiceCallback callback) {
        mLog.uml1(mOwner2Cms + "suspendWireless(callback= " + callback + ")");
        try {
            mInterface.suspendWireless(callback);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error turnOffWireless remote exception", e);
        }
    }

    /**
     * Restore wireless connection states according to saved states
     *
     * @param callback - callback for checking wireless module's state
     */
    public void restoreWireless(@Nullable IConnectionManagementServiceCallback callback) {
        mLog.uml1(mOwner2Cms + "restoreWireless(callback= " + callback + ")");
        try {
            mInterface.restoreWireless(callback);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error turnOffWireless remote exception", e);
        }
    }

    /** Generate new Wi-Fi hotspot password and reinit AP. This is asynchronous operation */
    @Deprecated
    public void resetWifiPasswordForProjection() {
        resetWifiPasswordForProjection(
                new IConnectionManagementServiceCallback.Stub() {
                    @Override
                    public void onFinish(int status) {
                        mLog.e("Deprecated implementation was called");
                    }
                });
    }

    /**
     * Generate new Wi-Fi hotspot password and reinit AP. This is asynchronous operation
     *
     * @param callback will be called and result of operation will be passed. Valid operation
     *     results are {@link Constants#SUCCESS_STATUS} and {@link Constants#FAILURE_STATUS}
     */
    public void resetWifiPasswordForProjection(
            @NonNull IConnectionManagementServiceCallback callback) {
        mLog.uml1(mOwner2Cms + "resetWifiPasswordForProjection()");
        try {
            mInterface.resetWifiPasswordForProjection(callback);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error resetWifiPasswordForProjection remote exception", e);
        }
    }

    /**
     * Obtain {@IBinder} of DeviceManager and Device Mirroring Manager services
     *
     * @param serviceId one of {@link Constants.InteractionServiceIdentificator} values
     * @param serviceBinder
     * @return registar status {@link Constants#REGISTER_SERVICE_SUCCESSFULLY} if registration was
     *     success else {@link Constants#REGISTER_SERVICE_FAILED}
     */
    public int registerService(int serviceId, @NonNull IBinder serviceBinder) {
        int registerStatus = Constants.REGISTER_SERVICE_FAILED;
        switch (serviceId) {
            case Constants.InteractionServiceIdentificator.DEVICE_MIRROR_MANAGER:
                mOwnerName = "DMM";
                break;
            case Constants.InteractionServiceIdentificator.DEVICE_MANAGER:
                mOwnerName = "DM";
                break;
            default:
                mOwnerName = "";
        }
        mCms2Owner = "CMS->" + mOwnerName + ":";
        mOwner2Cms = mOwnerName + "->CMS" + ":";
        try {
            registerStatus = mInterface.registerService(serviceId, serviceBinder);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error registerService remote exception", e);
        }
        return registerStatus;
    }

    public boolean setSwitchModeFlag(int deviceId) {
        boolean result;
        try {
            mInterface.setSwitchModeFlag(deviceId);
            result = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setSwitchModeFlag remote exception", e);
            result = false;
        }
        return result;
    }

    public boolean unsetSwitchModeFlag(int deviceId) {
        boolean result;
        try {
            mInterface.unsetSwitchModeFlag(deviceId);
            result = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error unsetSwitchModeFlag remote exception", e);
            result = false;
        }
        return result;
    }

    /** Switches state of Wi-Fi adapter according to passed mode. */
    public boolean switchWifiMode(int mode, boolean auto) {
        boolean result;
        try {
            result = mInterface.switchWifiMode(mode, auto);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error switchWifiMode remote exception", e);
            result = false;
        }
        return result;
    }

    /** Switches state of BT adapter according to passed mode. */
    public boolean switchBtMode(int mode, boolean auto) {
        boolean result;
        try {
            result = mInterface.switchBtMode(mode, auto);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error switchBtMode remote exception", e);
            result = false;
        }
        return result;
    }

    /** Returns current information about states of wireless adapters. */
    @NonNull
    public WirelessModeInfo getWirelessMode() {
        WirelessModeInfo result = null;
        try {
            result = mInterface.getWirelessMode();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getWirelessMode remote exception", e);
        }
        if (result == null) {
            result = new WirelessModeInfo();
        }
        return result;
    }

    /** Returns list of MediaHub descriptors regarding current carline. */
    @NonNull
    public List<MediaHubDescriptor> getMediaHubDescriptors() {
        List<MediaHubDescriptor> result;
        try {
            result = mInterface.getMediaHubDescriptors();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getMediaHubDescriptors remote exception", e);
            result = null;
        }
        if (result == null) {
            result = Collections.emptyList();
        }
        return result;
    }

    public boolean forceCheckSuspendedUsbState() {
        boolean result;
        try {
            result = mInterface.forceCheckSuspendedUsbState();
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    @Nullable
    public WifiParameter getWifiParameter() {
        WifiParameter result;
        try {
            result = mInterface.getWifiParameter();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getWifiParameter remote exception", e);
            result = null;
        }
        return result;
    }

    public void setProjectionChannelForDebug(
            int channel, @Nullable IConnectionManagementServiceCallback callback) {
        try {
            mInterface.setProjectionChannelForDebug(channel, callback);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setProjectionChannelForDebug remote exception", e);
        }
    }

    public void setUsbGroupMode(int groupNum, int groupMode) {
        try {
            mInterface.setUsbGroupMode(groupNum, groupMode);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error setUsbGroupMode remote exception", e);
        }
    }

    public int getUsbGroupMode(int group) {
        int groupMode = -1;
        try {
            groupMode = mInterface.getUsbGroupMode(group);
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getUsbGroupMode remote exception", e);
        }
        return groupMode;
    }

    /**
     * Returns diagnostic information of the MediaHub
     *
     * @see MediaHubInfoResult
     */
    @Nullable
    public MediaHubInfoResult getMediaHubInformation() {
        MediaHubInfoResult result;
        try {
            result = mInterface.getMediaHubInformation();
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error getMediaHubInformation remote exception", e);
            result = null;
        }
        return result;
    }

    /** Return Wi-Fi AP interface name. */
    @NonNull
    public String getApInterfaceName() {
        String result = "";
        try {
            result = mInterface.getApInterfaceName();
        } catch (RemoteException e) {
        }
        return result;
    }

    public boolean requestUsbMode(
            @Nullable UsbModeRequest request,
            @NonNull IConnectionManagementServiceCallback callback) {
        boolean result;
        try {
            // Redirecting old API call into new API call.
            mInterface.requestUsbMode(
                    request,
                    new IUsbModeCallback.Stub() {
                        @Override
                        public void onFinish(@NonNull UsbModeResponse usbModeResponse)
                                throws RemoteException {
                            callback.onFinish(usbModeResponse.getStatus());
                        }
                    });
            result = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error requestUsbMode remote exception", e);
            result = false;
        }
        return result;
    }

    public boolean requestUsbMode(
            @Nullable UsbModeRequest request, @Nullable IUsbModeCallback callback) {
        boolean result;
        try {
            mInterface.requestUsbMode(request, callback);
            result = true;
        } catch (RemoteException e) {
            mLog.umle1(mCms2Owner + "error requestUsbMode remote exception", e);
            result = false;
        }
        return result;
    }

    /**
     * Requests to start wireless adapters.
     *
     * @param wifiModeInfo - Info which contains information which adapters should be enabled or
     *     disabled.
     * @param iWifiModeCallback - Notifies status of operation.
     */
    public boolean requestSwitchWifiAdapters(
            @NonNull WifiModeInfo wifiModeInfo, @Nullable IWifiModeCallback iWifiModeCallback) {
        boolean result = true;
        Objects.requireNonNull(wifiModeInfo);
        try {
            mInterface.requestSwitchWifiAdapters(wifiModeInfo, iWifiModeCallback);
        } catch (RemoteException e) {
            result = false;
        }

        return result;
    }

    /**
     * Disables OFF mode.<br>
     * Enables wireless according to the stored adapters states for OFF mode.<br>
     * Notifies adapters states and OFF mode state via callback.
     *
     * @return true if request passed to CMS via binder.
     */
    public boolean forceWirelessEnable(@Nullable IOffModeCallback cb) {
        boolean result;
        try {
            mInterface.forceWirelessEnable(cb);
            result = true;
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    /**
     * Enables OFF mode.<br>
     * Disables wireless according to the stored adapters states for OFF mode.<br>
     * Notifies adapters states and OFF mode state via callback. <br>
     * Note: in case if some adapter cannot be switched off then requested action will be rolled
     * back.
     *
     * @return true if request passed to CMS via binder.
     */
    public boolean forceWirelessDisable(@Nullable IOffModeCallback cb) {
        boolean result;
        try {
            mInterface.forceWirelessDisable(cb);
            result = true;
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    /** Returns current OFF mode state and states of wireless adapters. */
    @NonNull
    public OffModeResult getOffMode() {
        OffModeResult result;
        try {
            result = mInterface.getOffMode();
        } catch (RemoteException e) {
            result = new OffModeResult(OffModeResult.OFF_MODE_REJECTED);
        }
        return result;
    }

    /**
     * Returns power load on all USB ports. Returns Map<String, Float> where, key is a unique string
     * id for each USB port, value is power load In Watts.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Float> getUsbPowerLoadStatus() {
        Map<String, Float> result = Collections.emptyMap();
        try {
            result = mInterface.getUsbPowerLoadStatus();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /**
     * Returns usp port usage. Usage can be on of the {@link USBPortUsageEnum#DATA_TRANSFER}, {@link
     * USBPortUsageEnum#CHARGE_ONLY}, {@link USBPortUsageEnum#UNUSED}
     */
    @SuppressWarnings("unchecked")
    public Map<String, Integer> getUSBPortUsage() {
        Map<String, Integer> result = Collections.emptyMap();
        try {
            result = mInterface.getUSBPortUsage();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /** Request a scan for access points. */
    public boolean startScan() {
        boolean result = false;
        try {
            result = mInterface.startScan();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /** Return a list of all the networks configured for the current foreground user. */
    public List<WifiConfiguration> getConfiguredNetworks() {
        List<WifiConfiguration> result = Collections.emptyList();
        try {
            result = mInterface.getConfiguredNetworks();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /** Return the list of configured networks with real preSharedKey */
    public List<WifiConfiguration> getPrivilegedConfiguredNetworks() {
        List<WifiConfiguration> result = Collections.emptyList();
        try {
            result = mInterface.getPrivilegedConfiguredNetworks();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /** Return dynamic information about the current Wi-Fi connection, if any is active. */
    public WifiInfo getConnectionInfo() {
        WifiInfo result = null;
        try {
            result = mInterface.getConnectionInfo();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /** Return the results of the latest access point scan. */
    public List<ScanResult> getScanResults() {
        List<ScanResult> result = new ArrayList<>();
        try {
            result = mInterface.getScanResults();
        } catch (RemoteException e) {
            // logs are not available.
        }
        return result;
    }

    /**
     * Delete the network from the list of configured networks for the foreground user.
     *
     * @param netId is the network Id.
     * @param listener for callbacks on success or failure. Can be null.
     */
    public void forget(int netId, @Nullable IActionListener listener) {
        try {
            mInterface.forget(netId, listener);
        } catch (RemoteException e) {
            // logs are not available.
        }
    }
}
