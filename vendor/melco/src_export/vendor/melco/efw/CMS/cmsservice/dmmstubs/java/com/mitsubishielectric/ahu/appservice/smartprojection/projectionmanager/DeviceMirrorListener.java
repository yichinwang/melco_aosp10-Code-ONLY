package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

public interface DeviceMirrorListener {
    void onStatusChanged(DeviceMirrorDevice var1, int var2, int var3);

    void onVideoFocusStatusChanged(int var1);

    void startingSwitchMode(DeviceMirrorDevice var1, int var2);

    void roleSwitchFinished(DeviceMirrorDevice var1, boolean var2);

    void startingResetUsbBus(DeviceMirrorDevice var1);

    void resetUsbFinished(DeviceMirrorDevice var1);

    void onDeviceNameUpdated(DeviceMirrorDevice var1);

    void notifyCarLifeProgressChange(int var1);
}
