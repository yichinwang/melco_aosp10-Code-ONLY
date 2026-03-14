package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

public interface IAudioModeServiceIgnoringVolumeChangeCallback {
    public void onSuccess(AudioModeManager.ResultIgnoringVolumeChange ignoringVolumeChange) throws android.os.RemoteException;

    public void onFailure(String msg) throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeServiceIgnoringVolumeChangeCallback {

    }
}
