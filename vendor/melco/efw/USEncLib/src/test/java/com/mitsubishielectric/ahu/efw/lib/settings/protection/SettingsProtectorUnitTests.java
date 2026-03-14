/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.settings.protection;

import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.AES;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.ENCRYPT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    SettingsProtector.class,
    KeyMasterWrapperServiceManager.class,
    KeyGenerator.class,
    KeyMasterWrapperState.class,
    Cipher.class
})
public class SettingsProtectorUnitTests {
    private SettingsProtector mSettingsProtector;
    @Mock IBinder mIBinder;
    @Mock KeyMasterWrapperServiceManager mKeyMasterWrapperServiceManager;
    @Mock KeyGenerator mKeyGenerator;
    @Mock SecretKey mSecretKey;
    @Mock KeyMasterWrapperState mKeyMasterWrapperState;
    @Mock Cipher mCipher;

    @Before
    public void init() {
        mockStatic(KeyMasterWrapperState.class);
        mockStatic(KeyMasterWrapperServiceManager.class);
        mockStatic(KeyGenerator.class);
        mockStatic(Cipher.class);
        when(KeyMasterWrapperServiceManager.getInstance())
                .thenReturn(mKeyMasterWrapperServiceManager);
        mSettingsProtector = new SettingsProtector(mIBinder);
    }

