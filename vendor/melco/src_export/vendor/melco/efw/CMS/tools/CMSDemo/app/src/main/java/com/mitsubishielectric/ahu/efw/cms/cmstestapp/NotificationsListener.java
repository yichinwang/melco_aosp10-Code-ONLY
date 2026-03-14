/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmstestapp;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

class NotificationsListener {
    public static final String DEVICE = " device=";
    public static final String STATUS = " status=";
    public static final String MAC = " mac=";
    private final LinkedList<String> mNotifications = new LinkedList<>();

    public CmsListenerAdapter asCmsListener() {
        return new InternalBinder();
    }

    @NonNull
    public List<String> getNotifications() {
        return mNotifications;
    }

    public void onUsbDeviceAttach(int id, Map<String, String> usbDevice, boolean roleSwitch,
                                  int port) {
        String notification = getCurrentTimeString() + " "
                + " onUsbDeviceAttach: "
                + " id=" + id
                + " USB device=" + usbDevice
                + " roleSwitch=" + roleSwitch
                + " port=" + port;
        mNotifications.addFirst(notification);
    }

    public void onUsbDeviceDetach(
            int id,
            Map<String, String> usbDevice,
            boolean roleSwitch,
            int port) {
        String notification = getCurrentTimeString() + " "
                + " onUsbDeviceDetach:"
                + " id=" + id
                + DEVICE + usbDevice
                + " roleSwitch=" + roleSwitch
                + " port=" + port;
        mNotifications.addFirst(notification);
    }

    public void onBluetoothDeviceAttach(int id, Map<String, String> device) {
        String notification = getCurrentTimeString() + " "
                + " onBluetoothDeviceAttach:"
                + " id=" + id
                + DEVICE + device;
        mNotifications.addFirst(notification);
    }

    public void onBluetoothDeviceDetach(int id, Map<String, String> device) {
        String notification = getCurrentTimeString()
                + " onBluetoothDeviceDetach:"
                + " id=" + id
                + DEVICE + device;
        mNotifications.addFirst(notification);
    }

