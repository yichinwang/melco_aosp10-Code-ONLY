/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteException;

public class ILogdogFileCollectionNotificationListener {
    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_EXCEPTION = 3;

    int m_retmode = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public void onBackupTriggerd(int backupID) throws RemoteException {
        if (m_retmode != TST_RETMODE_TRUE) {
            throw new RemoteException();
        }
    }
}
