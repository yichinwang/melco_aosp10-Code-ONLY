/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import android.os.RemoteException;

interface ICertProviderWrapper {

    /*
     * This function initialize cert provider.
     *
     * @param cfgType - configuration to be used for the certificates processing.
     *
     * @throws RemoteException when binder error happened
     */
    void init(MelcoCertType cfgType) throws RemoteException;

    /*
     * The function try to discover and validate a certificate based on certificates chain
     * from STORE.
     *
     * @param cert - client certificate
     *
     * @throws RemoteException when binder error happened
     *
     * @return Verification result
     */
    SwdlErrorCode verifyCertificate(byte[] cert) throws RemoteException;
}
