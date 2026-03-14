/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IActivityManager.aidl
package android.app;

import android.app.ActivityManager;
import android.app.ITaskStackListener;
import android.os.RemoteException;

/**
 * {@hide}
 */
public interface IActivityManager {
    public ActivityManager.StackInfo getFocusedStackInfo() throws RemoteException;
    public void registerTaskStackListener(ITaskStackListener listener) throws RemoteException;
    public void unregisterTaskStackListener(ITaskStackListener listener) throws RemoteException;
}
