/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteException;

public abstract class LogdogFileCollectionNotificationListener extends ILogdogFileCollectionNotificationListener.Stub {

    @Override
    public void onBackupTriggerd(int backupid) throws RemoteException {}
}
