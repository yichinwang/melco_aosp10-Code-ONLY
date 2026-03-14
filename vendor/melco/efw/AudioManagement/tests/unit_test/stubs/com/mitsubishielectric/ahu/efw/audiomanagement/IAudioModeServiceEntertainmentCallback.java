/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

public interface IAudioModeServiceEntertainmentCallback extends android.os.IInterface {
    public void dispatchAction(int audioSourceId, String clientId, int action,
        AudioModeManager.ReasonInfo reasonInfo)
            throws android.os.RemoteException;

    public void unregisterEntertainmentRequest(String clientId)
            throws android.os.RemoteException;

    /**
     * Local-side IPC implementation stub class.
     */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeServiceEntertainmentCallback {

        @Override
        public android.os.IBinder asBinder() {
            return this;
        }
    }
}
