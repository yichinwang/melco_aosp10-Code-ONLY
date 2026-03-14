/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioSignalProcessingMicMuteChangedCallback {
    public void onMicMuteStateChanged(int state) throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioSignalProcessingMicMuteChangedCallback {
    }
}
