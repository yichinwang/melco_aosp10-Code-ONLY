package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

public class DeviceMirrorManager {

    public static void setBinder(IBinder binder) {}

    public static DeviceMirrorManager getInstance() {
        return new DeviceMirrorManager();
    }

    public void unregisterListener(DeviceMirrorListener mDeviceMirrorListenerImpl) {}

    public void cancelDeviceConnection(DeviceMirrorDevice device) {}

    public boolean listenForWirelessDevice(
            DeviceMirrorDevice mirrorDev, int currentMode, int reqType) {
        return false;
    }

    public boolean connect(DeviceMirrorDevice mirrorDev, int currentMode) {
        return false;
    }

    public void registerListener(DeviceMirrorListener mDeviceMirrorListenerImpl) {}

    public DeviceMirrorDevice getConnectedDevice() {
        return null;
    }

    public boolean disconnect(DeviceMirrorDevice mirrorDev) {
        return false;
    }
}
