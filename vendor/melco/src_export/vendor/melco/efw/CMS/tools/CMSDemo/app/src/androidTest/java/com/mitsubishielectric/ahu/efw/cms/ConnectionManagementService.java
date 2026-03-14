package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConnectionManagementService implements IConnectionManagementService {

    @Override
    public boolean setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType) {
        return false;
    }

    @Override
    public int setupWifiApWithMode(int band, String cap) {
        return 0;
    }

    @Override
    public int setupWifiAp(int band) {
        return 0;
    }

    @Override
    public void stopWifiAp() {
    }

    @Override
    public void resetWifiPasswordForProjection(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public void disconnectOtherBtDevices(String devices) {

    }

    @Override
    public void setCapability(int deviceId, String key) {

    }

    @Override
    public void changeCapability(int deviceInfoId, String setCap, String unsetCap) {

    }

    @Override
    public void unsetCapability(int deviceId, String key) {

    }

    @Override
    public void connectHfpDevice(String device) {

    }

    @Override
    public void setDeviceExtraData(int deviceId, String key, String value) {

    }

    @Override
    public void setProjectionChannelForDebug(
            int channel,
            IConnectionManagementServiceCallback callback
    ) {
        callback.onFinish(0);
    }

    @Override
    public boolean mergeDevices(String mac, int deviceId) {
        return false;
    }

    @Override
    public int getLastUsedDeviceId(String capability) {
        return 0;
    }

    @Override
    public List<Map<String, Object>> getUsbConnectedDevices() {
        Map<String, Object> firstUsbConnectedDevice = new HashMap<>();
        firstUsbConnectedDevice.put("name", "name");
        firstUsbConnectedDevice.put("vendorId", 0);
        firstUsbConnectedDevice.put("productId", 0);
        firstUsbConnectedDevice.put("class", 0);
        firstUsbConnectedDevice.put("subClass", 0);
        firstUsbConnectedDevice.put("protocol", 0);
        firstUsbConnectedDevice.put("manufacturerName", "manufacturerName");
        firstUsbConnectedDevice.put("productName", "productName");
        firstUsbConnectedDevice.put("version", "version");
        firstUsbConnectedDevice.put("serialNumber", "serialNumber");

        Map<String, Object> secondUsbConnectedDevice = new HashMap<>();
        secondUsbConnectedDevice.put("name", "name");
        secondUsbConnectedDevice.put("vendorId", 0);
        secondUsbConnectedDevice.put("productId", 0);
        secondUsbConnectedDevice.put("class", 0);
        secondUsbConnectedDevice.put("subClass", 0);
        secondUsbConnectedDevice.put("protocol", 0);
        secondUsbConnectedDevice.put("manufacturerName", "manufacturerName");
        secondUsbConnectedDevice.put("productName", "productName");
        secondUsbConnectedDevice.put("version", "version");
        secondUsbConnectedDevice.put("serialNumber", "serialNumber");

        List<Map<String, Object>> usbConnectedDevices = new ArrayList<>();
        usbConnectedDevices.add(firstUsbConnectedDevice);
        usbConnectedDevices.add(secondUsbConnectedDevice);

        return usbConnectedDevices;
    }

    @Override
    public String getLastActivedCapability(int deviceId) {
        return "lastActivedCapability";
    }

    @Override
    public int getSupportedWirelessModesList() {
        return 0;
    }

    @Override
    public void clearLastUsedDeviceId(String capability) {

    }

    @Override
    public void clearLastActivedCapability(int deviceId) {

    }

    @Override
    public int[] getSupportedWiFiChannels(int wifiMode, boolean isListFiltered) {
        return new int[]{1, 2};
    }

    @Override
    public boolean switchWifiMode(int mode, boolean auto) {
        return false;
    }

    @Override
    public boolean switchBtMode(int mode, boolean auto) {
        return false;
    }

    @Override
    public void setUsbGroupMode(int groupNum, int groupMode) {

    }

    @Override
    public int getUsbGroupMode(int group) {
        return 0;
    }

    @Override
    public String getApInterfaceName() {
        return "apInterfaceName";
    }

    @Override
    public int removeDevice(int deviceId) {
        return 0;
    }

    @Override
    public void unsetSwitchModeFlag(int deviceId) {

    }

    @Override
    public void setSwitchModeFlag(int deviceId) {

    }

    @Override
    public void turnOnWireless(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public void turnOffWireless(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public void turnOffBluetooth(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public void suspendWireless(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public void restoreWireless(IConnectionManagementServiceCallback callback) {
        callback.onFinish(0);
    }

    @Override
    public Map<String, Object> getUsbDeviceById(int devId) {
        Map<String, Object> usbDevice = new HashMap<>();
        usbDevice.put("name", "name");
        usbDevice.put("vendorId", 0);
        usbDevice.put("productId", 0);
        usbDevice.put("class", 0);
        usbDevice.put("subClass", 0);
        usbDevice.put("protocol", 0);
        usbDevice.put("manufacturerName", "manufacturerName");
        usbDevice.put("productName", "productName");
        usbDevice.put("version", "version");
        usbDevice.put("serialNumber", "serialNumber");

        return usbDevice;
    }

    @Override
    public Map<String, Object> getBluetoothOobInfo() {
        Map<String, Object> bluetoothOobInfo = new HashMap<>();
        bluetoothOobInfo.put("name", "name");
        bluetoothOobInfo.put("macAddress", "macAddress");
        bluetoothOobInfo.put("deviceClass", 0);

        return bluetoothOobInfo;
    }

    @Override
    public List<Map<String, Object>> getAvailableBluetoothDevices() {
        Map<String, Object> firstBluetoothDevice = new HashMap<>();
        Map<String, Object> firstDevice = new HashMap<>();
        firstDevice.put("mac", "mac");
        firstDevice.put("name", "name");
        firstBluetoothDevice.put("device", firstDevice);
        firstBluetoothDevice.put("hfpConnected", false);
        firstBluetoothDevice.put("a2dpConnected", false);
        firstBluetoothDevice.put("rfcommConnected", false);

        Map<String, Object> secondBluetoothDevice = new HashMap<>();
        Map<String, Object> secondDevice = new HashMap<>();
        secondDevice.put("mac", "mac");
        secondDevice.put("name", "name");
        secondBluetoothDevice.put("device", secondDevice);
        secondBluetoothDevice.put("hfpConnected", false);
        secondBluetoothDevice.put("a2dpConnected", false);
        secondBluetoothDevice.put("rfcommConnected", false);

        List<Map<String, Object>> btHfpDevices = new ArrayList<>();
        btHfpDevices.add(firstBluetoothDevice);
        btHfpDevices.add(secondBluetoothDevice);

        return btHfpDevices;
    }

    @Override
    public List<Map<String, Object>> getDevices() {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("capability_1");
        capabilities.add("capability_2");

        Map<String, Integer> capState = new HashMap<>();
        capState.put("1", 1);
        capState.put("2", 2);

        Map<String, String> extraData = new HashMap<>();
        extraData.put("1", "1");
        extraData.put("2", "2");

        List<String> connected = new ArrayList<>();
        connected.add("device_1");
        connected.add("device_2");

        Map<String, Object> firstDevice = new HashMap<>();
        firstDevice.put("deviceId", 0);
        firstDevice.put("deviceType", 0);
        firstDevice.put("deviceName", "deviceName");
        firstDevice.put("currentState", "currentState");
        firstDevice.put("capabilities", capabilities);
        firstDevice.put("capState", capState);
        firstDevice.put("extraData", extraData);
        firstDevice.put("connected", connected);

        List<String> secondCapabilities = new ArrayList<>();
        secondCapabilities.add("capability_1");
        secondCapabilities.add("capability_2");

        Map<String, Integer> secondCapState = new HashMap<>();
        secondCapState.put("1", 1);
        secondCapState.put("2", 2);

        Map<String, String> secondExtraData = new HashMap<>();
        secondExtraData.put("1", "1");
        secondExtraData.put("2", "2");

        List<String> secondConnected = new ArrayList<>();
        secondConnected.add("device_1");
        secondConnected.add("device_2");

        Map<String, Object> secondDevice = new HashMap<>();
        secondDevice.put("deviceId", 0);
        secondDevice.put("deviceType", 0);
        secondDevice.put("deviceName", "deviceName");
        secondDevice.put("currentState", "currentState");
        secondDevice.put("capabilities", secondCapabilities);
        secondDevice.put("capState", secondCapState);
        secondDevice.put("extraData", secondExtraData);
        secondDevice.put("connected", secondConnected);

        List<Map<String, Object>> devices = new ArrayList<>();
        devices.add(firstDevice);
        devices.add(secondDevice);

        return devices;
    }

    @Override
    public List<Map<String, Object>> getPairedAndConnectedBtDevices() {
        Map<String, Object> firstBtHfpDevice = new HashMap<>();
        firstBtHfpDevice.put("deviceMac", "mac");
        firstBtHfpDevice.put("deviceName", "name");
        firstBtHfpDevice.put("hfpConnected", false);
        firstBtHfpDevice.put("a2dpConnected", false);
        firstBtHfpDevice.put("rfcommConnected", false);

        Map<String, Object> secondBtHfpDevice = new HashMap<>();
        secondBtHfpDevice.put("deviceMac", "mac");
        secondBtHfpDevice.put("deviceName", "name");
        secondBtHfpDevice.put("hfpConnected", false);
        secondBtHfpDevice.put("a2dpConnected", false);
        secondBtHfpDevice.put("rfcommConnected", false);

        List<Map<String, Object>> btHfpDevices = new ArrayList<>();
        btHfpDevices.add(firstBtHfpDevice);
        btHfpDevices.add(secondBtHfpDevice);

        return btHfpDevices;
    }

    @Override
    public Map<String, Object> getDeviceInformation(int deviceId) {
        List<String> capabilities = new ArrayList<>();
        capabilities.add("capability_1");
        capabilities.add("capability_2");

        Map<String, Integer> capState = new LinkedHashMap<>();
        capState.put("1", 1);
        capState.put("2", 2);

        Map<String, String> extraData = new LinkedHashMap<>();
        extraData.put("1", "1");
        extraData.put("2", "2");

        List<String> connected = new ArrayList<>();
        connected.add("device_1");
        connected.add("device_2");

        Map<String, Object> deviceInformation = new HashMap<>();
        deviceInformation.put("deviceId", 0);
        deviceInformation.put("deviceType", 0);
        deviceInformation.put("deviceName", "deviceName");
        deviceInformation.put("currentState", "currentState");
        deviceInformation.put("capabilities", capabilities);
        deviceInformation.put("capState", capState);
        deviceInformation.put("extraData", extraData);
        deviceInformation.put("connected", connected);

        return deviceInformation;
    }

    @Override
    public List<Map<String, Object>> getMediaHubDescriptors() {
        Map<String, Object> firstDescriptor = new HashMap<>();
        firstDescriptor.put("pathEntryMatcher", "pathEntryMatcher");
        firstDescriptor.put("usb", 0);
        firstDescriptor.put("location", "location");
        firstDescriptor.put("groupMode", 0);
        firstDescriptor.put("vid", 0);
        firstDescriptor.put("pid", 0);
        firstDescriptor.put("port", 0);

        Map<String, Object> secondDescriptor = new HashMap<>();
        secondDescriptor.put("pathEntryMatcher", "pathEntryMatcher");
        secondDescriptor.put("usb", 0);
        secondDescriptor.put("location", "location");
        secondDescriptor.put("groupMode", 0);
        secondDescriptor.put("vid", 0);
        secondDescriptor.put("pid", 0);
        secondDescriptor.put("port", 0);

        List<Map<String, Object>> descriptors = new ArrayList<>();
        descriptors.add(firstDescriptor);
        descriptors.add(secondDescriptor);

        return descriptors;
    }

    @Override
    public Map<String, Object> addBtDevice(String name, String mac) {
        Map<String, Object> addBtDeviceResult = new HashMap<>();
        addBtDeviceResult.put("deviceId", 0);
        addBtDeviceResult.put("result", 0);

        return addBtDeviceResult;
    }

    @Override
    public Map<String, Object> getWirelessMode() {
        Map<String, Object> mode = new HashMap<>();
        mode.put("enabled", 0);
        mode.put("permissions", 0);
        return mode;
    }

    @Override
    public Map<String, Object> getMediaHubInformation() {
        Map<String, Object> mediaHubInfo = new HashMap<>();
        List<Object> groups = new ArrayList<>();

        Map<String, Object> firstGroup = new HashMap<>();
        List<Object> ports = new ArrayList<>();
        Map<String, Object> port = new HashMap<>();
        port.put("portNumber", 0);
        port.put("actual", false);
        port.put("expected", false);
        port.put("location", "location");
        ports.add(port);
        ports.add(port);

        firstGroup.put("groupNumber", 0);
        firstGroup.put("ports", ports);
        groups.add(firstGroup);

        Map<String, Object> secondGroup = new HashMap<>();
        secondGroup.put("groupNumber", 0);
        secondGroup.put("ports", ports);
        groups.add(secondGroup);

        mediaHubInfo.put("vendorId", 0);
        mediaHubInfo.put("productId", 0);
        mediaHubInfo.put("expVendorId", 0);
        mediaHubInfo.put("expProductId", 0);
        mediaHubInfo.put("groups", groups);

        return mediaHubInfo;
    }

    @Override
    public List<Map<String, Object>> getDevicesByQuery(DeviceQuery deviceQuery) {
        List<Map<String, Object>> deviceInformationList = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            List<String> capabilities = new ArrayList<>();
            capabilities.add("capability_1");
            capabilities.add("capability_2");

            Map<String, Integer> capState = new LinkedHashMap<>();
            capState.put("1", 1);
            capState.put("2", 2);

            Map<String, String> extraData = new LinkedHashMap<>();
            extraData.put("1", "1");
            extraData.put("2", "2");

            List<String> connected = new ArrayList<>();
            connected.add("device_1");
            connected.add("device_2");

            Map<String, Object> deviceInformation = new HashMap<>();
            deviceInformation.put("deviceId", 0);
            deviceInformation.put("deviceType", 0);
            deviceInformation.put("deviceName", "deviceName");
            deviceInformation.put("currentState", "currentState");
            deviceInformation.put("capabilities", capabilities);
            deviceInformation.put("capState", capState);
            deviceInformation.put("extraData", extraData);
            deviceInformation.put("connected", connected);

            deviceInformationList.add(deviceInformation);
        }

        return deviceInformationList;
    }

    @Override
    public void disconnectBtDevicesByQuery(DeviceQuery deviceQuery, int profile) {

    }
}
