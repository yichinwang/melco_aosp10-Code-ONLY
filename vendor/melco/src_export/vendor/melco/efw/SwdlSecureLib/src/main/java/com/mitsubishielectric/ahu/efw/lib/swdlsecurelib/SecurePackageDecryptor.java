/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/*
 *  SecurePackageDecryptor - which responsible of decryption of SW update package
 */
final class SecurePackageDecryptor implements ISecurePackageDecryptor {

    private static final int IV_SIZE = 16;
    private static final int KEY_SIZE = 32;
    private static final int IV_START_POSITION = 0;
    private static final int KEY_START_POSITION = 16;

    private final IDecryptor mFwekDecryptor;
    private final IDecryptor mSwUpratePackageDecryptor;

    SecurePackageDecryptor(IDecryptor fwekDecryptor, IDecryptor swUpratePackageDecryptor) {
        mFwekDecryptor = fwekDecryptor;
        mSwUpratePackageDecryptor = swUpratePackageDecryptor;
    }

    @Override
    public SwdlErrorCode decryptPackage(
            InputStream encSecImage,
            OutputStream decSecImage,
            long offset,
            long size,
            byte[] fwek,
            byte[] iv) {
        mSwUpratePackageDecryptor.setIv(iv);
        mSwUpratePackageDecryptor.setKey(fwek);
        return mSwUpratePackageDecryptor.decrypt(encSecImage, decSecImage, offset, size);
    }

    @Override
    public SwdlErrorCode decryptFwek(
            InputStream encSecImage, long offset, long size, byte[] fwek, byte[] iv) {

        SwdlErrorCode res;

        ByteArrayOutputStream fwekOutStream = new ByteArrayOutputStream();
        res = mFwekDecryptor.decrypt(encSecImage, fwekOutStream, offset, size);

        if (SwdlErrorCode.SUCCESS == res) {
            byte[] rawFwekAndIV = fwekOutStream.toByteArray();
            if (rawFwekAndIV.length == IV_SIZE + KEY_SIZE
                    && fwek.length == KEY_SIZE
                    && iv.length == IV_SIZE) {
                System.arraycopy(rawFwekAndIV, KEY_START_POSITION, fwek, 0, KEY_SIZE);
                System.arraycopy(rawFwekAndIV, IV_START_POSITION, iv, 0, IV_SIZE);
            } else {
                res = SwdlErrorCode.OTHER_ERROR;
            }
        }

        return res;
    }
}
