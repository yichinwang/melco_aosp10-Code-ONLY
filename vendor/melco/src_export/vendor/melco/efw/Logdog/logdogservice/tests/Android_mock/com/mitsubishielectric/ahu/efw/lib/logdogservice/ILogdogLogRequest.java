/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * Logdog Service interface
 */
public class ILogdogLogRequest {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    static int m_retmode = TST_RETMODE_TRUE;

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    ILogdogLogRequest getInstance() throws RemoteException {
        return new ILogdogLogRequest();
    }

    public void requestSnapshotLog(int outputSink, int priority, boolean isInterrupt, String tag) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void backupEventLog() throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public static class Stub implements IBinder {
        public static ILogdogLogRequest asInterface(IBinder iBinder) {
            return new ILogdogLogRequest();
        }

        public void requestSnapshotLog(int outputSink, int priority, boolean isInterrupt, String tag) throws RemoteException {
        }

        public void backupEventLog() throws RemoteException {
        }
    }

}