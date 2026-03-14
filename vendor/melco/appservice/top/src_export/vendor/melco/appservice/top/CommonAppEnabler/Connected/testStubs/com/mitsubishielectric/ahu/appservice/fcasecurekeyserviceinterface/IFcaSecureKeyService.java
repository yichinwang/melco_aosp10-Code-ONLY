/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSecureKeyService.aidl
package com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

public interface IFcaSecureKeyService {
    String getUPDCKeyAlias() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaSecureKeyService {

    }
}
