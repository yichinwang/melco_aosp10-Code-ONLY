/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({JCESigner.class})
public class JCESignerUnitTest {
    private JCESigner jceSigner;

    @Mock PrivateKey mPrivateKey;
    @Mock String sigAlgorithm;
    @Mock AlgorithmIdentifier mAlgorithmIdentifier;
    @Mock Signature mSignature;

    private static Map<String, AlgorithmIdentifier> ALGOS = new HashMap<>();

    static {
        ALGOS.put(
                "SHA256withRSA".toLowerCase(Locale.getDefault()),
                new AlgorithmIdentifier(new ASN1ObjectIdentifier("1.2.840.113549.1.1.11")));
        ALGOS.put(
                "SHA1withRSA".toLowerCase(Locale.getDefault()),
                new AlgorithmIdentifier(new ASN1ObjectIdentifier("1.2.840.113549.1.1.5")));
    }

    @Before
    public void init() throws InvalidKeyException, NoSuchAlgorithmException {
        mockStatic(Signature.class);
        when(Signature.getInstance("SHA256withRSA".toLowerCase(Locale.getDefault())))
                .thenReturn(mSignature);
        jceSigner = new JCESigner(mPrivateKey, "SHA256withRSA".toLowerCase(Locale.getDefault()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void getAlgorithmIdentifierIllegalArgumentException()
            throws InvalidKeyException, NoSuchAlgorithmException {
        jceSigner = new JCESigner(mPrivateKey, sigAlgorithm);
        assertEquals(mAlgorithmIdentifier, jceSigner.getAlgorithmIdentifier());
    }

    @Test
    public void getAlgorithmIdentifier() {
        assertEquals(
                ALGOS.get("SHA256withRSA".toLowerCase(Locale.getDefault())),
                jceSigner.getAlgorithmIdentifier());
    }

    @Test
    public void getOutputStream() {
        assertNotEquals(null, jceSigner.getOutputStream());
    }

    @Test
    public void getSignature() throws SignatureException {
        byte[] result = "test".getBytes();
        when(mSignature.sign()).thenReturn(result);
        assertEquals(result, jceSigner.getSignature());
    }

    @Test
    public void getSignatureSignatureException() throws SignatureException {
        byte[] result = "test".getBytes();
        when(mSignature.sign()).thenThrow(SignatureException.class);
        assertEquals(0, jceSigner.getSignature().length);
    }
}
