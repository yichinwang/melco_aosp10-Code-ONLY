/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.content.Context;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.List;

public interface IDeviceStorage {

    /**
     * Open connection with storage
     *
     * @param context - Android application context
     */
    void open(@NonNull Context context);

    /**
     * Save all connected devices to storage
     *
     * @param devices - collection of connected devices
     */
    void save(@NonNull List<DeviceInformation> devices);

    /**
     * Save one concrete device
     *
     * @param info - device for saving
     */
    void save(@NonNull DeviceInformation info);

    /**
     * Delete one concrete device
     *
     * @param info - device for saving
     */
    void delete(@NonNull DeviceInformation info);

    /** Restore all saved devices */
    @NonNull
    List<DeviceInformation> restore();

    /** Close connection with storage */
    void close();
}
