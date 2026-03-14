/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.security.DigestException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

final class HashSum implements ICrypto {
    private MessageDigest messageDigest;

    @Override
    public void begin(Map<ParamType, byte[]> params) throws CryptoOperationException {
        try {
            messageDigest = MessageDigest.getInstance(new String(params.get(ParamType.ALGORITHM)));
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoOperationException(e);
        }
    }

    @Override
    public byte[] update(byte[] input, int inputOffset, int inputLen) {
        messageDigest.update(input, inputOffset, inputLen);
        return new byte[0];
    }

    @Override
    public int finish(byte[] data, int outputOffset) throws CryptoOperationException {
        try {
            return messageDigest.digest(data, outputOffset, data.length);
        } catch (DigestException e) {
            throw new CryptoOperationException(e);
        }
    }

    @Override
    public void abort() {
        // stub only
    }
}
