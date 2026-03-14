/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.util.List;

public interface IAudioModeServiceAudioSourceStateInfoCallback {
    void onSuccess(List<AudioModeManager.AudioSourceStateInfo> stateInfo) throws android.os.RemoteException;
    void onFailure(String msg) throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeServiceAudioSourceStateInfoCallback {
    }
}
