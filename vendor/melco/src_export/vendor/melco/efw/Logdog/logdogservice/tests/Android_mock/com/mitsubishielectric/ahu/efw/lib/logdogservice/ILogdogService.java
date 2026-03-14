/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogNotificationListener;

/**
 * Logdog Service interface
 */
public final class ILogdogService {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    public static final int TST_RETMOD_TIMER_EXCEPTION = 4;

    int m_retmode = TST_RETMODE_TRUE;
    int m_timerExc = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public boolean registerListener(ILogdogNotificationListener listener) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return true;
    }

    public boolean unregisterListener(ILogdogNotificationListener listener) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
        return true;
    }

    public void requestBackup(int outputKind) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void requestScreenshot(int outputKind) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void notifyConfigChange(String config) throws RemoteException {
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
        public static ILogdogService asInterface(IBinder iBinder) {
            return new ILogdogService();
        }

        public boolean registerListener(ILogdogNotificationListener listener) throws RemoteException {
            return true;
        }

        public boolean unregisterListener(ILogdogNotificationListener _Listener) throws RemoteException {
            return true;
        }

        public void requestBackup(int outputKind) throws RemoteException {
        }

        public void requestScreenshot(int outputKind) throws RemoteException {
        }

        public void notifyConfigChange(String config) throws RemoteException {
        }

        public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
        }

        public void getExtLoggingEnabled() throws RemoteException {
        }
    }
}
