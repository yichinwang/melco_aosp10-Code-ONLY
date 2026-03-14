/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.InputStream;
import java.io.OutputStream;

interface ISecurePackageDecryptor {

    /*
     * Decryption secure image data by offset
     *
     * @param encSecImage - Input stream of secure image
     * @param decSecImage - Output stream of decrypted secure image
     * @param offset - Binary offset in the raw package where area to decrypt start
     * @param size - Size of the area do decrypt
     * @param fwek - fwek key
     * @param iv - initial vector
     * @return Result of decryption operation
     */
    SwdlErrorCode decryptPackage(
            InputStream encSecImage,
            OutputStream decSecImage,
            long offset,
            long size,
            byte[] fwek,
            byte[] iv);

    /*
     * Decryption fwek by offset
     *
     * @param encSecImage - Input stream of secure image
     * @param offset - Binary offset in the raw package of the FWEK
     * @param size - Size of the FWEK
     * @param fwek - decrypted fwek key
     * @param iv - decrypted initial vector
     * @return Result of decryption operation
     */
    SwdlErrorCode decryptFwek(
            InputStream encSecImage, long offset, long size, byte[] fwek, byte[] iv);
}
