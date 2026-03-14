/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.ipccontrol;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;

/**
 * Interface for interaction with IPC manager service
 */
public interface IIpcManagerAdapter {
    /**
     * method to be called to notify call request to IpcManager
     * @param callRequest {@link ECallRequest}
     * @param callAction {@link ECallAction}
     */
    void notifyCallStatus(ECallRequest callRequest, ECallAction callAction) throws RemoteException,
                                                                             IllegalStateException;
    /**
     * Send notification on turning WiFi on/off request.
     * @param on true for on, false for off
     */
    void notifyWiFiOnOff(boolean on) throws RemoteException, IllegalStateException;

    /**
     * set IPC Manager
     * @param ipcManager {@link Iipcmanagerserviceinterface}
     */
    void setIpcManager(Iipcmanagerserviceinterface ipcManager);
}
