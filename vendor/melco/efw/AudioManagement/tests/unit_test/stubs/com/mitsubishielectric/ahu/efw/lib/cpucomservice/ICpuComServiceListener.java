/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cpucomservice;

public interface ICpuComServiceListener {
    /**
     * Recieve Command Callback Listener
     */
    public void onReceiveCmd(CpuCommand command)
            throws android.os.RemoteException;

    /** Local-side IPC implementation stub class. */
    public static abstract class Stub extends android.os.Binder implements
            ICpuComServiceListener {

    }
}
