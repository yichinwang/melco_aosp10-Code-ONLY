/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecurekeylib;

import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;

import com.fca.uconnect.managers.ISecureKeyManager;

public final class SecureKeyManager implements ISecureKeyManager {

    private final String mVersion = "SecureKeyManager v0.1";

    private final IFcaSecureKeyService mService;

    public SecureKeyManager(IFcaSecureKeyService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public String getUPDCKeyAlias() {
    	return null;
    }

}
