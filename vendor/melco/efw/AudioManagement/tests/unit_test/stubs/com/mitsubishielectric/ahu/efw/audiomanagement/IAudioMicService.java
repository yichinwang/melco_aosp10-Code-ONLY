/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.os.IBinder;

public interface IAudioMicService extends android.os.IInterface {
    public void requestMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id)
            throws android.os.RemoteException;

    public void releaseMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id)
            throws android.os.RemoteException;

    public void setTransient(int audioSourceId, boolean state)
            throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            IAudioMicService {
        static final int TRANSACTION_requestMic = 0;
        static final int TRANSACTION_releaseMic = 1;
        private static final String DESCRIPTOR =
                "com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicService";

        /** Construct the stub at attach it to the interface. */
        public Stub() {
            this.attachInterface(this, DESCRIPTOR);
        }

        @Override
        public IBinder asBinder() {
            return null;
        }

        /**
         * Cast an IBinder object into an com.mitsubishielectric.ahu.efw.audiomanagement
         * .IAudioMicService
         * interface,
         * generating a proxy if needed.
         */
        public static IAudioMicService asInterface(
                IBinder obj) {
            if ((obj == null)) {
                return null;
            }
            return new Proxy(obj);
        }

        private static class Proxy implements
                IAudioMicService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                mRemote = remote;
            }

            @Override
            public void requestMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id)
                    throws android.os.RemoteException {
            }

            @Override
            public void releaseMic(int audioSourceId, IAudioMicDispatcher micDispatcher, int id)
                    throws android.os.RemoteException {
            }

            @Override
            public void setTransient(int audioSourceId, boolean state)
                    throws android.os.RemoteException {
            }

            @Override
            public IBinder asBinder() {
                return null;
            }
        }
    }
}
