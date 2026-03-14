/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsManager;

import android.os.RemoteException;

/**
 * This class is API to TbmFotaService in AppManager project
 */
public class TbmFotaManager {

    private static ITbmFotaActualUpdateStsManager sTBMFotaService;

    void setService(ITbmFotaActualUpdateStsManager service) {
        sTBMFotaService = service;
    }

    public boolean isConnected(){
        return sTBMFotaService != null;
    }

    public void registerAsyncConnection() throws SecurityException, RemoteException{
        sTBMFotaService.registerAsyncConnection(
                new TbmFotaActualUpdateStsCallback().
                getCallback());
    }

    public void unRegisterAsyncConnection() throws SecurityException, RemoteException{
        sTBMFotaService.unRegisterAsyncConnection(
                new TbmFotaActualUpdateStsCallback().
                getCallback());
    }

}
