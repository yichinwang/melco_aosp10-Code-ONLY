/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/*
 *  CipherAesWrapper - wrapper above AES cipher operations
 */
final class CipherAesWrapper implements ICrypto {
    private Cipher mCipher;

    @Override
    public void begin(Map<ParamType, byte[]> params) {
        IvParameterSpec ivSpec = new IvParameterSpec(params.get(ParamType.IV));
        SecretKeySpec aesKeySpec = new SecretKeySpec(params.get(ParamType.KEY), "AES");
        mCipher = getAESCipher(aesKeySpec, ivSpec);
    }

    @Override
    public byte[] update(byte[] input, int inputOffset, int inputLen) {
        return mCipher.update(input, inputOffset, inputLen);
    }

    @Override
    public int finish(byte[] data, int outputOffset) throws CryptoOperationException {
        int len;
        try {
            len = mCipher.doFinal(data, outputOffset);
        } catch (IllegalBlockSizeException | ShortBufferException | BadPaddingException e) {
            throw new CryptoOperationException(e);
        }
        return len;
    }

    @Override
    public void abort() {
        // stub only
    }

    /*
     * Get cipher with AES transformation
     *
     * @param aesKeySpec -AES key
     * @param ivSpec - Initial vector
     *
     * @return Cipher with AES transformation or null if cipher not created
     */
    private Cipher getAESCipher(SecretKeySpec aesKeySpec, IvParameterSpec ivSpec) {
        Cipher cipher = null;
        boolean result = true;
        try {
            cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.AES_INSTANCE_INVALID, e.toString());
            result = false;
        }

        if (result) {
            try {
                cipher.init(Cipher.DECRYPT_MODE, aesKeySpec, ivSpec);
            } catch (InvalidKeyException | InvalidAlgorithmParameterException e) {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.AES_CIPHER_INIT_FAILED, e.toString());
            }
        }
        return cipher;
    }
}
