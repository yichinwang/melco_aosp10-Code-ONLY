/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.settings.protection;

import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.AES;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.ENCRYPT;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/*
 * The SettingsProtector is used to protect the user settings
 */
public final class SettingsProtector {
    KeyMasterWrapperServiceManager mKeyMasterWrapperServiceManager;
    private static final String TAG = "UserSettingsProtector";
    private static final int IV_SIZE_AES_GCM_BYTES = 12;
    private static final int KEY_SIZE_AES_GCM_BYTES = 32;
    private static final int IV_SIZE_AES_CBC_BYTES = 16;
    private static final int PAD_SIZE_AES_CBC_BYTES = 16;

    /*
     * The exception, via which all the library errors are reported to the client
     */
    public static class UserSettingsProtectorException extends Exception {
        public UserSettingsProtectorException(String errorMessage) {
            super(errorMessage);
        }
    }

    /*
     * The constructor, the binder needed for communication with KeyMasterWrapper Service
     * shall be provided externally
     * @param binder for KeyMasterWrapper Service, acquired from Ext Service Manager
     */
    public SettingsProtector(IBinder binder) {
        KeyMasterWrapperServiceManager.setBinder(binder);
        mKeyMasterWrapperServiceManager = KeyMasterWrapperServiceManager.getInstance();
    }

    /*
     * This function wraps (protects) the provided byte array (aka user settings), the protected
     * array contains integrity check data and it's size shall be bigger then the size
     * of the input data
     * @param userSettings the byte array to be wrapped (protected)
     * @return the wrapped (protected) input byte array (aka user settings)
     * @throws RemoteException is thrown when there are communication errors with
     * KeyMasterWrapper Service
     * @throws UserSettingsProtectorException is thrown on all other errors not connected with
     * communication errors with KeyMasterWrapper Service
     */
    public byte[] wrap(byte[] userSettings) throws RemoteException, UserSettingsProtectorException {
        byte[] retVal = new byte[0];
        try {
            byte[] iv = new byte[IV_SIZE_AES_GCM_BYTES];
            (new SecureRandom()).nextBytes(iv);

            KeyGenerator keygen = KeyGenerator.getInstance("AES");
            keygen.init(KEY_SIZE_AES_GCM_BYTES * Byte.SIZE);
            SecretKey key = keygen.generateKey();

            byte[] protectedKey = encrypt(key.getEncoded());
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec ivSpec = new GCMParameterSpec(IV_SIZE_AES_GCM_BYTES * Byte.SIZE, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
            byte[] cipherText = cipher.doFinal(userSettings);
            retVal = concatenateByteArrays(protectedKey, concatenateByteArrays(iv, cipherText));
        } catch (InvalidKeyException
                | NoSuchPaddingException
                | NoSuchAlgorithmException
                | BadPaddingException
                | IllegalBlockSizeException
                | InvalidAlgorithmParameterException e) {
            processLogLineThenThrow(e.getMessage());
        }
        return retVal;
    }

    /*
     * This function unwraps (decrypts) the provided byte array, including the integrity checks
     * @param protectedUserSettings the byte array to be unwrapped (decrypted)
     * @return the plain text byte array (aka user settings)
     * @throws RemoteException is thrown when there are communication errors with
     * KeyMasterWrapper Service
     * @throws UserSettingsProtectorException is thrown on all other errors not connected with
     * communication errors with KeyMasterWrapper Service
     */
    public byte[] unwrap(byte[] protectedUserSettings)
            throws RemoteException, UserSettingsProtectorException {
        byte[] retVal = new byte[0];
        try {
            byte[] protectedKey =
                    new byte
                            [IV_SIZE_AES_CBC_BYTES
                                    + KEY_SIZE_AES_GCM_BYTES
                                    + PAD_SIZE_AES_CBC_BYTES];
            int srcPos = 0;
            System.arraycopy(protectedUserSettings, srcPos, protectedKey, 0, protectedKey.length);
            srcPos += protectedKey.length;
            byte[] iv = new byte[IV_SIZE_AES_GCM_BYTES];
            System.arraycopy(protectedUserSettings, srcPos, iv, 0, iv.length);
            srcPos += iv.length;
            byte[] data = new byte[protectedUserSettings.length - protectedKey.length - iv.length];
            System.arraycopy(protectedUserSettings, srcPos, data, 0, data.length);

            GCMParameterSpec ivSpec = new GCMParameterSpec(IV_SIZE_AES_GCM_BYTES * Byte.SIZE, iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] decryptedKey = decrypt(protectedKey);
            SecretKey key = new SecretKeySpec(decryptedKey, 0, decryptedKey.length, "AES");

            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            retVal = cipher.doFinal(data);
        } catch (InvalidKeyException
                | NoSuchPaddingException
                | NoSuchAlgorithmException
                | BadPaddingException
                | IllegalBlockSizeException
                | InvalidAlgorithmParameterException e) {
            processLogLineThenThrow(e.getMessage());
        }
        return retVal;
    }

    private static byte[] concatenateByteArrays(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    private void processLogLineThenThrow(String logLine) throws UserSettingsProtectorException {
        // Nothing to do with the log line, as we cannot use logcat and do not have logdog id
        throw new UserSettingsProtectorException(logLine);
    }

    private byte[] encrypt(byte[] plainData)
            throws RemoteException, UserSettingsProtectorException {
        KeyMasterWrapperState state = mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null);
        long handle = state.getHandle();
        byte[] nonce = state.getData();
        byte[] encryptedData = new byte[0];
        KeyMasterWrapperReturnCode returnCode = state.getReturnCode();
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            processLogLineThenThrow("AES encrypt begin res = " + returnCode);
        }

        encryptedData = concatenateByteArrays(encryptedData, nonce);

        state = mKeyMasterWrapperServiceManager.update(handle, plainData);
        returnCode = state.getReturnCode();
        if (state.getData() != null) {
            encryptedData = concatenateByteArrays(encryptedData, state.getData());
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            mKeyMasterWrapperServiceManager.abort(handle);
            processLogLineThenThrow("AES encrypt update res = " + returnCode);
        }

        state = mKeyMasterWrapperServiceManager.finish(handle, null);
        returnCode = state.getReturnCode();
        if (state.getData() != null) {
            encryptedData = concatenateByteArrays(encryptedData, state.getData());
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            processLogLineThenThrow("AES encrypt finish res = " + returnCode);
        }

        return encryptedData;
    }

