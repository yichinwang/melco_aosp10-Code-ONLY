/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SecurePackageVerifierTest {

    @Mock ICertVerifier mockCertVerifier;

    @Mock ISignVerifier mockSignVerifier;

    @Mock InputStream mockSignInputStream;

    @Mock InputStream mockCertInputStream;

    @Mock InputStream mockDataInputStream;

    @Test
    public void verifyDataNormalFlow() {
        when(mockSignVerifier.verifyData(
                        any(InputStream.class), any(InputStream.class), any(InputStream.class)))
                .thenReturn(SwdlErrorCode.SUCCESS);

        SecurePackageVerifier securePackageVerifier =
                new SecurePackageVerifier(mockCertVerifier, mockSignVerifier);

        assertEquals(
                SwdlErrorCode.SUCCESS,
                securePackageVerifier.verifyData(
                        mockSignInputStream, mockCertInputStream, mockDataInputStream));
    }

    @Test
    public void verifyCertError() {
        when(mockCertVerifier.verifyCert(any(InputStream.class)))
                .thenReturn(SwdlErrorCode.CERT_EXPIRED);

        SecurePackageVerifier securePackageVerifier =
                new SecurePackageVerifier(mockCertVerifier, mockSignVerifier);

        assertEquals(
                SwdlErrorCode.CERT_EXPIRED, securePackageVerifier.verifyCert(mockCertInputStream));
    }

    @Test
    public void verifyDataError() {
        when(mockSignVerifier.verifyData(
                        any(InputStream.class), any(InputStream.class), any(InputStream.class)))
                .thenReturn(SwdlErrorCode.OTHER_ERROR);

        SecurePackageVerifier securePackageVerifier =
                new SecurePackageVerifier(mockCertVerifier, mockSignVerifier);

        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                securePackageVerifier.verifyData(
                        mockSignInputStream, mockCertInputStream, mockDataInputStream));
    }
}
