/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioSignalProcessingService {
    void start(int useCase, int samplingRate, String id) throws android.os.RemoteException;

    void stop(int useCase) throws android.os.RemoteException;

    void enable() throws android.os.RemoteException;

    void disable() throws android.os.RemoteException;

    void startAudioSignalProcessingDebugService() throws android.os.RemoteException;

    void stopAudioSignalProcessingDebugService() throws android.os.RemoteException;

    void setMicMute(boolean muteState) throws android.os.RemoteException;

    boolean getMicMute() throws android.os.RemoteException;

    void setMicGain(int gainValue) throws android.os.RemoteException;

    int getMicGain() throws android.os.RemoteException;

    void registerOnMicMuteStateListener(IAudioSignalProcessingMicMuteChangedCallback callback)
            throws android.os.RemoteException;

    void unregisterOnMicMuteStateListener(IAudioSignalProcessingMicMuteChangedCallback callback)
            throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioSignalProcessingService {
        public Stub() {
        }

        public static IAudioSignalProcessingService
        asInterface(android.os.IBinder obj) {
            return null;
        }
    }
}
