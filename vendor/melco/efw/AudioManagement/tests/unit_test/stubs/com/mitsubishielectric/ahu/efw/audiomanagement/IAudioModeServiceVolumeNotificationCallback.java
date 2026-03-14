/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioModeServiceVolumeNotificationCallback {
    public void onSuccess(int volumeGroup, int volumeLevel, int reason, int volumeLimitStatus)
            throws android.os.RemoteException;

    public void onFailure(String msg) throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeServiceVolumeNotificationCallback {

    }
}
