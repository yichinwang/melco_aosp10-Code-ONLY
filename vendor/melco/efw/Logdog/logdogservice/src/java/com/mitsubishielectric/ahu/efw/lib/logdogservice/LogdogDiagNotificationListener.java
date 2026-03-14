/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteException;

public abstract class LogdogDiagNotificationListener extends ILogdogDiagNotificationListener.Stub {

    @Override
    public void notifyLogStartResult(boolean result, int kindExtraInfo, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyLogEndResult(boolean logResult, boolean moveResult, int outputKind, int kindExtraInfo, String fileName, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyScreenCaptureEndResult(boolean result, int outputKind, String fileName, boolean isShowPopup) throws RemoteException {}

    @Override
    public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {}

}
