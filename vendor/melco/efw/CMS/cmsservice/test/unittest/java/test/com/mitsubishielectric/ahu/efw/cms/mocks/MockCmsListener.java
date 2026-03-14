/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.IBinder;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MockCmsListener implements IConnectionManagementServiceListener {

    private CallBackStorage mStorage;
    public MockCmsListener(CallBackStorage storage) {
        mStorage = storage;
    }

    @Override
    public void onUsbDeviceAttach(int i, UsbDevice usbDevice, boolean b, int portNum) {

    }

    @Override
    public void onUsbDeviceDetach(int i, UsbDevice usbDevice, boolean b, int portNum) {

    }

    @Override
    public void onBluetoothDeviceAttach(int i, BluetoothDevice bluetoothDevice) {
        mStorage.add("onBluetoothDeviceAttach", getParams(i, bluetoothDevice));
    }

    @Override
    public void onBluetoothDeviceDetach(int i, BluetoothDevice bluetoothDevice) {
        mStorage.add("onBluetoothDeviceDetach", getParams(i, bluetoothDevice));
    }

    @Override
    public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int i) {
        mStorage.add("notifyWifiApInfo", getParams(wifiConfiguration, i));
    }

    @Override
    @Deprecated
    public void notifyWifiConnectStatus(String s, int i) {
        mStorage.add("notifyWifiConnectStatus", getParams(s, i));
    }

    @Override
    public void notifyWifiApClientConnected(String mac, String txMac) {
        mStorage.add("notifyWifiApClientConnected", getParams(mac, txMac));
    }

    @Override
    public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) {
        mStorage.add("notifyWifiApClientDisconnected", getParams(mac, txMac, reason));
    }

    @Override
    public void notifyOtherBtDevicesStatus(String s) {
        mStorage.add("notifyOtherBtDevicesStatus", getParams(s));
    }

    @Override
    public void notifyBtDeviceDeleted(BluetoothDevice bluetoothDevice) {
        mStorage.add("notifyBtDeviceDeleted", getParams(bluetoothDevice));
    }

    @Override
    public void notifyBtVisibleStatus(int i) {
        mStorage.add("notifyBtVisibleStatus", getParams(i));
    }

    @Override
    public void notifyBluetoothPairingRequest(String s, String s1) {
        mStorage.add("notifyBluetoothPairingRequest", getParams(s, s1));
    }

    @Override
    public void notifyAboutSuccessfulBluetoothPairingRequest(String s) {
        mStorage.add("notifyAboutSuccessfulBluetoothPairingRequest", getParams(s));
    }

    @Override
    public void notifyBluetoothHfpConnected(BluetoothDevice bluetoothDevice) {
        mStorage.add("notifyBluetoothHfpConnected", getParams(bluetoothDevice));
    }

    @Override
    public void notifyDiscoveryFinished() {
        mStorage.add("notifyDiscoveryFinished", Collections.emptyList());
    }

    @Override
    public void notifyBtDisconnected(BluetoothDevice bluetoothDevice, int i) {
        mStorage.add("notifyBtDisconnected", getParams(bluetoothDevice, i));
    }

    @Override
    public void notifyOobPairComplete(BluetoothDevice bluetoothDevice, int i) {
        mStorage.add("notifyOobPairComplete", getParams(bluetoothDevice, i));
    }

    @Override
    public void notifyOtherBtDevicesDisconnected() {
        mStorage.add("notifyOtherBtDevicesDisconnected", Collections.emptyList());
    }

    @Override
    public void notifyProjectionDone() {
        mStorage.add("notifyProjectionDone", Collections.emptyList());
    }

    @Override
    public void changedDeviceList(DeviceEvent de) {
        mStorage.add("changedDeviceList", getParams(de));
    }

    @Override
    public void changedDeviceStatus(int i, int i1, DeviceInformation di) {
        mStorage.add("changedDeviceStatus", getParams(i, i1));
    }

    @Override
    public void notifyActFail(int i) {
        mStorage.add("notifyActFail", getParams(i));
    }

    @Override
    public void requestCapabilitiesUpdate(int i,
            IConnectionManagementServiceCallback iConnectionManagementServiceCallback) {
        try {
            iConnectionManagementServiceCallback.onFinish(i);
        } catch (RemoteException re) {
            re.printStackTrace();
        }
        mStorage.add("requestCapabilitiesUpdate", getParams(i, iConnectionManagementServiceCallback));
    }

    @Override
    public void notifyRequestCapabilitiesUpdateDone(int i, int i1) {
        mStorage.add("notifyRequestCapabilitiesUpdateDone", getParams(i, i1));
    }

    public CallBackStorage getStorage() {
        return mStorage;
    }

    @Override
    public IBinder asBinder() {
        return null;
    }

    private List<Object> getParams(Object... objects) {
        return new ArrayList<>(Arrays.asList(objects));
    }
}
