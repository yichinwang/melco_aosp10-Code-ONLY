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
public class ILogdogDiagService {
    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    public static final int TST_RETMOD_TIMER_EXCEPTION = 4;

    int m_retmode = TST_RETMODE_TRUE;
    int m_timerExc = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public boolean registerListener(ILogdogDiagNotificationListener listener) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return true;
    }

    public boolean unregisterListener(ILogdogDiagNotificationListener listener) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return true;
    }

    public void requestSnapshotLog(int outputKind, int priority, boolean isInterrupt, String tag) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void requestScreenCapture(int outputKind) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void getExtLoggingEnabled() throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public static class Stub implements IBinder {
        public static ILogdogDiagService asInterface(IBinder iBinder) {
            return new ILogdogDiagService();
        }

        public boolean registerListener(ILogdogDiagNotificationListener listener) throws RemoteException {
            return true;
        }

        public boolean unregisterListener(ILogdogDiagNotificationListener listener) throws RemoteException {
            return true;
        }

        public void requestSnapshotLog(int outputKind, int priority, boolean isInterrupt, String tag) throws RemoteException {
        }

        public void requestScreenCapture(int outputKind) throws RemoteException {
        }

        public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
        }

        public void getExtLoggingEnabled() throws RemoteException {
        }

    }
}
