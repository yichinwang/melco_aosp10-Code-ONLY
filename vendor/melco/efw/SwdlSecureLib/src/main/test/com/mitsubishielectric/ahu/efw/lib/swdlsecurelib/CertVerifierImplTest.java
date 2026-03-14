/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CertVerifierImplTest {

    InputStream certInputStream = new ByteArrayInputStream(new byte[] {0, 1, 2});

    @Mock InputStream mockCertInputStream;

    @Mock ICertProviderWrapper mockCertProviderWrapper;

    @Test
    public void verifyCertificateReturnSuccess() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.SUCCESS, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void verifyCertificateReturnCertExpiredError() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenReturn(SwdlErrorCode.CERT_EXPIRED);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.CERT_EXPIRED, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void verifyCertificateReturnOtherError() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenReturn(SwdlErrorCode.OTHER_ERROR);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void verifyCertificateThrowNullPointerExc() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenThrow(new NullPointerException(""));

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void verifyCertificateThrowRemoteExc() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenThrow(new RemoteException(""));

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void finishThrowRemoteExc() throws RemoteException {
        when(mockCertProviderWrapper.verifyCertificate(any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.SUCCESS, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void initThrowRemoteExc() throws RemoteException {
        willThrow(new RemoteException()).given(mockCertProviderWrapper).init(MelcoCertType.MCPU);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void initThrowNullPointerExc() throws RemoteException {
        willThrow(new NullPointerException())
                .given(mockCertProviderWrapper)
                .init(MelcoCertType.MCPU);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(certInputStream));
    }

    @Test
    public void verifyCertReadCertError() throws IOException {
        when(mockCertInputStream.read(any(byte[].class))).thenReturn(-1);

        CertVerifierImpl certVerifier =
                new CertVerifierImpl(mockCertProviderWrapper, MelcoCertType.MCPU);

        assertEquals(SwdlErrorCode.OTHER_ERROR, certVerifier.verifyCert(mockCertInputStream));
    }
}
