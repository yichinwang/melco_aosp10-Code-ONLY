/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.os.IBinder;

public interface IAudioModeManagerService extends IBinder {
    void registerOnEndPointStreamChangeListener(
            AudioModeManager.OnEndPointStreamChangeListener listener);

    void unregisterOnEndPointStreamChangeListener(
            AudioModeManager.OnEndPointStreamChangeListener listener);

    int setEndPointStreamChangeResult(int result);
}
