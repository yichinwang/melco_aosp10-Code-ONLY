/**
 * @file        DeviceDataMap.java
 * @brief       This file handles the paired device list MAP.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @brief This file handles the paired device list MAP.
 */
public class DeviceDataMap {

    /**
     * Instance of HashMap.
     */
    private HashMap<String, DeviceData> mDeviceDataMap = new HashMap<>();

    /**
     * @brief Method used to check if a key is present in the MAP or not
     * @param deviceId : Key to be searched.
     * @return boolean : Status for the same.
     */
    public boolean containsKey(String deviceId) {
        return mDeviceDataMap.containsKey(deviceId);
    }

    /**
     * @brief Method used to check if the MAP is empty or not.
     * @return boolean : Status for the same.
     */
    public boolean isEmpty() {
        return mDeviceDataMap.isEmpty();
    }

    /**
     * @brief Method used to get the size of the MAP
     * @return int : Size of the MAP
     */
    public int size() {
        return mDeviceDataMap.size();
    }

    /**
     * @brief Method used to put a value into the MAP
     * @param deviceId : Key
     * @param deviceData : value
     * @return DeviceData
     */
    public DeviceData put(String deviceId, DeviceData deviceData) {
        return mDeviceDataMap.put(deviceId, deviceData);
    }

    /**
     * @brief Method used to remove a value from the MAP
     * @param deviceId : Key
     * @return DeviceData
     */
    public DeviceData remove(String deviceId) {
        return mDeviceDataMap.remove(deviceId);
    }

    /**
     * @brief Method used to get the values in the MAP
     * @return Collection
     */
    public Collection<DeviceData> values() {
        return mDeviceDataMap.values();
    }

    /**
     * @brief Method used to get the KeySet from the MAP
     * @return Set
     */
    public Set<String> keySet() {
        return mDeviceDataMap.keySet();
    }

    /**
     * @brief Method for view of the mappings contained in this map
     * @return Set
     */
    public Set<Map.Entry<String, DeviceData>> entrySet() {
        return mDeviceDataMap.entrySet();
    }

    /**
     * @brief Function used to get the DeviceData from the Device list Map.
     * @param deviceId : DeviceId of a connected device
     * @return deviceData : Instance of DeviceData.
     */
    public DeviceData getDeviceData(String deviceId) {
        return mDeviceDataMap.get(deviceId);
    }

    /**
     * @brief Returns device data corresponding to given connection manager id
     * @param deviceId : Connection manager id
     * @return DeviceData
     */
    public DeviceData getDeviceDataFromConnMgrDevId(int deviceId) {
        DeviceData deviceData = null;
        for (DeviceData device : mDeviceDataMap.values()) {
            if (device != null && device.getConnectionManagerDevId() == deviceId) {
                deviceData = device;
                break;
            }
        }
        return deviceData;
    }
}
