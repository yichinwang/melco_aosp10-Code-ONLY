/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

@RunWith(MockitoJUnitRunner.class)
public class SecurePackageDecryptorTest {

    @Mock IDecryptor mockFwekDecryptor;

    @Mock IDecryptor mockPackageDecryptor;

    @Mock InputStream mockEncDataInStream;

    @Mock ByteArrayOutputStream mockDecDataOutStream;

    @Test
    public void decryptPackageNormalFlow() {
        when(mockPackageDecryptor.decrypt(
                        any(InputStream.class), any(OutputStream.class), anyLong(), anyLong()))
                .thenReturn(SwdlErrorCode.SUCCESS);

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.SUCCESS,
                securePackageDecryptor.decryptPackage(
                        mockEncDataInStream,
                        mockDecDataOutStream,
                        0,
                        32,
                        new byte[32],
                        new byte[16]));
    }

    @Test
    public void decryptPackageError() {
        when(mockPackageDecryptor.decrypt(
                        any(InputStream.class), any(OutputStream.class), anyLong(), anyLong()))
                .thenReturn(SwdlErrorCode.OTHER_ERROR);

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageDecryptor.decryptPackage(
                        mockEncDataInStream,
                        mockDecDataOutStream,
                        0,
                        32,
                        new byte[32],
                        new byte[16]));
    }

    @Test
    public void decryptFwekNormalFlow() {
        byte[] key = new byte[32];
        byte[] iv = new byte[16];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[48]);
                                return SwdlErrorCode.SUCCESS;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.SUCCESS,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }

    @Test
    public void swdlKeyNotInstalled() {
        byte[] key = new byte[32];
        byte[] iv = new byte[16];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[48]);
                                return SwdlErrorCode.KEY_NOT_INSTALLED;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.KEY_NOT_INSTALLED,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }

    @Test
    public void fwekDecryptError() {
        byte[] key = new byte[32];
        byte[] iv = new byte[16];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[48]);
                                return SwdlErrorCode.OTHER_ERROR;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }

    @Test
    public void emptyIv() {
        byte[] key = new byte[32];
        byte[] iv = new byte[0];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[48]);
                                return SwdlErrorCode.SUCCESS;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }

    @Test
    public void emptyKey() {
        byte[] key = new byte[0];
        byte[] iv = new byte[16];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[48]);
                                return SwdlErrorCode.SUCCESS;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }

    @Test
    public void emptyRawFwekAndIv() {
        byte[] key = new byte[32];
        byte[] iv = new byte[16];

        doAnswer(
                        new Answer() {
                            @Override
                            public Object answer(InvocationOnMock invocation) throws Throwable {
                                OutputStream outputStream =
                                        (OutputStream) invocation.getArguments()[1];
                                outputStream.write(new byte[0]);
                                return SwdlErrorCode.SUCCESS;
                            }
                        })
                .when(mockFwekDecryptor)
                .decrypt(any(InputStream.class), any(OutputStream.class), anyLong(), anyLong());

        SecurePackageDecryptor securePackageDecryptor =
                new SecurePackageDecryptor(mockFwekDecryptor, mockPackageDecryptor);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageDecryptor.decryptFwek(mockEncDataInStream, 0, 48, key, iv));
    }
}
