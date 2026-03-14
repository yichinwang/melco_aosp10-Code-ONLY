/*
 *******************************************************************************
 *
 * ClientAuthKeyManagersFactory.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

import com.redbend.vdm.comm.VdmCommException;
import javax.net.ssl.KeyManagerFactory;

/**
 * Provides instance of javax.net.ssl.KeyManagerFactory to be used during TLS connection setup for client authentication.
 * The factory provided by this call is used to obtain KeyManager[] instance that is passed to SSLContext initialization call.
 * This method is called each time the TLS connection is being setup.
 *
 * @return Initialized KeyManagerFactory instance, with proper client-authentication certificate chain and private key loaded.
 *
 * @throws VdmCommException Error indication.
 *
 * @note Interface method: the concrete implementation is to be provided by DIL.
 */ 
public interface ClientAuthKeyManagersFactory {
    KeyManagerFactory getKeyManagersFactory() throws VdmCommException;
}

