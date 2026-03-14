/**
 * @file        EncryptionUtils.java
 * @brief       This class is used to handle database encryption/decryption related activities.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.security.keystore.KeyProperties;
import android.security.keystore.KeyProtection;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * @brief This class is used to handle Encryption/Decryption processes.
 */
public class EncryptionUtils {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Constant used for android key store.
     */
    private static final String ANDROID_STORE = "AndroidKeyStore";

    /**
     * Constant used for padding.
     */
    private static final String AES_PADDING = "AES/CBC/PKCS7Padding";

    /**
     * Constant used for cipher null.
     */
    private static final String CIPHER_NULL = "cipher null";

    /**
     * Constant String for IOException.
     */

    private static final String LOG_IO_EXCEPTION = "IOException has occurred";



    /**
     * Raw AES key used for encryption/decryption
     */
    private static final byte[] RAW_AES_KEY = {0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08,
        0x09, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16,
        0x17, 0x18, 0x19, 0x20, 0x21, 0x22, 0x23, 0x24,
        0x25, 0x26, 0x27, 0x28, 0x29, 0x30, 0x31, 0x32};

    /**
     * Variable used for setting decryption status.
     */
    private static boolean sDecryptionStatus;

    /**
     * Constant String for DecryptDatabaseException.
     */
    private static final String LOG_DECRYPT_EXCEPTION = "Inside DecryptDb method Except has occurred";

    /**
     * Constant String for EncruptDatabaseException.
     */
    private static final String LOG_ENCRYPT_EXCEPTION = "Inside EncryptDb method Except has occurred";

    /**
     * Variable used to store keystore
     */
    private KeyStore mKeyStore = null;

    /**
     * Variable to store the key name
     */
    private String mAliasStr = "secretKeyContacts";

    /**
     * Variable to store exception Message.
     */
    private String mExceptionMessage;

