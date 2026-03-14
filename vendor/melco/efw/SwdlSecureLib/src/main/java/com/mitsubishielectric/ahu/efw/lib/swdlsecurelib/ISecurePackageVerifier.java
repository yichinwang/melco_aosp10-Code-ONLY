/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.InputStream;

interface ISecurePackageVerifier {

    /*
     * Verify secure image
     *
     * @param sign - Input stream of signature
     * @param cert - Input stream of client certificate
     * @param dataToVerify - input stream of data to verification
     *
     * @return Result of verification
     */
    SwdlErrorCode verifyData(InputStream sign, InputStream cert, InputStream dataToVerify);

    /*
     * Verify Certificate
     *
     * @param cert - Input stream of client certificate
     *
     * @return Result of verification
     */
    SwdlErrorCode verifyCert(InputStream cert);
}
