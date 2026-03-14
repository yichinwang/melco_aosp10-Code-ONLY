/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.IOException;
import java.io.InputStream;

/*
 *  CertVerifierImpl - internal class which implements certificate verification logic
 */
final class CertVerifierImpl implements ICertVerifier {

    private final ICertProviderWrapper mCertProviderWrapper;
    private final MelcoCertType mCfgType;

    CertVerifierImpl(ICertProviderWrapper certProviderImpl, MelcoCertType cfgType) {
        mCertProviderWrapper = certProviderImpl;
        mCfgType = cfgType;
    }

    @Override
    public SwdlErrorCode verifyCert(InputStream cert) {
        SwdlErrorCode result;
        try {
            mCertProviderWrapper.init(mCfgType);
            byte[] certData = new byte[cert.available()];
            if (cert.read(certData) > 0) {
                result = mCertProviderWrapper.verifyCertificate(certData);
            } else {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.READ_DATA_FAILED);
                result = SwdlErrorCode.OTHER_ERROR;
            }
        } catch (IOException | RemoteException | NullPointerException e) {
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.VERIFY_FOTA_CERT_FAILED, e.toString());
            result = SwdlErrorCode.OTHER_ERROR;
        }
        return result;
    }
}
