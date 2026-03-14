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
public class ILogdogFileCollection {
    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    public static final int TST_RETMOD_TIMER_EXCEPTION = 4;

    int m_retmode = TST_RETMODE_TRUE;
    int m_timerExc = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    ILogdogFileCollection getInstance() {
        return new ILogdogFileCollection();
    }

    public int registerListener(ILogdogFileCollectionNotificationListener listener, String appDirName) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return 1;
    }

    public boolean unregisterListener(ILogdogFileCollectionNotificationListener listener, int clientid) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return true;
    }

    public void notifyLoggingComplete(int clientid, int backupid) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public static class Stub implements IBinder {
        public static ILogdogFileCollection asInterface(IBinder iBinder) {
            return new ILogdogFileCollection();
        }

        public int registerListener(ILogdogFileCollectionNotificationListener listener, String appDirName) throws RemoteException {
            return 1;
        }

        public boolean unregisterListener(ILogdogFileCollectionNotificationListener listener, int clientid) throws RemoteException {
            return true;
        }

        public void notifyLoggingComplete(int clientid, int backupid) throws RemoteException {
        }
    }

}