    @Test
    public void wrapNF()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchAlgorithmException, NoSuchPaddingException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] userSettings = "test".getBytes();
        when(KeyGenerator.getInstance("AES")).thenReturn(mKeyGenerator);
        when(mKeyGenerator.generateKey()).thenReturn(mSecretKey);
        when(mSecretKey.getEncoded()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(handle, nonce))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenReturn(mCipher);
        when(mCipher.doFinal(userSettings)).thenReturn("test".getBytes());
        mSettingsProtector.wrap(userSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void wrapException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchAlgorithmException, NoSuchPaddingException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] userSettings = "test".getBytes();
        when(KeyGenerator.getInstance("AES")).thenReturn(mKeyGenerator);
        when(mKeyGenerator.generateKey()).thenReturn(mSecretKey);
        when(mSecretKey.getEncoded()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(handle, nonce))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenThrow(NoSuchAlgorithmException.class);
        mSettingsProtector.wrap(userSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void wrapBeginException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchAlgorithmException, NoSuchPaddingException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] userSettings = "test".getBytes();
        when(KeyGenerator.getInstance("AES")).thenReturn(mKeyGenerator);
        when(mKeyGenerator.generateKey()).thenReturn(mSecretKey);
        when(mSecretKey.getEncoded()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenReturn(KeyMasterWrapperReturnCode.INTERNAL_ERROR);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(handle, nonce))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        mSettingsProtector.wrap(userSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void wrapUpdateException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchAlgorithmException, NoSuchPaddingException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] userSettings = "test".getBytes();
        when(KeyGenerator.getInstance("AES")).thenReturn(mKeyGenerator);
        when(mKeyGenerator.generateKey()).thenReturn(mSecretKey);
        when(mSecretKey.getEncoded()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count == 1) {
                                    return KeyMasterWrapperReturnCode.INTERNAL_ERROR;
                                }
                                count++;
                                return KeyMasterWrapperReturnCode.OK;
                            }
                        });
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(handle, nonce))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        mSettingsProtector.wrap(userSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void wrapFinishException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchAlgorithmException, NoSuchPaddingException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] userSettings = "test".getBytes();
        when(KeyGenerator.getInstance("AES")).thenReturn(mKeyGenerator);
        when(mKeyGenerator.generateKey()).thenReturn(mSecretKey);
        when(mSecretKey.getEncoded()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.begin(AES, ENCRYPT, null))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count == 2) {
                                    return KeyMasterWrapperReturnCode.INTERNAL_ERROR;
                                }
                                count++;
                                return KeyMasterWrapperReturnCode.OK;
                            }
                        });
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(handle, nonce))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        mSettingsProtector.wrap(userSettings);
    }

    @Test
    public void unwrapNF()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] protectedUserSettings =
                "nc163iqkbca3gxxjk2j7vr3ua7gda1sojj0crgn9zn2lqpu0xjey0ni00pk1w2f6ngqxxq9hp7vt"
                        .getBytes();
        when(mKeyMasterWrapperServiceManager.begin(eq(AES), eq(DECRYPT), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(eq(handle), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenReturn(mCipher);
        when(mCipher.doFinal(any(byte[].class))).thenReturn("test".getBytes());
        mSettingsProtector.unwrap(protectedUserSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void unwrapException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] protectedUserSettings =
                "nc163iqkbca3gxxjk2j7vr3ua7gda1sojj0crgn9zn2lqpu0xjey0ni00pk1w2f6ngqxxq9hp7vt"
                        .getBytes();
        when(mKeyMasterWrapperServiceManager.begin(eq(AES), eq(DECRYPT), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode()).thenReturn(KeyMasterWrapperReturnCode.OK);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(eq(handle), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenThrow(NoSuchAlgorithmException.class);
        mSettingsProtector.unwrap(protectedUserSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void unwrapBeginException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] protectedUserSettings =
                "nc163iqkbca3gxxjk2j7vr3ua7gda1sojj0crgn9zn2lqpu0xjey0ni00pk1w2f6ngqxxq9hp7vt"
                        .getBytes();
        when(mKeyMasterWrapperServiceManager.begin(eq(AES), eq(DECRYPT), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenReturn(KeyMasterWrapperReturnCode.INTERNAL_ERROR);
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(eq(handle), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenReturn(mCipher);
        when(mCipher.doFinal(any(byte[].class))).thenReturn("test".getBytes());
        mSettingsProtector.unwrap(protectedUserSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void unwrapUpdateException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] protectedUserSettings =
                "nc163iqkbca3gxxjk2j7vr3ua7gda1sojj0crgn9zn2lqpu0xjey0ni00pk1w2f6ngqxxq9hp7vt"
                        .getBytes();
        when(mKeyMasterWrapperServiceManager.begin(eq(AES), eq(DECRYPT), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count == 1) {
                                    return KeyMasterWrapperReturnCode.INTERNAL_ERROR;
                                }
                                count++;
                                return KeyMasterWrapperReturnCode.OK;
                            }
                        });
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(eq(handle), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenReturn(mCipher);
        when(mCipher.doFinal(any(byte[].class))).thenReturn("test".getBytes());
        mSettingsProtector.unwrap(protectedUserSettings);
    }

    @Test(expected = SettingsProtector.UserSettingsProtectorException.class)
    public void unwrapFinishException()
            throws SettingsProtector.UserSettingsProtectorException, RemoteException,
                    NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException,
                    IllegalBlockSizeException {
        long handle = 1;
        byte[] nonce = "test".getBytes();
        byte[] protectedUserSettings =
                "nc163iqkbca3gxxjk2j7vr3ua7gda1sojj0crgn9zn2lqpu0xjey0ni00pk1w2f6ngqxxq9hp7vt"
                        .getBytes();
        when(mKeyMasterWrapperServiceManager.begin(eq(AES), eq(DECRYPT), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperState.getHandle()).thenReturn(handle);
        when(mKeyMasterWrapperState.getReturnCode())
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count == 2) {
                                    return KeyMasterWrapperReturnCode.INTERNAL_ERROR;
                                }
                                count++;
                                return KeyMasterWrapperReturnCode.OK;
                            }
                        });
        when(mKeyMasterWrapperState.getData()).thenReturn(nonce);
        when(mKeyMasterWrapperServiceManager.update(eq(handle), any(byte[].class)))
                .thenReturn(mKeyMasterWrapperState);
        when(mKeyMasterWrapperServiceManager.finish(handle, null))
                .thenReturn(mKeyMasterWrapperState);
        when(Cipher.getInstance("AES/GCM/NoPadding")).thenReturn(mCipher);
        when(mCipher.doFinal(any(byte[].class))).thenReturn("test".getBytes());
        mSettingsProtector.unwrap(protectedUserSettings);
    }
}
