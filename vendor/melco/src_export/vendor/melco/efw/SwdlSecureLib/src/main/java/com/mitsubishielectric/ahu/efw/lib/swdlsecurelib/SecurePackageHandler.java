/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import android.support.annotation.NonNull;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Formatter;
import java.util.Map;

/*
 * The SecurePackageHandler is used to provide applications the functionality of
 * verification M-CPU package
 */
public final class SecurePackageHandler {

    private static final int IV_SIZE = 16;
    private static final int KEY_SIZE = 32;
    private static final int BUFF_SIZE = 4096;
    private static final int HASH_SIZE = 16;

    private SecurePackageHandler() {
        throw new IllegalStateException("Utility class");
    }

    /*
     * Decrypt secure image
     *
     * @param secImageFilePath - Path to secure image
     * @param decryptedPackageFilePath - Path to decrypted data
     * @param payloadOffset - Binary offset in the raw package where area to decrypt start
     * @param payloadSize - Size of the area do decrypt
     * @param fwekOffset - Binary offset in the raw package of the FWEK
     * @param fwekSize - Size of the FWEK
     * @return Result of decryption operation
     */
    public static synchronized SwdlErrorCode decryptPackage(
            @NonNull String secImageFilePath,
            @NonNull String decryptedPackageFilePath,
            long payloadOffset,
            long payloadSize,
            long fwekOffset,
            long fwekSize) {
        SwdlErrorCode result;
        SwdlLog.initialize();
        byte[] fwek = new byte[KEY_SIZE];
        byte[] iv = new byte[IV_SIZE];

        final KeyMasterRsaWrapper keyMasterWrapper = new KeyMasterRsaWrapper();
        final DecryptorImpl fwekDecryptor = new DecryptorImpl(keyMasterWrapper);

        final CipherAesWrapper aesCipherWrapper = new CipherAesWrapper();
        final DecryptorImpl packageDecryptor = new DecryptorImpl(aesCipherWrapper);

        final SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(fwekDecryptor, packageDecryptor);

        try (FileInputStream inputStream = new FileInputStream(secImageFilePath)) {
            result =
                    securePackageDecryptor.decryptFwek(inputStream, fwekOffset, fwekSize, fwek, iv);
        } catch (IOException e) {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FILE_OPEN_ERROR, e.toString());
            result = SwdlErrorCode.OTHER_ERROR;
        }

        if (SwdlErrorCode.SUCCESS == result) {
            try (FileInputStream inputStream = new FileInputStream(secImageFilePath);
                    FileOutputStream outputStream =
                            new FileOutputStream(decryptedPackageFilePath)) {

                result =
                        securePackageDecryptor.decryptPackage(
                                inputStream, outputStream, payloadOffset, payloadSize, fwek, iv);
            } catch (IOException e) {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FILE_OPEN_ERROR, e.toString());
                result = SwdlErrorCode.OTHER_ERROR;
            }
        }

        if (SwdlErrorCode.SUCCESS == result) {
            MLog.i(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.DECRYPT_PACKAGE_SUCCESS, secImageFilePath);
        } else {
            MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FWEK_OFFSET, (int) fwekOffset);
            MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FWEK_SIZE, (int) fwekSize);
            MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.PAYLOAD_OFFSET, (int) payloadOffset);
            MLog.d(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.PAYLOAD_SIZE, (int) payloadSize);
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.DECRYPT_PACKAGE_FAILED, secImageFilePath);
        }

        SwdlLog.terminate();
        return result;
    }

    /*
     * Verify secure image
     *
     * @param signatureFilePath - Path to Signature
     * @param certificateFilePath - Path to Certificate
     * @param certificateType - Type of certificate
     * @param dataToVerifyFilePath - Path to Data
     *
     * @return Result of verification process
     */
    public static synchronized SwdlErrorCode verifyData(
            @NonNull String signatureFilePath,
            @NonNull String certificateFilePath,
            @NonNull MelcoCertType certificateType,
            @NonNull String dataToVerifyFilePath) {
        SwdlErrorCode result;
        SwdlLog.initialize();

        final CertProviderWrapper certProviderWrapper = new CertProviderWrapper();
        final CertVerifierImpl certVerifier =
                new CertVerifierImpl(certProviderWrapper, certificateType);
        final SignatureVerifier signWrapper = new SignatureVerifier();
        final SignVerifierImpl signVerifier = new SignVerifierImpl(signWrapper);
        final SecurePackageVerifier securePackageVerifier =
                new SecurePackageVerifier(certVerifier, signVerifier);

        try (FileInputStream certInputStream = new FileInputStream(certificateFilePath)) {
            result = securePackageVerifier.verifyCert(certInputStream);
        } catch (IOException e) {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FILE_OPEN_ERROR, e.toString());
            result = SwdlErrorCode.OTHER_ERROR;
        }

        if (SwdlErrorCode.SUCCESS == result) {
            try (FileInputStream signInputStream = new FileInputStream(signatureFilePath);
                    FileInputStream certInputStream = new FileInputStream(certificateFilePath);
                    FileInputStream dataInputStream = new FileInputStream(dataToVerifyFilePath)) {

                result =
                        securePackageVerifier.verifyData(
                                signInputStream, certInputStream, dataInputStream);
            } catch (IOException e) {
                MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.FILE_OPEN_ERROR, e.toString());
                result = SwdlErrorCode.OTHER_ERROR;
            }
        }

        if (SwdlErrorCode.SUCCESS == result) {
            MLog.i(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.SWUPDATE_VERIFY_SUCCESS, signatureFilePath);
        } else {
            MLog.d(
                    SWDL_SECURE_LIB_FUNCTION_ID,
                    SwdlLog.CERT_HASH,
                    calculateHashFile(certificateFilePath));
            MLog.d(
                    SWDL_SECURE_LIB_FUNCTION_ID,
                    SwdlLog.SIGN_HASH,
                    calculateHashFile(signatureFilePath));
            MLog.d(
                    SWDL_SECURE_LIB_FUNCTION_ID,
                    SwdlLog.DATA_HASH,
                    calculateHashFile(dataToVerifyFilePath));
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.SWUPDATE_VERIFY_FAILED, signatureFilePath);
        }

        SwdlLog.terminate();
        return result;
    }

    private static String convertToHashString(final byte[] hash) {
        String result = "";
        Formatter formatter = new Formatter();
        for (byte b : hash) {
            formatter.format("%02x", b);
        }
        result = formatter.toString();
        formatter.close();
        return result;
    }

    private static String calculateHashFile(String filePath) {
        String result = "";
        byte[] buffer = new byte[BUFF_SIZE];
        byte[] resultHash = new byte[HASH_SIZE];
        try (FileInputStream dataInputStream = new FileInputStream(filePath)) {
            HashSum hashSum = new HashSum();
            Map<ParamType, byte[]> paramsHash = new ArrayMap<>();
            int readBytesLen;
            paramsHash.put(ParamType.ALGORITHM, "MD5".getBytes());
            hashSum.begin(paramsHash);
            while ((readBytesLen = dataInputStream.read(buffer, 0, buffer.length)) != -1) {
                hashSum.update(buffer, 0, readBytesLen);
            }
            hashSum.finish(resultHash, 0);
            result = convertToHashString(resultHash);
        } catch (IOException | CryptoOperationException e) {
            MLog.w(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.CALCULATE_HASH_FAILED, e.toString());
        }
        return result;
    }
}
