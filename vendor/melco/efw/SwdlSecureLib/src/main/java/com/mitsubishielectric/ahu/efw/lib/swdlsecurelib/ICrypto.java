/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import android.os.RemoteException;
import java.security.KeyManagementException;
import java.util.Map;

interface ICrypto {

    /*
     * Begins a cryptographic operation
     *
     * @param params - initial params
     *
     * @throws CryptoOperationException when happens problem with crypto operation
     * @throws RemoteException when binder error happened
     * @throws KeyManagementException when access to not installed SWDL private key
     */
    void begin(Map<ParamType, byte[]> params)
            throws CryptoOperationException, RemoteException, KeyManagementException;

    /*
     * Provides data to, and possibly receives output from, an ongoing cryptographic operation begun
     * with begin()
     *
     * @param input - input data to be processed
     * @param inputOffset - Binary offset
     * @param inputLen - Size of input data
     *
     * @return output data (e.g. encrypted data), this array can be empty
     *
     * @throws CryptoOperationException when happens problem with crypto operation
     * @throws RemoteException when binder error happened
     */
    byte[] update(byte[] input, int inputOffset, int inputLen)
            throws CryptoOperationException, RemoteException;

    /*
     * Finalizes a cryptographic operation begun with begin() and invalidates handle
     *
     * @param data - output data (e.g. encrypted data) or signature to be processed,
     * this array can be empty
     * @param outputOffset - the offset in data where the result is stored
     *
     * @return the number of bytes stored in data, return can be empty
     *
     * @throws CryptoOperationException when happens problem with crypto operation
     * @throws RemoteException when binder error happened
     */
    int finish(byte[] data, int outputOffset) throws CryptoOperationException, RemoteException;

    /*
     * Aborts a cryptographic operation begun with begin(), freeing all internal resources and
     * invalidating handle
     *
     * @throws RemoteException when binder error happened
     */
    void abort() throws RemoteException;
}