    private byte[] decrypt(byte[] encryptedData)
            throws RemoteException, UserSettingsProtectorException {
        byte[] nonce = new byte[IV_SIZE_AES_CBC_BYTES];
        System.arraycopy(encryptedData, 0, nonce, 0, 16);
        byte[] data = new byte[encryptedData.length - IV_SIZE_AES_CBC_BYTES];
        System.arraycopy(encryptedData, IV_SIZE_AES_CBC_BYTES, data, 0, data.length);

        KeyMasterWrapperState state = mKeyMasterWrapperServiceManager.begin(AES, DECRYPT, nonce);
        long handle = state.getHandle();
        KeyMasterWrapperReturnCode returnCode = state.getReturnCode();
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            processLogLineThenThrow("AES decrypt begin res = " + returnCode);
        }

        state = mKeyMasterWrapperServiceManager.update(handle, data);
        returnCode = state.getReturnCode();
        byte[] decryptedData = new byte[0];
        if (state.getData() != null) {
            decryptedData = concatenateByteArrays(decryptedData, state.getData());
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            mKeyMasterWrapperServiceManager.abort(handle);
            processLogLineThenThrow("AES decrypt update res = " + returnCode);
        }

        state = mKeyMasterWrapperServiceManager.finish(handle, null);
        returnCode = state.getReturnCode();
        if (state.getData() != null) {
            decryptedData = concatenateByteArrays(decryptedData, state.getData());
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            processLogLineThenThrow("AES decrypt finish res = " + returnCode);
        }

        return decryptedData;
    }
}
