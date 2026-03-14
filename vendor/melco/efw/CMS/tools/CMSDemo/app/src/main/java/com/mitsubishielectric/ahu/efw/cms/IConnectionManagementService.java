package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;

import java.util.List;
import java.util.Map;

public interface IConnectionManagementService {

    boolean setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType);

    int setupWifiApWithMode(int band, String cap);

    int setupWifiAp(int band);

    void stopWifiAp();

    void resetWifiPasswordForProjection(IConnectionManagementServiceCallback callback);

    void disconnectOtherBtDevices(String devices);

    void setCapability(int deviceId, String key);

    void changeCapability(int deviceInfoId, String setCap, String unsetCap);

    void unsetCapability(int deviceId, String key);

    void connectHfpDevice(String device);

    void setDeviceExtraData(int deviceId, String key, String value);

    void setProjectionChannelForDebug(int channel, IConnectionManagementServiceCallback callback);

    boolean mergeDevices(String mac, int deviceId);

    int getLastUsedDeviceId(String capability);

    List<Map<String, Object>> getUsbConnectedDevices(); // original return value List<UsbDevice>

    String getLastActivedCapability(int deviceId);

    int getSupportedWirelessModesList();

    void clearLastUsedDeviceId(String capability);

    void clearLastActivedCapability(int deviceId);

    int[] getSupportedWiFiChannels(int wifiMode, boolean isListFiltered);

    boolean switchWifiMode(int mode, boolean auto);

    boolean switchBtMode(int mode, boolean auto);

    void setUsbGroupMode(int groupNum, int groupMode);

    int getUsbGroupMode(int group);

    String getApInterfaceName();

    int removeDevice(int deviceId);

    void unsetSwitchModeFlag(int deviceId);

    void setSwitchModeFlag(int deviceId);

    void turnOnWireless(IConnectionManagementServiceCallback callback);

    void turnOffBluetooth(IConnectionManagementServiceCallback callback);

    void turnOffWireless(IConnectionManagementServiceCallback callback);

    void suspendWireless(IConnectionManagementServiceCallback callback);

    void restoreWireless(IConnectionManagementServiceCallback callback);

    Map<String, Object> getUsbDeviceById(int devId); // original return value UsbDevice

    Map<String, Object> getBluetoothOobInfo();

    List<Map<String, Object>> getAvailableBluetoothDevices();

    List<Map<String, Object>> getDevices();

    List<Map<String, Object>> getPairedAndConnectedBtDevices();

    Map<String, Object> getDeviceInformation(int deviceId);

    List<Map<String, Object>> getMediaHubDescriptors();

    Map<String, Object> addBtDevice(String name, String mac);

    Map<String, Object> getWirelessMode();

    Map<String, Object> getMediaHubInformation();

    List<Map<String, Object>> getDevicesByQuery(DeviceQuery deviceQuery);

    void disconnectBtDevicesByQuery(DeviceQuery deviceQuery, int profile);

    interface IConnectionManagementServiceCallback {
        void onFinish(int status);
    }
}
