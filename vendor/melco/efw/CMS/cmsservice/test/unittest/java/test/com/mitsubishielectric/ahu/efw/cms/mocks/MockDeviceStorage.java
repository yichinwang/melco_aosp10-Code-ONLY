package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.content.Context;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.IDeviceStorage;


import java.util.LinkedList;
import java.util.List;

public class MockDeviceStorage implements IDeviceStorage {
    /**
     * DeviceInformation list.
     */
    private final LinkedList<DeviceInformation> mDevices = new LinkedList<>();

    @Override
    public void open(@NonNull Context context) {}

    @Override
    public void save(@NonNull List<DeviceInformation> devices) {
        devices.forEach(this::save);
    }

    @Override
    public void save(@NonNull DeviceInformation device) {
        delete(device);
        mDevices.add(device);
    }


    @Override
    public void delete(@NonNull DeviceInformation info) {
        mDevices.stream()
                .filter(d -> d.getId() == info.getId())
                .findFirst()
                .ifPresent(mDevices::remove);
    }

    @NonNull
    @Override
    public List<DeviceInformation> restore() {
        return mDevices;
    }

    @Override
    public void close() {
    }
}
