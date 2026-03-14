/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.os.IBinder;

/** Simple stub for AudioModeManager */
public final class AudioModeManager {
    private static AudioModeManager sInstance;
    private static IAudioModeManagerService sService;

    public interface OnEndPointStreamChangeListener {
        void onEndPointStreamChangeAction(int var1);
    }

    public static synchronized void setBinder(IBinder iBinder) {
        sService = (IAudioModeManagerService) iBinder;
        if (sInstance == null) {
            sInstance = new AudioModeManager();
        }
    }

    public static synchronized AudioModeManager getInstance() {
        return sInstance;
    }

    public void registerOnEndPointStreamChangeListener(OnEndPointStreamChangeListener listener) {
        sService.registerOnEndPointStreamChangeListener(listener);
    }

    public void unregisterOnEndPointStreamChangeListener(OnEndPointStreamChangeListener listener) {
        sService.unregisterOnEndPointStreamChangeListener(listener);
    }

    public int setEndPointStreamChangeResult(int result) {
        return sService.setEndPointStreamChangeResult(result);
    }
}
