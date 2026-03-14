/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.KeyManagementException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DecryptorImplTest {

    @Mock ICrypto mockCipher;

    @Mock InputStream mockEncDataInputStream;

    InputStream encDataInputStream =
            new ByteArrayInputStream(new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
    OutputStream decDataOutputStream = new ByteArrayOutputStream();

    @Test
    public void decryptNormalFlow() throws RemoteException, CryptoOperationException {
        when(mockCipher.update(any(byte[].class), anyInt(), anyInt())).thenReturn(new byte[10]);
        when(mockCipher.finish(any(byte[].class), anyInt())).thenReturn(10);

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        decryptor.setIv(new byte[10]);
        decryptor.setKey(new byte[10]);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void beginThrowKeyManagementExc()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        willThrow(new KeyManagementException())
                .given(mockCipher)
                .begin(ArgumentMatchers.<ParamType, byte[]>anyMap());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.KEY_NOT_INSTALLED,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void beginThrowCryptoOperationExc()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        willThrow(new CryptoOperationException(""))
                .given(mockCipher)
                .begin(ArgumentMatchers.<ParamType, byte[]>anyMap());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void beginThrowRemoteExc()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        willThrow(new RemoteException())
                .given(mockCipher)
                .begin(ArgumentMatchers.<ParamType, byte[]>anyMap());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void beginThrowNullPointerExc()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        willThrow(new NullPointerException())
                .given(mockCipher)
                .begin(ArgumentMatchers.<ParamType, byte[]>anyMap());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void updateThrowCryptoOperationExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.update(any(byte[].class), anyInt(), anyInt()))
                .thenThrow(new CryptoOperationException(""));

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void updateThrowRemoteExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.update(any(byte[].class), anyInt(), anyInt()))
                .thenThrow(new RemoteException());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void updateThrowNullPointerExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.update(any(byte[].class), anyInt(), anyInt()))
                .thenThrow(new NullPointerException());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void finishThrowNullPointerExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.finish(any(byte[].class), anyInt())).thenThrow(new NullPointerException());

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void finishThrowCryptoOperationExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.finish(any(byte[].class), anyInt()))
                .thenThrow(new CryptoOperationException(""));

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void finishThrowRemoteExc() throws RemoteException, CryptoOperationException {
        when(mockCipher.finish(any(byte[].class), anyInt()))
                .thenThrow(new CryptoOperationException(""));

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 5));
    }

    @Test
    public void wrongDataOffset() {
        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        decryptor.setIv(new byte[10]);
        decryptor.setKey(new byte[10]);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 20, 5));
    }

    @Test
    public void wrongDataSize() throws RemoteException, CryptoOperationException {
        when(mockCipher.update(any(byte[].class), anyInt(), anyInt())).thenReturn(new byte[10]);
        when(mockCipher.finish(any(byte[].class), anyInt())).thenReturn(10);

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        decryptor.setIv(new byte[10]);
        decryptor.setKey(new byte[10]);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 50));
    }

    @Test
    public void dataSizeIsNull() throws RemoteException, CryptoOperationException {
        when(mockCipher.finish(any(byte[].class), anyInt())).thenReturn(10);

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        decryptor.setIv(new byte[10]);
        decryptor.setKey(new byte[10]);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                decryptor.decrypt(encDataInputStream, decDataOutputStream, 0, 0));
    }

    @Test
    public void decryptLargeData() throws RemoteException, CryptoOperationException, IOException {
        when(mockEncDataInputStream.read(any(byte[].class), anyInt(), anyInt())).thenReturn(10000);

        when(mockCipher.update(any(byte[].class), anyInt(), anyInt())).thenReturn(new byte[1000]);
        when(mockCipher.finish(any(byte[].class), anyInt())).thenReturn(10);

        DecryptorImpl decryptor = new DecryptorImpl(mockCipher);
        decryptor.setIv(new byte[10]);
        decryptor.setKey(new byte[10]);

        assertEquals(
                SwdlErrorCode.SUCCESS,
                decryptor.decrypt(mockEncDataInputStream, decDataOutputStream, 0, 10000));
    }
}
