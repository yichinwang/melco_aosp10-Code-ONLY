/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioModeServiceIntegerCallback {
    public void onSuccess(int result) throws android.os.RemoteException;

    public void onFailure(String msg) throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeServiceIntegerCallback {

    }
}
