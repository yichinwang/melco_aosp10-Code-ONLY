/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecurekeylib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;

import com.fca.uconnect.managers.ISecureKeyManager;
import com.fca.uconnect.PropertyNotSupported;

public final class SecureKeyManager implements ISecureKeyManager {

    private final IFcaSecureKeyService mService;

    public SecureKeyManager(IFcaSecureKeyService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public String getUPDCKeyAlias() {
        try {
            return mService.getUPDCKeyAlias();
        } catch (RemoteException e) {
            return "";
        }
    }
}
