/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteException;

public class ILogdogDiagNotificationListener {
    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_EXCEPTION = 3;
    public int execFlag = 0;

    int m_retmode = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public void notifyLogStartResult(boolean result, int kindExtraInfo, boolean isShowPopup) throws RemoteException {
       execFlag = 1;
       if (m_retmode != TST_RETMODE_TRUE) {
           throw new RemoteException();
       }
    }

    public void notifyLogEndResult(boolean logResult, boolean moveResult, int outputKind,
            int kindExtraInfo, String fileName, boolean isShowPopup) throws RemoteException {
        execFlag = 2;
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void notifyScreenCaptureEndResult(boolean result, int outputKind, String fileName,
            boolean isShowPopup) throws RemoteException {
        execFlag = 3;
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

    public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {
        execFlag = 4;
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }

}
