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
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SignVerifierImplTest {

    @Mock ICrypto mockVerifier;

    @Mock InputStream mockCertInputStream;

    @Mock InputStream mockSignInputStream;

    InputStream signInputStream = new ByteArrayInputStream(new byte[] {0, 1, 2});
    InputStream certInputStream = new ByteArrayInputStream(new byte[] {0, 1, 2});
    InputStream dataToVerifyInputStream = new ByteArrayInputStream(new byte[] {0, 1, 2});

    @Test
    public void verifyDataNormalFlow() {
        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        assertEquals(
                SwdlErrorCode.SUCCESS,
                signVerifier.verifyData(signInputStream, certInputStream, dataToVerifyInputStream));
    }

    @Test
    public void beginThrowCryptoOperationExc()
            throws RemoteException, CryptoOperationException, KeyManagementException {
        willThrow(new CryptoOperationException(""))
                .given(mockVerifier)
                .begin(ArgumentMatchers.<ParamType, byte[]>anyMap());

        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                signVerifier.verifyData(signInputStream, certInputStream, dataToVerifyInputStream));
    }

    @Test
    public void updateThrowCryptoOperationExc() throws CryptoOperationException, RemoteException {
        when(mockVerifier.update(any(byte[].class), anyInt(), anyInt()))
                .thenThrow(new CryptoOperationException(""));

        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                signVerifier.verifyData(signInputStream, certInputStream, dataToVerifyInputStream));
    }

    @Test
    public void finishThrowCryptoOperationExc() throws CryptoOperationException, RemoteException {
        when(mockVerifier.finish(any(byte[].class), anyInt()))
                .thenThrow(new CryptoOperationException(""));

        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                signVerifier.verifyData(signInputStream, certInputStream, dataToVerifyInputStream));
    }

    @Test
    public void verifyDataCertReadError() throws IOException {
        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        when(mockCertInputStream.read(any(byte[].class))).thenReturn(-1);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                signVerifier.verifyData(
                        signInputStream, mockCertInputStream, dataToVerifyInputStream));
    }

    @Test
    public void verifyDataSignReadError() throws IOException {
        SignVerifierImpl signVerifier = new SignVerifierImpl(mockVerifier);

        when(mockSignInputStream.read(any(byte[].class))).thenReturn(-1);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                signVerifier.verifyData(
                        mockSignInputStream, certInputStream, dataToVerifyInputStream));
    }
}
