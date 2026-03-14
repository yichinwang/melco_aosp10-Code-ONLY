/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.InputStream;
import java.io.OutputStream;

interface IDecryptor {

    /*
     * Set Initial vector
     *
     * @param iv - Initial vector
     */
    void setIv(byte[] iv);

    /*
     * Set private key
     *
     * @param key - Private key
     */
    void setKey(byte[] key);

    /*
     * Decryption data by offset
     *
     * @param encData - Input stream of encrypted data
     * @param decData - Output stream of decrypted data
     * @param offset - Binary offset in the raw package where area to decrypt start
     * @param size - Size of the area do decrypt
     * @return Operation result
     */
    SwdlErrorCode decrypt(InputStream encData, OutputStream decData, long offset, long size);
}
