/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.InputStream;

interface ICertVerifier {

    /*
     * The function try to verify certificate
     *
     * @param cert - Input stream of client certificate
     *
     * @return Operation result
     */
    SwdlErrorCode verifyCert(InputStream cert);
}
