/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ByteArrayInputStream.class, SignatureVerifier.class})
public class SignatureVerifierTest {
    private SignatureVerifier signatureVerifier;

    @Mock private CertificateFactory certificateFactoryMock;
    @Mock private Signature mSignMock;

    @Before
    public void init() throws CertificateException, NoSuchAlgorithmException {
        mockStatic(Signature.class);
        mockStatic(CertificateFactory.class);
        signatureVerifier = new SignatureVerifier();
        when(Signature.getInstance("SHA256withRSA")).thenReturn(mSignMock);
        when(CertificateFactory.getInstance("X.509")).thenReturn(certificateFactoryMock);
        Whitebox.setInternalState(signatureVerifier, "mSign", mSignMock);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void beginNormalFlow() throws Exception {
        byte[] certData = "test".getBytes();
        X509Certificate cert = mock(X509Certificate.class);
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.CERT, certData);
        when(certificateFactoryMock.generateCertificate(any(InputStream.class))).thenReturn(cert);
        doNothing().when(mSignMock).initVerify(cert);
        signatureVerifier.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void beginErrorFlowGenerateCertificat() throws Exception {
        byte[] certData = "test".getBytes();
        X509Certificate cert = mock(X509Certificate.class);
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.CERT, certData);
        when(certificateFactoryMock.generateCertificate(any(InputStream.class)))
                .thenThrow(new CertificateException());
        doNothing().when(mSignMock).initVerify(cert);
        signatureVerifier.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void beginErrorFlowGetInstance() throws Exception {
        byte[] certData = "test".getBytes();
        X509Certificate cert = mock(X509Certificate.class);
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.CERT, certData);
        when(CertificateFactory.getInstance("X.509")).thenThrow(new CertificateException());
        doNothing().when(mSignMock).initVerify(cert);
        signatureVerifier.begin(params);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test(expected = CryptoOperationException.class)
    public void beginErrorFlowInitVerify() throws Exception {
        byte[] certData = "test".getBytes();
        X509Certificate cert = mock(X509Certificate.class);
        Map<ParamType, byte[]> params = new HashMap<>();
        params.put(ParamType.CERT, certData);
        when(certificateFactoryMock.generateCertificate(any(InputStream.class))).thenReturn(cert);
        doThrow(new InvalidKeyException()).when(mSignMock).initVerify(cert);
        signatureVerifier.begin(params);
    }

    @Test
    public void updateNormalFlow() throws CryptoOperationException {
        byte[] certData = "test".getBytes();
        byte[] result = new byte[0];
        assertArrayEquals(result, signatureVerifier.update(certData, 0, 0));
    }

    @Test(expected = CryptoOperationException.class)
    public void updateErrorFlow() throws CryptoOperationException, SignatureException {
        byte[] certData = "test".getBytes();
        byte[] result = new byte[0];
        doThrow(new SignatureException()).when(mSignMock).update(certData, 0, 0);
        assertArrayEquals(result, signatureVerifier.update(certData, 0, 0));
    }

    @Test
    public void finishNormalFlow() throws CryptoOperationException, SignatureException {
        byte[] certData = "test".getBytes();

        when(mSignMock.verify(certData)).thenReturn(Boolean.TRUE);
        assertEquals(0, signatureVerifier.finish(certData, 0));
    }

    @Test(expected = CryptoOperationException.class)
    public void finishErrorFlowVerify() throws CryptoOperationException, SignatureException {
        byte[] certData = "test".getBytes();
        when(mSignMock.verify(certData)).thenThrow(new SignatureException());
        assertEquals(0, signatureVerifier.finish(certData, 0));
    }

    @Test(expected = CryptoOperationException.class)
    public void finishErrorFlow() throws CryptoOperationException {
        byte[] certData = "test".getBytes();
        assertEquals(0, signatureVerifier.finish(certData, 0));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void abortNormalFlow() {
        signatureVerifier.abort();
    }
}
