/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.deviceinfomanager;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.List;
import java.util.Map;

public interface IDeviceInfoManager extends CmsComponent {

    /**
     * Get single device information. It is a thread-safe operation.
     *
     * @param devId is an integer value of device ID
     * @return DeviceInformation instance or <code>null</code> if devId is wrong
     */
    @Nullable
    DeviceInformation getDeviceInformation(int devId);

    /**
     * Get device information list. It is a thread-safe operation.
     *
     * @return non <code>null</code> unmodifiable list with devices.
     */
    @NonNull
    List<DeviceInformation> getDevices();

    /**
     * Create new device information. It is a thread-safe operation.
     *
     * @return new {@link DeviceInformation} and add it to list of devices or <code>null</code> if
     *     device can not be created.
     */
    @NonNull
    DeviceInformation createDevice();

    /**
     * Set device extra data. It is a thread-safe operation.
     *
     * @param deviceId is an id of device information.
     * @param key is an extra data key.
     * @param value may be <code>null</code>.
     */
    boolean setExtraData(int deviceId, @NonNull String key, @Nullable String value);

    /**
     * Set device extra data. It is a thread-safe operation.
     *
     * @param deviceId is an id of device information.
     * @param map is an extra data key-values.
     */
    boolean setExtraData(int deviceId, @NonNull Map<String, String> map);

    /**
     * Set device extra data but operation does not store data in database. It is a thread-safe
     * operation.
     *
     * @param id is an id of device information.
     * @param key is an extra data key.
     * @param value may be <code>null</code>.
     */
    void setRuntimeData(int id, @NonNull String key, @Nullable String value);

    /**
     * Set device extra data but operation does not store data in database. It is a thread-safe
     * operation.
     */
    boolean setRuntimeData(int deviceId, @NonNull Map<String, String> toMap);

    /**
     * Set device connection method. It is a thread-safe operation.
     *
     * @param id is an id of device information.
     * @param key is an extra data key.
     * @param value may be <code>null</code>.
     * @return operation result
     */
    boolean setConnected(int id, @NonNull String key, boolean value);

    /**
     * Get current stand-by capability from collection of devices
     *
     * @return current stand-by capability
     */
    @NonNull
    String getCurrentStandByWirelessCapability();
}
