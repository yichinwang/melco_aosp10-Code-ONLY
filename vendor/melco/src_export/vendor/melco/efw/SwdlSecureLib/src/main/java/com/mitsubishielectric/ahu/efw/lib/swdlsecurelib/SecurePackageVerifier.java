/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.InputStream;

/*
 *  SecurePackageVerifier - class which responsible of verification of SW update package
 */
final class SecurePackageVerifier implements ISecurePackageVerifier {

    private final ICertVerifier mCertVerifier;
    private final ISignVerifier mSignVerifier;

    SecurePackageVerifier(ICertVerifier certVerifier, ISignVerifier signVerifier) {
        mCertVerifier = certVerifier;
        mSignVerifier = signVerifier;
    }

    @Override
    public SwdlErrorCode verifyData(InputStream sign, InputStream cert, InputStream dataToVerify) {
        return mSignVerifier.verifyData(sign, cert, dataToVerify);
    }

    @Override
    public SwdlErrorCode verifyCert(InputStream cert) {
        return mCertVerifier.verifyCert(cert);
    }
}
