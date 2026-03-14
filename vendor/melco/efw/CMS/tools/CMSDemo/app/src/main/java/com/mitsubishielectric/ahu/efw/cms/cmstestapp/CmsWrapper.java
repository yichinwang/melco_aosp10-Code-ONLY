package com.mitsubishielectric.ahu.efw.cms.cmstestapp;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.BtHfpDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CmsWrapper implements IConnectionManagementService {
    @NonNull
    private ConnectionManagementServiceManager getCms() {
        return ConnectionManagementServiceManager.getInstance();
    }

    @Override
    public boolean setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType) {
        return getCms().setBluetoothOobInfo(name, linkKey, mac, linkKeyType);
    }

    @Override
    public int setupWifiApWithMode(int band, String cap) {
        return getCms().setupWifiApWithMode(band, cap);
    }

    @Override
    public int setupWifiAp(int band) {
        return getCms().setupWifiAp(band);
    }

    @Override
    public void stopWifiAp() {
        getCms().stopWifiAp();
    }

    @Override
    public void resetWifiPasswordForProjection(IConnectionManagementServiceCallback callback) {
        getCms().resetWifiPasswordForProjection(makeCallback(callback));
    }

    @Override
    public void disconnectOtherBtDevices(String devices) {
        getCms().disconnectOtherBtDevices(devices);
    }

    @Override
    public void setCapability(int deviceId, String key) {
        getCms().setCapability(deviceId, key);
    }

    @Override
    public void changeCapability(int deviceInfoId, String setCap, String unsetCap) {
        getCms().changeCapability(deviceInfoId, setCap, unsetCap);
    }

    @Override
    public void unsetCapability(int deviceId, String key) {
        getCms().unsetCapability(deviceId, key);
    }

    @Override
    public void connectHfpDevice(String device) {
        getCms().connectHfpDevice(device);
    }

    @Override
    public void setDeviceExtraData(int deviceId, String key, String value) {
        getCms().setDeviceExtraData(deviceId, key, value);
    }

    @Override
    public void setProjectionChannelForDebug(int channel,
            IConnectionManagementServiceCallback callback) {
        getCms().setProjectionChannelForDebug(channel, makeCallback(callback));
    }

    @Override
    public boolean mergeDevices(String mac, int deviceId) {
        return getCms().mergeDevices(mac, deviceId);
    }

    @Override
    public int getLastUsedDeviceId(String capability) {
        return getCms().getLastUsedDeviceId(capability);
    }

    @Override
    public List<Map<String, Object>> getUsbConnectedDevices() {
        List<UsbDevice> devices = getCms().getUsbConnectedDevices();
        List<Map<String, Object>> result = new ArrayList<>();
        devices.forEach(i -> result.add(getMapFromUsbDevice(i)));
        return result;
    }

    @Override
    public String getLastActivedCapability(int deviceId) {
        return getCms().getLastActivedCapability(deviceId);
    }

    @Override
    public int getSupportedWirelessModesList() {
        return getCms().getSupportedWirelessModesList();
    }

    @Override
    public void clearLastUsedDeviceId(String capability) {
        getCms().clearLastUsedDeviceId(capability);
    }

    @Override
    public void clearLastActivedCapability(int deviceId) {
        getCms().getLastActivedCapability(deviceId);
    }

    @Override
    public int[] getSupportedWiFiChannels(int wifiMode, boolean isListFiltered) {
        return getCms().getSupportedWiFiChannels(wifiMode, isListFiltered);
    }

    @Override
    public boolean switchWifiMode(int mode, boolean auto) {
        return getCms().switchWifiMode(mode, auto);
    }

    @Override
    public boolean switchBtMode(int mode, boolean auto) {
        return getCms().switchBtMode(mode, auto);
    }

    @Override
    public void setUsbGroupMode(int groupNum, int groupMode) {
        getCms().setUsbGroupMode(groupNum, groupMode);
    }

    @Override
    public int getUsbGroupMode(int group) {
        return getCms().getUsbGroupMode(group);
    }

    @Override
    public String getApInterfaceName() {
        return getCms().getApInterfaceName();
    }

    @Override
    public int removeDevice(int deviceId) {
        return getCms().remove(deviceId);
    }

    @Override
    public void unsetSwitchModeFlag(int deviceId) {
        getCms().unsetSwitchModeFlag(deviceId);
    }

    @Override
    public void setSwitchModeFlag(int deviceId) {
        getCms().setSwitchModeFlag(deviceId);
    }

    @Override
    public void turnOnWireless(IConnectionManagementServiceCallback callback) {
        getCms().turnOnWireless(makeCallback(callback));
    }

    @Override
    public void turnOffWireless(IConnectionManagementServiceCallback callback) {
        getCms().turnOffWireless(makeCallback(callback));
    }

    @Override
    public void turnOffBluetooth(IConnectionManagementServiceCallback callback) {
        getCms().turnOffBluetooth(makeCallback(callback));
    }

    @Override
    public void suspendWireless(IConnectionManagementServiceCallback callback) {
        getCms().suspendWireless(makeCallback(callback));
    }

    @Override
    public void restoreWireless(IConnectionManagementServiceCallback callback) {
        getCms().restoreWireless(makeCallback(callback));
    }

    @Override
    public Map<String, Object> getUsbDeviceById(int devId) {
        UsbDevice device = getCms().getUsbDeviceById(devId);
        return getMapFromUsbDevice(device);
    }

    @Override
    public Map<String, Object> getBluetoothOobInfo() {
        BluetoothOobInfo info = getCms().getBluetoothOobInfo();
        Map<String, Object> result = new HashMap<>();
        result.put("name", info.getName());
        result.put("macAddress", info.getMacAddress());
        result.put("deviceClass", info.getDeviceClass());
        return result;
    }

    @Override
    public List<Map<String, Object>> getAvailableBluetoothDevices() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<BtHfpDevice> devices = getCms().getAvailableBluetoothDevices();
        devices.forEach(d -> {
            Map<String, Object> bluetoothDevice = new HashMap<>();
            Map<String, Object> device = new HashMap<>();
            device.put("mac", d.getBluetoothDevice().getAddress());
            device.put("name", d.getBluetoothDevice().getName());
            bluetoothDevice.put("device", device);
            bluetoothDevice.put("hfpConnected", d.isHfpConnected());
            bluetoothDevice.put("a2dpConnected", d.isA2dpConnected());
            bluetoothDevice.put("rfcommConnected", d.isRfcommConnected());
            result.add(bluetoothDevice);
        });
        return result;
    }

    @Override
    public List<Map<String, Object>> getDevices() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<DeviceInformation> devices = getCms().getDevices();
        devices.forEach(i -> result.add(getMapFromDeviceInformation(i)));
        return result;
    }

    @Override
    public List<Map<String, Object>> getPairedAndConnectedBtDevices() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<BtHfpDevice> devices = getCms().getPairedAndConnectedBtDevices();
        devices.forEach(i -> {
            Map<String, Object> device = new HashMap<>();
            device.put("deviceMac", i.getBluetoothDevice().getAddress());
            device.put("deviceName", i.getBluetoothDevice().getName());
            device.put("hfpConnected", i.isHfpConnected());
            device.put("a2dpConnected", i.isA2dpConnected());
            device.put("rfcommConnected", i.isRfcommConnected());
            result.add(device);
        });
        return result;
    }

    @Override
    public Map<String, Object> getDeviceInformation(int deviceId) {
        Map<String, Object> result = new HashMap<>();
        DeviceInformation device = getCms().getDeviceInformation(deviceId);
        if (device != null) {
            result = getMapFromDeviceInformation(device);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getMediaHubDescriptors() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<MediaHubDescriptor> descriptors = getCms().getMediaHubDescriptors();
        descriptors.forEach(i -> {
            Map<String, Object> descriptor = new HashMap<>();
            descriptor.put("pathEntryMatcher", i.getPathEntryMatcher());
            descriptor.put("usb", i.getUsb());
            descriptor.put("location", i.getLocation());
            descriptor.put("groupMode", i.getGroupMode());
            descriptor.put("vid", i.getVid());
            descriptor.put("pid", i.getPid());
            descriptor.put("port", i.getPort());
            result.add(descriptor);
        });
        return result;
    }

    @Override
    public Map<String, Object> addBtDevice(String name, String mac) {
        AddBtDeviceResult addResult = getCms().addBtDevice(name, mac);
        Map<String, Object> result = new HashMap<>();
        result.put("deviceId", addResult.getDeviceId());
        result.put("result", addResult.getResult());
        return result;
    }

    @Override
    public Map<String, Object> getWirelessMode() {
        Map<String, Object> result = new HashMap<>();
        WirelessModeInfo info = getCms().getWirelessMode();
        result.put("enabled", info.getEnabled());
        result.put("permissions", info.getPermissions());
        return result;
    }

    @Override
    public Map<String, Object> getMediaHubInformation() {
        MediaHubInfoResult info = getCms().getMediaHubInformation();

        Map<String, Object> mediaHubInfo = new HashMap<>();
        List<Object> groups = new ArrayList<>();


        info.getGroups().forEach(i -> {
            Map<String, Object> group = new HashMap<>();
            List<Object> ports = new ArrayList<>();
            i.getPorts().forEach(p -> {
                Map<String, Object> port = new HashMap<>();
                port.put("portNumber", p.getPortNumber());
                port.put("actual", p.isActual());
                port.put("expected", p.isExpected());
                port.put("location", p.getLocation());
                ports.add(port);
            });
            group.put("groupNumber", i.getGroupNumber());
            group.put("ports", ports);
            groups.add(group);
        });
        mediaHubInfo.put("vendorId", info.getActualVendorId());
        mediaHubInfo.put("productId", info.getActualProductId());
        mediaHubInfo.put("expVendorId", info.getExpectedVendorId());
        mediaHubInfo.put("groups", groups);
        mediaHubInfo.put("error", info.getErrorCode());

        return mediaHubInfo;
    }

    @Override
    public List<Map<String, Object>> getDevicesByQuery(DeviceQuery deviceQuery) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<DeviceInformation> devices = getCms().getDevicesByQuery(deviceQuery);
        devices.forEach(i -> result.add(getMapFromDeviceInformation(i)));
        return result;
    }

    @Override
    public void disconnectBtDevicesByQuery(DeviceQuery deviceQuery, int profile) {
        getCms().disconnectBtDevicesByQuery(deviceQuery, profile);
    }

    private com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback
    makeCallback(IConnectionManagementServiceCallback cb) {
        return new com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback.Stub() {
            @Override
            public void onFinish(int i) {
                cb.onFinish(i);
            }
        };
    }

    private Map<String, Object> getMapFromUsbDevice(UsbDevice device) {
        Map<String, Object> result = new HashMap<>();
        result.put("name", device.getDeviceName());
        result.put("serialNumber", device.getSerialNumber());
        result.put("VID", "0x" + Integer.toHexString(device.getVendorId()));
        result.put("PID", "0x" + Integer.toHexString(device.getProductId()));
        return result;
    }

    private Map<String, Object> getMapFromDeviceInformation(DeviceInformation devInfo) {
        Map<String, Object> result = new HashMap<>();
        result.put("deviceId", devInfo.getId());
        result.put("deviceType", devInfo.getType());
        result.put("deviceName", devInfo.getName());
        result.put("currentState", devInfo.getState());
        result.put("capabilities", new ArrayList<>(devInfo.getCapabilities()));
        result.put("capState", devInfo.getCapabilityStatus());
        result.put("extraData", devInfo.getExtraData());
        result.put("connected", new ArrayList<>(devInfo.getConnected()));
        return result;
    }
}
