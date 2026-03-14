/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import java.rmi.RemoteException;

public interface IVehiclePowerServiceListener {

    void onAppStart() throws android.os.RemoteException;
    void onAppRestart() throws android.os.RemoteException;
    void onAppStop() throws android.os.RemoteException;
    void onAppResume() throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    abstract class Stub extends android.os.Binder implements IVehiclePowerServiceListener {
        public abstract void onAppStart() throws android.os.RemoteException;
        public abstract void onAppRestart() throws android.os.RemoteException;
        public abstract void onAppStop() throws android.os.RemoteException;
        public abstract void onAppResume() throws android.os.RemoteException;
    }
}
