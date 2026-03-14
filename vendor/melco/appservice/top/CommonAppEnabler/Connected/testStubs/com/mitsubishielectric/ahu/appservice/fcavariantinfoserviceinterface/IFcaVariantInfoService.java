/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaVariantInfoService.aidl
package com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaFOTAStateChange;

public interface IFcaVariantInfoService {
    int getCANArchitectureType() throws RemoteException;
    String[] getAvailableECUs() throws RemoteException;
    String getDisplayVariant() throws RemoteException;
    String getECallPhoneNumber() throws RemoteException;
    String getHUPartNumber(int numType) throws RemoteException;
    String getHUSerialNumber() throws RemoteException;
    String getOSVersion() throws RemoteException;
    String getPlatformVariant() throws RemoteException;
    String getPlatformVersion() throws RemoteException;
    String getSWBranch() throws RemoteException;
    int getTBMPresent() throws RemoteException;
    int getGPSPresent() throws RemoteException;
    int getFOTAUpdateState() throws RemoteException;
    boolean isNavPresent() throws RemoteException;
    String getVIN() throws RemoteException;
    boolean playTone(int tone) throws RemoteException;
    boolean registerFOTAStateChange(IFcaFOTAStateChange callBack) throws RemoteException;
    boolean unregisterFOTAStateChange(IFcaFOTAStateChange callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaVariantInfoService {

    }
}
