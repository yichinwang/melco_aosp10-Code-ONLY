/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteException;

public abstract class LogdogNotificationListener extends ILogdogNotificationListener.Stub {

    @Override
    public void notifyBackupStart(boolean isStarted, int enabledExtraInfo, int outputKind, int kindExtraInfo, int triggerKind, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyBackupResult(boolean isSuccess, int enabledExtraInfo, int outputKind, int kindExtraInfo, int triggerKind, String directoryName, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyGetScreenshotResult(boolean isSuccess, int enabledExtraInfo, int outputKind, String directoryName, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyConfigChangeResult(String configKind, boolean isEnabled) throws RemoteException {}

    @Override
    public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {}
}
