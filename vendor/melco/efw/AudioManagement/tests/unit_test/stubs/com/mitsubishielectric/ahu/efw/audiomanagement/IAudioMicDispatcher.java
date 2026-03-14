/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioMicDispatcher extends android.os.IInterface {
    public void dispatchAudioMicChange(int micChange, int clientId, int audioSourceId)
            throws android.os.RemoteException;

    public void dispatchReleaseMic(boolean isPermanent, int clientId)
            throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioMicDispatcher {

        @Override
        public android.os.IBinder asBinder() {
            return null;
        }
    }
}
