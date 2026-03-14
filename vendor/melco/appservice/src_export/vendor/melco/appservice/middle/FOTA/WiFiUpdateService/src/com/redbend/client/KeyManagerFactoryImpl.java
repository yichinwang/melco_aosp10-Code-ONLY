/*
 *******************************************************************************
 *
 * KeyManagerFactoryImpl.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import android.content.res.AssetManager;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.vdm.comm.ClientAuthKeyManagersFactory;
import com.redbend.vdm.comm.VdmCommException;
import com.redbend.client.BasicService;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import javax.net.ssl.KeyManagerFactory;

public class KeyManagerFactoryImpl implements ClientAuthKeyManagersFactory {
    private final String SAMPLE_KEYSTORE_TYPE = "BKS";
    private final String SAMPLE_KEYSTORE_FILE = "cauth.bks";
    private final String SAMPLE_PASSWORD = "redbend";
    private final String KEYSTORE_NAME = "AndroidKeyStore";

    private Context mContext;

    public KeyManagerFactoryImpl(Context ctx)
    {
        mContext = ctx;
    }

    @Override
    public KeyManagerFactory getKeyManagersFactory() throws VdmCommException {
        if (MelcoPL.getUseDevServer()) {
            return getDevFactory();
        } else {
            return getProdFactory();
        }
    }

    private KeyManagerFactory getProdFactory() throws VdmCommException {
        return getMelcoKeyManagersFactory();
    }

    private KeyManagerFactory getDevFactory() throws VdmCommException {
        return getMelcoKeyManagersFactory();
    }

    /**
     * Sample implementation of {@link com.redbend.vdm.comm.ClientAuthKeyManagersFactory#getKeyManagersFactory() getKeyManagersFactory}.
     * It provides basic logic of loading certificate chain and private key from assets file.
     * The assets file name is "cauth.bks" and uses BKS KeyStore format.
     * KeyStore is protected with simple password - "redbend".
     * 
     * @note This implementation should be replaced during integration with product-specific one.
     * 
     * @return Initialized KeyManagerFactory instance, with client-authentication certificate chain and private key.
     * @throws VdmCommException Error indication.
     * @see ClientAuthKeyManagersFactory#getKeyManagersFactory()
     */
    private KeyManagerFactory getRedBendKeyManagersFactory() throws VdmCommException {
        try {
            // Sample implementation assuming that certificate is stored in assets directory
            InputStream is = mContext.getAssets().open(BasicService.ASSETS_DIR + "/" + SAMPLE_KEYSTORE_FILE);
            KeyStore ks = KeyStore.getInstance(SAMPLE_KEYSTORE_TYPE);
            ks.load(is, SAMPLE_PASSWORD.toCharArray());

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, SAMPLE_PASSWORD.toCharArray());

            return kmf;
        } catch (KeyStoreException | NoSuchAlgorithmException | UnrecoverableKeyException | CertificateException | IOException ex) {
            Log.e(getClass().getSimpleName(), "An error occurred during key manager factory setup: '" + ex.toString() + "'.");
            throw new VdmCommException(VdmCommException.VdmCommError.COMMS_FATAL);
        }
    }

    /**
     * Melco sample implementation of {@link com.redbend.vdm.comm.ClientAuthKeyManagersFactory#getKeyManagersFactory() getKeyManagersFactory}.
     *
     * It provides basic logic of loading certificate chain and private key using HeadUnit's internal keystore
     *
     * @return Initialized KeyManagerFactory instance, with client-authentication certificate chain and private key.
     * @throws VdmCommException Error indication.
     * @see ClientAuthKeyManagersFactory#getKeyManagersFactory()
     */
    private KeyManagerFactory getMelcoKeyManagersFactory() throws VdmCommException {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_NAME);
            keyStore.load(null);
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(keyStore, null);
            Log.d(getClass().getSimpleName(), "ECU identity KeyStore loaded using " + KEYSTORE_NAME);
            return kmf;
        } catch (KeyStoreException | NoSuchAlgorithmException | UnrecoverableKeyException | CertificateException | IOException ex) {
            Log.e(getClass().getSimpleName(), "An error occurred during key manager factory setup: '" + ex.toString() + "'.");
            throw new VdmCommException(VdmCommException.VdmCommError.COMMS_FATAL);
        }
    }
}
