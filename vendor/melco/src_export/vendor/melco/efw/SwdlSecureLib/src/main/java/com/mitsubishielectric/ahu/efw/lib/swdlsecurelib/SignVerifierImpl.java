/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import android.os.RemoteException;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import java.util.Map;

/*
 *  SignVerifierImpl - internal class which implements verification of digital signature functional
 */
final class SignVerifierImpl implements ISignVerifier {

    private static final int BUFF_SIZE = 4096;

    private final ICrypto mVerifier;

    SignVerifierImpl(ICrypto verifier) {
        mVerifier = verifier;
    }

    @Override
    public SwdlErrorCode verifyData(InputStream sign, InputStream cert, InputStream dataToVerify) {
        SwdlErrorCode result = SwdlErrorCode.SUCCESS;

        try {
            byte[] certData = new byte[cert.available()];
            byte[] signData = new byte[sign.available()];
            if (cert.read(certData) > 0 && sign.read(signData) > 0) {
                byte[] buffer = new byte[BUFF_SIZE];
                int readBytesLen;
                Map<ParamType, byte[]> params = new ArrayMap<>();
                params.put(ParamType.CERT, certData);
                mVerifier.begin(params);
                while ((readBytesLen = dataToVerify.read(buffer, 0, buffer.length)) != -1) {
                    mVerifier.update(buffer, 0, readBytesLen);
                }
                mVerifier.finish(signData, 0);
            } else {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.READ_DATA_FAILED);
                result = SwdlErrorCode.OTHER_ERROR;
            }
        } catch (IOException
                | CryptoOperationException
                | RemoteException
                | KeyManagementException
                | NullPointerException e) {
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.SWUPDATE_VERIFY_FAILED, e.toString());
            result = SwdlErrorCode.OTHER_ERROR;
        }

        return result;
    }
}
