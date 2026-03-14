/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

public interface IAudioModeServiceEndPointNotificationCallback extends android.os.IInterface {

    void dispatchNotification(int action) throws android.os.RemoteException;

      /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
              IAudioModeServiceEndPointNotificationCallback {

        @Override
        public android.os.IBinder asBinder() { return this; }

        public static IAudioModeServiceEndPointNotificationCallback
        asInterface(android.os.IBinder obj) {
            return null;
        }
    }
}