    /**
     * @brief Constructor of Encryption Utils
     */
    public EncryptionUtils() {
        TraceLog.entryLog();
        try {
            mKeyStore = KeyStore.getInstance(ANDROID_STORE);
            mKeyStore.load(null);
            if (!mKeyStore.isKeyEntry(mAliasStr)) {
                SecretKeySpec aesKeySpec = new SecretKeySpec(RAW_AES_KEY,
                        KeyProperties.KEY_ALGORITHM_AES);
                mKeyStore.setEntry(mAliasStr,
                        new KeyStore.SecretKeyEntry(aesKeySpec),
                        new KeyProtection.Builder(KeyProperties.PURPOSE_DECRYPT | KeyProperties.PURPOSE_ENCRYPT)
                                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                                .build());
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Keystore entry already there for " + mAliasStr);
                sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_CONSTRUCT_KEYSTORE_ENTRY_ALREADY_EXISTS,
                        mAliasStr);
            }
        } catch (IOException | CertificateException
                | NoSuchAlgorithmException
                | KeyStoreException keystoreEntryCreationException) {
            TraceLog.exceptionLog("EncryptionUtils keystoreEntryCreationException",
                    keystoreEntryCreationException);
            sLoggerInstance.error(PhoneServiceLogIds.PS_ENCRYPTION_CONSTRUCT_KEYSTORE_ENTRY_CREATION_EXCEPTION,
                    keystoreEntryCreationException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decrypt file
     * @param pathOfEncryptedDb : encrypted DB path
     * @param decryptedDbPath : path to which decrypted DB to be stored
     * @return boolean : status of decryption
     */
    public boolean decryptDatabase(String pathOfEncryptedDb, String decryptedDbPath) {
        TraceLog.entryLog();
        Cipher cipher;
        boolean status = false;
        FileInputStream inputStream = null;
        FileOutputStream outputStream = null;
        byte[] buffer = new byte[PhoneServiceConstants.BUFFER_SIZE + PhoneServiceConstants.IV_FILE_SIZE];
        int readBytesLen;
        int readBytesLenSum = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        int writeBytesLenSum = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "decryptAESFile >>");
        sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_STARTED_DECRYPTION,
                "decryptAESFile >>");
        try {
            inputStream = new FileInputStream(pathOfEncryptedDb);

            SecretKey secretKey = (SecretKey) mKeyStore.getKey(mAliasStr, null);
            cipher = Cipher.getInstance(AES_PADDING);
            if (cipher == null) {
                status = false;
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "decryptAESFile:" + CIPHER_NULL);
                throw new NullPointerException(CIPHER_NULL);
            } else {
                outputStream = new FileOutputStream(decryptedDbPath);
                byte[] iv = Files.readAllBytes(new File(PhoneServiceConstants.PATH_TO_IV_FILE).toPath());
                IvParameterSpec ivSpec = new IvParameterSpec(iv);
                cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptAesfile: starting decryption");
                while ((readBytesLen = inputStream
                        .read(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, PhoneServiceConstants.CIPHER_SIZE))
                        != PhoneServiceConstants.INVALID_BYTE_ARRAY_LENGTH) {
                    readBytesLenSum = readBytesLenSum + readBytesLen;
                    byte[] output = cipher.update(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, readBytesLen);
                    if (output != null) {
                        outputStream.write(output, PhoneServiceConstants.DEFAULT_VALUE_ZERO, output.length);
                        writeBytesLenSum = writeBytesLenSum + output.length;
                    }
                }
                readBytesLen = cipher.doFinal(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO);
                readBytesLenSum = readBytesLenSum + readBytesLen;
                outputStream.write(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, readBytesLen);
                writeBytesLenSum = writeBytesLenSum + readBytesLen;
                outputStream.flush();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "decryptAESFile: Success (R:" + readBytesLenSum
                                + "/W:" + writeBytesLenSum + ")");
                sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_DECRYPTED_FILE_BYTES,
                        new Integer[]{readBytesLenSum, writeBytesLenSum});
                status = true;
            }
        } catch (IOException | IllegalBlockSizeException
                | ShortBufferException | BadPaddingException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | InvalidAlgorithmParameterException | UnrecoverableKeyException
                | KeyStoreException | InvalidKeyException decryptFileException) {
            mExceptionMessage = LOG_DECRYPT_EXCEPTION + decryptFileException;
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "decryptAESFile: decryptFileException");
            sLoggerInstance.warn(PhoneServiceLogIds.PS_ENCRYPTION_DECRYPT_FILE_EXCEPTION,
                    decryptFileException.getMessage(), mExceptionMessage);
        } finally {

            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException exception) {
                mExceptionMessage = LOG_IO_EXCEPTION + exception;
                sLoggerInstance.warn(PhoneServiceLogIds.PS_FILE_CLOSE_EXCEPTION,
                        mExceptionMessage);
            }

            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException exception) {
                mExceptionMessage = LOG_IO_EXCEPTION + exception;
                sLoggerInstance.warn(PhoneServiceLogIds.PS_FILE_CLOSE_EXCEPTION,
                        mExceptionMessage);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "decryptAESFile <<");
            sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_DECRYPTION_STATUS, status);
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "decryptAESFile: Status " + status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "decryptAESFile: Status "
                + isFileExists(PhoneServiceConstants.PHONE_DB_FILE_NAME));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to encrypt a file
     * @param pathofDbToEncrypt Path of file to encrypt
     * @param encryptedDbPath encrypted file path
     * @return status of decryption
     */
    public boolean encryptDatabase(String pathofDbToEncrypt, String encryptedDbPath) {
        TraceLog.entryLog();
        Cipher cipher;
        boolean status = false;
        FileInputStream inputStream = null;
        FileOutputStream outputStream = null;
        FileOutputStream ivfileStream = null;
        byte[] buffer = new byte[PhoneServiceConstants.BUFFER_SIZE];
        int readBytesLen;
        int readBytesLenSum = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        int writeBytesLenSum = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptAesfile >>");
        sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_STARTED_ENCRYPTION,
                "encryptAesfile >>");
        try {
            inputStream = new FileInputStream(pathofDbToEncrypt);
            outputStream = new FileOutputStream(encryptedDbPath);
            ivfileStream = new FileOutputStream(PhoneServiceConstants.PATH_TO_IV_FILE);
            SecretKey secretKey = (SecretKey) mKeyStore.getKey(mAliasStr, null);
            cipher = Cipher.getInstance(AES_PADDING);
            if (cipher == null) {
                status = false;
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "encryptAesfile:" + CIPHER_NULL);
                throw new NullPointerException(CIPHER_NULL);
            } else {
                cipher.init(Cipher.ENCRYPT_MODE, secretKey);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptAesfile: starting encryption");
                while ((readBytesLen = inputStream
                        .read(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, PhoneServiceConstants.CIPHER_SIZE))
                        != PhoneServiceConstants.INVALID_BYTE_ARRAY_LENGTH) {
                    readBytesLenSum = readBytesLenSum + readBytesLen;
                    byte[] output = cipher.update(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, readBytesLen);
                    if (output != null) {
                        outputStream.write(output, PhoneServiceConstants.DEFAULT_VALUE_ZERO, output.length);
                        writeBytesLenSum = writeBytesLenSum + output.length;
                    }
                }
                readBytesLen = cipher.doFinal(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO);
                readBytesLenSum = readBytesLenSum + readBytesLen;
                outputStream.write(buffer, PhoneServiceConstants.DEFAULT_VALUE_ZERO, readBytesLen);
                writeBytesLenSum = writeBytesLenSum + readBytesLen;
                outputStream.flush();
                byte[] iv = cipher.getIV();
                ivfileStream.write(iv, PhoneServiceConstants.DEFAULT_VALUE_ZERO, iv.length);
                ivfileStream.flush();
                ivfileStream.close();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "encryptAesfile: Success (R:" + readBytesLenSum
                                + "/W:" + writeBytesLenSum + ")");
                sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_ENCRYPTED_FILE_BYTES,
                        new Integer[]{readBytesLenSum, writeBytesLenSum});
                status = true;
            }
        } catch (IOException | IllegalBlockSizeException
                | ShortBufferException | BadPaddingException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | UnrecoverableKeyException | KeyStoreException
                | InvalidKeyException encryptFileException) {
            mExceptionMessage = LOG_ENCRYPT_EXCEPTION + encryptFileException;
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "encryptAesfile: encryptFileException");
            sLoggerInstance.warn(PhoneServiceLogIds.PS_ENCRYPTION_ENCRYPT_FILE_EXCEPTION,
                    encryptFileException.getMessage(), mExceptionMessage);
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException exception) {
                mExceptionMessage = LOG_IO_EXCEPTION + exception;
                sLoggerInstance.error(PhoneServiceLogIds.PS_FILE_CLOSE_EXCEPTION,
                        mExceptionMessage);
            }
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException exception) {
                mExceptionMessage = LOG_IO_EXCEPTION + exception;
                sLoggerInstance.error(PhoneServiceLogIds.PS_FILE_CLOSE_EXCEPTION,
                        mExceptionMessage);
            }
            try {
                if (ivfileStream != null) {
                    ivfileStream.close();
                }
            } catch (IOException exception) {
                mExceptionMessage = LOG_IO_EXCEPTION + exception;
                sLoggerInstance.error(PhoneServiceLogIds.PS_FILE_CLOSE_EXCEPTION,
                        mExceptionMessage);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptAesfile <<");
            sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_ENCRYPTION_STATUS, status);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptAesfile: Status " + status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Status "
                + isFileExists(PhoneServiceConstants.PHONE_DB_ENCRYPTED_FILE_NAME));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to delete database
     * @param dbName name of the database to delete
     * @return boolean status of database deletion
     */
    public static boolean deleteDatabase(String dbName) {
        boolean deleteStatus = false;
        try {
            deleteStatus = Files.deleteIfExists(new File(PhoneServiceConstants.DATABASES_PATH + dbName).toPath());

        } catch (IOException ioException) {
            TraceLog.exceptionLog("removeDatabaseException", ioException);
            sLoggerInstance.error(PhoneServiceLogIds.PS_ENCRYPTION_UTIL_DEL_DATABASE_EXCEPTION,
                    ioException.getMessage());
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deleteStatus:" + deleteStatus);
        sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_UTIL_DEL_DATABASE_STATUS, deleteStatus);
        return deleteStatus;
    }

    /**
     * @brief Method to check whether a file exists or not
     * @param dbName Name of the database to check
     * @return boolean represents file exists or not
     */
    public static boolean isFileExists(String dbName) {
        TraceLog.entryLog();
        boolean isExists = false;
        File dbFile = new File(PhoneServiceConstants.DATABASES_PATH + dbName);
        if (dbFile.isFile() && dbFile.exists()) {
            isExists = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isExists:" + isExists);
        sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_UTIL_FILE_EXISTING_STATUS, isExists);
        TraceLog.exitLog();
        return isExists;
    }

    /**
     * @brief Method used for checking the decryption status.
     * @return boolean : Returns the decryption status.
     */
    public static boolean isDecryptionStatus() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sDecryptionStatus:" + sDecryptionStatus);
        sLoggerInstance.info(PhoneServiceLogIds.PS_ENCRYPTION_UTIL_DECRYPTION_STATUS, sDecryptionStatus);
        return sDecryptionStatus;
    }

    /**
     * @brief Method used for setting decryption status.
     * @param decryptionStatus : Decryption status.
     */
    public static void setDecryptionStatus(boolean decryptionStatus) {
        sDecryptionStatus = decryptionStatus;
    }
}