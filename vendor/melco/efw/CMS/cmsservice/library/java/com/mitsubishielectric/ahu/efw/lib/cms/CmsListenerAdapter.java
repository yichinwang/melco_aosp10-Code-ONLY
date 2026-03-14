/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.cms;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.RemoteException;
import android.support.annotation.NonNull;

/**
 * Adapter for ConnectionManagementService listener interface. ConnectionManagementService notifies
 * via this interface about system events and devices' statuses.
 */
public abstract class CmsListenerAdapter extends IConnectionManagementServiceListener.Stub {

    /** @see IConnectionManagementServiceListener#onUsbDeviceAttach(int, UsbDevice, boolean, int) */
    @Override
    public void onUsbDeviceAttach(
            int id, @NonNull UsbDevice usbDevice, boolean roleSwitch, int port)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#onUsbDeviceDetach(int, UsbDevice, boolean, int) */
    @Override
    public void onUsbDeviceDetach(
            int id, @NonNull UsbDevice usbDevice, boolean roleSwitch, int port)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#onBluetoothDeviceAttach(int, BluetoothDevice) */
    @Override
    public void onBluetoothDeviceAttach(int id, @NonNull BluetoothDevice bluetoothDevice)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#onBluetoothDeviceDetach(int, BluetoothDevice) */
    @Override
    public void onBluetoothDeviceDetach(int id, @NonNull BluetoothDevice bluetoothDevice)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyWifiApInfo(WifiConfiguration, int) */
    @Override
    public void notifyWifiApInfo(@NonNull WifiConfiguration wifiConfiguration, int status)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyWifiConnectStatus(String, int) */
    @Override
    @Deprecated
    public void notifyWifiConnectStatus(@NonNull String mac, int status) throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyWifiApClientConnected(String, String) */
    @Override
    public void notifyWifiApClientConnected(@NonNull String mac, @NonNull String txMac)
            throws RemoteException {}

    /**
     * @see IConnectionManagementServiceListener#notifyWifiApClientDisconnected(String, String, int)
     */
    @Override
    public void notifyWifiApClientDisconnected(
            @NonNull String mac, @NonNull String txMac, int reason) throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyOtherBtDevicesStatus(String) */
    @Override
    public void notifyOtherBtDevicesStatus(@NonNull String devices) throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyBtDeviceDeleted(BluetoothDevice) */
    @Override
    public void notifyBtDeviceDeleted(@NonNull BluetoothDevice bluetoothDevice)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyBtVisibleStatus(int) */
    @Override
    public void notifyBtVisibleStatus(int status) throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyBluetoothPairingRequest(String, String) */
    @Override
    public void notifyBluetoothPairingRequest(@NonNull String mac, @NonNull String passKey)
            throws RemoteException {}

    /**
     * @see
     *     IConnectionManagementServiceListener#notifyAboutSuccessfulBluetoothPairingRequest(String)
     */
    @Override
    public void notifyAboutSuccessfulBluetoothPairingRequest(@NonNull String mac)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyBluetoothHfpConnected(BluetoothDevice) */
    @Override
    public void notifyBluetoothHfpConnected(@NonNull BluetoothDevice bluetoothDevice)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyDiscoveryFinished() */
    @Override
    public void notifyDiscoveryFinished() throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyBtDisconnected(BluetoothDevice, int) */
    @Override
    public void notifyBtDisconnected(@NonNull BluetoothDevice bluetoothDevice, int i)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyOobPairComplete(BluetoothDevice, int) */
    @Override
    public void notifyOobPairComplete(@NonNull BluetoothDevice bluetoothDevice, int i)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyOtherBtDevicesDisconnected() */
    @Override
    public void notifyOtherBtDevicesDisconnected() throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyProjectionDone() */
    @Override
    public void notifyProjectionDone() throws RemoteException {}

    /** @see IConnectionManagementServiceListener#changedDeviceList(DeviceEvent) */
    @Override
    public void changedDeviceList(@NonNull DeviceEvent deviceEvent) throws RemoteException {}

    /**
     * @see IConnectionManagementServiceListener#changedDeviceStatus(int, int, DeviceInformation)
     */
    @Override
    public void changedDeviceStatus(
            int id, int status, @NonNull DeviceInformation deviceInformation)
            throws RemoteException {}

    /** @see IConnectionManagementServiceListener#notifyActFail(int) */
    @Override
    public void notifyActFail(int id) throws RemoteException {}

    /**
     * @see IConnectionManagementServiceListener#requestCapabilitiesUpdate(int,
     *     IConnectionManagementServiceCallback)
     */
    @Override
    public void requestCapabilitiesUpdate(int id, @NonNull IConnectionManagementServiceCallback cb)
            throws RemoteException {
        cb.onFinish(Constants.SUCCESS_STATUS);
    }

    /** @see IConnectionManagementServiceListener#notifyRequestCapabilitiesUpdateDone(int, int) */
    @Override
    public void notifyRequestCapabilitiesUpdateDone(int id, int status) throws RemoteException {}
}