    public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int status) {
        String notification = getCurrentTimeString()
                + " notifyWifiApInfo:"
                + " config=" + wifiConfiguration
                + STATUS + status;
        mNotifications.addFirst(notification);
    }

    public void notifyWifiApClientConnected(String mac, String txMac) {
        String notification = getCurrentTimeString()
                + " notifyWifiApClientConnected:"
                + " mac=" + mac
                + " txMac=" + txMac;
        mNotifications.addFirst(notification);
    }

    public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) {
        String notification = getCurrentTimeString()
                + " notifyWifiApClientDisconnected:"
                + " mac=" + mac
                + " txMac=" + txMac
                + " reason=" + reason;
        mNotifications.addFirst(notification);
    }

    public void notifyOtherBtDevicesStatus(String devices) {
        String notification = getCurrentTimeString()
                + " notifyOtherBtDevicesStatus:"
                + " devices=" + devices;
        mNotifications.addFirst(notification);
    }


    public void notifyBtDeviceDeleted(Map<String, String> device) {
        String notification = getCurrentTimeString()
                + " notifyBtDeviceDeleted:"
                + DEVICE + device;
        mNotifications.addFirst(notification);
    }

    public void notifyBtVisibleStatus(int status) {
        String notification = getCurrentTimeString()
                + " notifyBtVisibleStatus:"
                + STATUS + status;
        mNotifications.addFirst(notification);
    }

    public void notifyBluetoothPairingRequest(String mac, String passKey) {
        String notification = getCurrentTimeString()
                + " notifyBluetoothPairingRequest:"
                + MAC + mac
                + " passKey=" + passKey;
        mNotifications.addFirst(notification);
    }

    public void notifyAboutSuccessfulBluetoothPairingRequest(String mac) {
        String notification = getCurrentTimeString()
                + " notifyAboutSuccessfulBluetoothPairingRequest:"
                + MAC + mac;
        mNotifications.addFirst(notification);
    }

    public void notifyBluetoothHfpConnected(Map<String, String> device) {
        String notification = getCurrentTimeString()
                + " notifyBluetoothHfpConnected:"
                + DEVICE + device;
        mNotifications.addFirst(notification);
    }

    public void notifyDiscoveryFinished() {
        String notification = getCurrentTimeString()
                + " notifyDiscoveryFinished:";
        mNotifications.addFirst(notification);
    }

    public void notifyBtDisconnected(Map<String, String> device, int i) {
        String notification = getCurrentTimeString()
                + " notifyBtDisconnected:"
                + DEVICE + device
                + " i=" + i;
        mNotifications.addFirst(notification);
    }

    public void notifyOobPairComplete(Map<String, String> device, int i) {
        String notification = getCurrentTimeString()
                + " notifyOobPairComplete:"
                + DEVICE + device
                + " i=" + i;
        mNotifications.addFirst(notification);
    }

    public void notifyOtherBtDevicesDisconnected() {
        String notification = getCurrentTimeString()
                + " notifyOtherBtDevicesDisconnected:";
        mNotifications.addFirst(notification);
    }

    public void notifyProjectionDone() {
        String notification = getCurrentTimeString()
                + " notifyProjectionDone:";
        mNotifications.addFirst(notification);
    }

    public void changedDeviceList(DeviceEvent deviceEvent) {
        String notification = getCurrentTimeString()
                + " changedDeviceList:"
                + " deviceEvent=" + deviceEvent;
        mNotifications.addFirst(notification);
    }

    public void changedDeviceStatus(int id, int status, DeviceInformation deviceInformation) {
        String notification = getCurrentTimeString()
                + " changedDeviceStatus:"
                + " id=" + id
                + STATUS + status
                + " deviceInformation=" + deviceInformation;
        mNotifications.addFirst(notification);
    }

    public void notifyActFail(int id) {
        String notification = getCurrentTimeString()
                + " notifyActFail:"
                + " id=" + id;
        mNotifications.addFirst(notification);
    }

    public void notifyRequestCapabilitiesUpdateDone(int id, int status) {
        String notification = getCurrentTimeString()
                + " notifyActFail:"
                + " id=" + id
                + STATUS + status;
        mNotifications.addFirst(notification);
    }

    private String getCurrentTimeString() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();
        return dtf.format(now);
    }

    private class InternalBinder extends CmsListenerAdapter {
        @Override
        public void onUsbDeviceAttach(int id, UsbDevice usbDevice, boolean roleSwitch, int port) {
            NotificationsListener.this.onUsbDeviceAttach(id, getMapFromUsbDevice(usbDevice),
                    roleSwitch, port);
        }

        @Override
        public void onUsbDeviceDetach(int id, UsbDevice usbDevice, boolean roleSwitch, int port) {
            NotificationsListener.this.onUsbDeviceDetach(id, getMapFromUsbDevice(usbDevice),
                    roleSwitch, port);
        }

        @Override
        public void onBluetoothDeviceAttach(int id, BluetoothDevice device) {
            NotificationsListener.this.onBluetoothDeviceAttach(id, getMapFromBtDevice(device));
        }

        @Override
        public void onBluetoothDeviceDetach(int id, BluetoothDevice device) {
            NotificationsListener.this.onBluetoothDeviceDetach(id, getMapFromBtDevice(device));
        }

        @Override
        public void notifyWifiApInfo(WifiConfiguration wifiConfiguration, int status) {
            NotificationsListener.this.notifyWifiApInfo(wifiConfiguration, status);
        }

        @Override
        public void notifyWifiApClientConnected(String mac, String txMac) {
            NotificationsListener.this.notifyWifiApClientConnected(mac, txMac);
        }

        @Override
        public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) {
            NotificationsListener.this.notifyWifiApClientDisconnected(mac, txMac, reason);
        }

        @Override
        public void notifyOtherBtDevicesStatus(String devices) {
            NotificationsListener.this.notifyOtherBtDevicesStatus(devices);
        }

        @Override
        public void notifyBtDeviceDeleted(BluetoothDevice bluetoothDevice) {
            NotificationsListener.this.notifyBtDeviceDeleted(getMapFromBtDevice(bluetoothDevice));
        }

        @Override
        public void notifyBtVisibleStatus(int status) {
            NotificationsListener.this.notifyBtVisibleStatus(status);
        }

        @Override
        public void notifyBluetoothPairingRequest(String mac, String passKey) {
            NotificationsListener.this.notifyBluetoothPairingRequest(mac, passKey);
        }

        @Override
        public void notifyAboutSuccessfulBluetoothPairingRequest(String mac) {
            NotificationsListener.this.notifyAboutSuccessfulBluetoothPairingRequest(mac);
        }

        @Override
        public void notifyBluetoothHfpConnected(BluetoothDevice bluetoothDevice) {
            NotificationsListener
                    .this.notifyBluetoothHfpConnected(getMapFromBtDevice(bluetoothDevice));
        }

        @Override
        public void notifyDiscoveryFinished() {
            NotificationsListener.this.notifyDiscoveryFinished();
        }

        @Override
        public void notifyBtDisconnected(BluetoothDevice bluetoothDevice, int i) {
            NotificationsListener.this.notifyBtDisconnected(getMapFromBtDevice(bluetoothDevice), i);
        }

        @Override
        public void notifyOobPairComplete(BluetoothDevice bluetoothDevice, int i) {
            NotificationsListener.this.notifyOobPairComplete(getMapFromBtDevice(bluetoothDevice),
                    i);
        }

        @Override
        public void notifyOtherBtDevicesDisconnected() {
            NotificationsListener.this.notifyOtherBtDevicesDisconnected();
        }

        @Override
        public void notifyProjectionDone() {
            NotificationsListener.this.notifyProjectionDone();
        }

        @Override
        public void changedDeviceList(DeviceEvent deviceEvent) {
            NotificationsListener.this.changedDeviceList(deviceEvent);
        }

        @Override
        public void changedDeviceStatus(int id, int status, DeviceInformation deviceInformation) {
            NotificationsListener.this.changedDeviceStatus(id, status, deviceInformation);
        }

        @Override
        public void notifyActFail(int id) {
            NotificationsListener.this.notifyActFail(id);
        }

        @Override
        public void notifyRequestCapabilitiesUpdateDone(int id, int status) {
            NotificationsListener.this.notifyRequestCapabilitiesUpdateDone(id, status);
        }

        private Map<String, String> getMapFromBtDevice(BluetoothDevice device) {
            Map<String, String> result = new HashMap<>();
            result.put("mac", device.getAddress());
            result.put("name", device.getName());
            return result;
        }

        private Map<String, String> getMapFromUsbDevice(UsbDevice device) {
            Map<String, String> result = new HashMap<>();
            result.put("name", device.getDeviceName());
            result.put("serialNumber", device.getSerialNumber());
            result.put("VID", "0x" + Integer.toHexString(device.getVendorId()));
            result.put("PID", "0x" + Integer.toHexString(device.getProductId()));
            return result;
        }
    }
}
