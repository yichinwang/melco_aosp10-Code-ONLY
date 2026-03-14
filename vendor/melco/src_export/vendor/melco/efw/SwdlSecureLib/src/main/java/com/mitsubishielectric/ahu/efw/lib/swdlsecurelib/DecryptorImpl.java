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
import java.io.OutputStream;
import java.security.KeyManagementException;
import java.util.Map;

/*
 * DecryptorImpl - internal class which implements data decryption functional
 */
final class DecryptorImpl implements IDecryptor {

    private static final int BUFF_SIZE = 4096;

    private byte[] mIv;
    private byte[] mKey;
    private ICrypto mCipher;

    DecryptorImpl(ICrypto cipher) {
        mCipher = cipher;
    }

    @Override
    public void setIv(byte[] iv) {
        mIv = iv;
    }

    @Override
    public void setKey(byte[] key) {
        mKey = key;
    }

    @Override
    public SwdlErrorCode decrypt(
            InputStream encData, OutputStream decData, long offset, long size) {
        SwdlErrorCode result;
        Map<ParamType, byte[]> params = new ArrayMap<>();

        params.put(ParamType.IV, mIv);
        params.put(ParamType.KEY, mKey);

        try {
            if (encData.skip(offset) == offset) {
                result = decryptData(encData, decData, params, size);
            } else {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.SKIP_DATA_FAILED);
                result = SwdlErrorCode.OTHER_ERROR;
            }
        } catch (CryptoOperationException
                | IOException
                | RemoteException
                | NullPointerException e) {
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.DECRYPT_FAILED, e.toString());
            result = SwdlErrorCode.OTHER_ERROR;
        } catch (KeyManagementException e) {
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.DECRYPT_FAILED, e.toString());
            result = SwdlErrorCode.KEY_NOT_INSTALLED;
        }
        return result;
    }

    private SwdlErrorCode decryptData(
            InputStream encData, OutputStream decData, Map<ParamType, byte[]> params, long size)
            throws IOException, RemoteException, CryptoOperationException, KeyManagementException {
        SwdlErrorCode result = SwdlErrorCode.SUCCESS;
        byte[] buffer = new byte[BUFF_SIZE];
        int readBytesLen;
        long encDataLen = size;

        mCipher.begin(params);

        while (encDataLen > 0) {
            int len = (encDataLen >= BUFF_SIZE) ? BUFF_SIZE : (int) encDataLen;
            if ((readBytesLen = encData.read(buffer, 0, len)) == -1) {
                result = SwdlErrorCode.OTHER_ERROR;
                break;
            }
            byte[] output = mCipher.update(buffer, 0, readBytesLen);
            if (null != output) {
                decData.write(output, 0, output.length);
            }
            encDataLen -= readBytesLen;
        }

        readBytesLen = mCipher.finish(buffer, 0);
        decData.write(buffer, 0, readBytesLen);
        return result;
    }
}
