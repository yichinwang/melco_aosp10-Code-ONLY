/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Map;

/*
 *  SignatureVerifier - wrapper above signature operations
 */
final class SignatureVerifier implements ICrypto {

    private Signature mSign;

    @Override
    public void begin(Map<ParamType, byte[]> params) throws CryptoOperationException {
        try {
            mSign = Signature.getInstance("SHA256withRSA");
            X509Certificate cert = generateCert(params.get(ParamType.CERT));
            mSign.initVerify(cert);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new CryptoOperationException(e);
        }
    }

    @Override
    public byte[] update(byte[] input, int inputOffset, int inputLen)
            throws CryptoOperationException {
        try {
            mSign.update(input, inputOffset, inputLen);
        } catch (SignatureException e) {
            throw new CryptoOperationException(e);
        }
        return new byte[0];
    }

    @Override
    public int finish(byte[] data, int outputOffset) throws CryptoOperationException {
        try {
            if (!mSign.verify(data)) {
                throw new CryptoOperationException("Sign verification failed");
            }
        } catch (SignatureException e) {
            throw new CryptoOperationException(e);
        }
        return 0;
    }

    @Override
    public void abort() {
        // stab only
    }

    /*
     * Generate certificate from byte array
     *
     * @param certData - raw certificate
     *
     * @return Certificate object if certificate loaded from file or null if certificate not loaded
     */
    private static X509Certificate generateCert(byte[] certData) {
        CertificateFactory certFactory = null;
        X509Certificate cert = null;
        boolean result = true;

        try {
            certFactory = CertificateFactory.getInstance("X.509");
        } catch (CertificateException e) {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.INSTANCE_INVALID, e.toString());
            result = false;
        }

        if (result) {
            try (InputStream is = new ByteArrayInputStream(certData)) {
                cert = (X509Certificate) certFactory.generateCertificate(is);
            } catch (CertificateException | IOException e) {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.CERT_NOT_GENERATED, e.toString());
            }
        }

        return cert;
    }
}
