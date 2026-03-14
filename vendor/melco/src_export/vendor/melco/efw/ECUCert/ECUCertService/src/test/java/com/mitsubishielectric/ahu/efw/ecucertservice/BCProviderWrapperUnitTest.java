/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertArrayEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.bouncycastle.pkcs.jcajce.JcaPKCS10CertificationRequestBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({BCProviderWrapper.class, JCESigner.class, Base64.class})
public class BCProviderWrapperUnitTest {
    private BCProviderWrapper bcProviderWrapper;

    @Mock private JCESigner mJCESigner;
    @Mock private JcaPKCS10CertificationRequestBuilder mJcaPKCS10CertificationRequestBuilder;
    @Mock private X500Name mX500Name;
    @Mock private PKCS10CertificationRequest mPKCS10CertificationRequest;
    @Mock private StringWriter mStringWriter;
    @Mock private JcaPEMWriter mJcaPEMWriter;
    @Mock private Base64.Encoder mBase64Encoder;
    @Mock private KeyPair keyPair;

    @Before
    public void init() {
        mockStatic(Base64.class);
        bcProviderWrapper = new BCProviderWrapper();
    }

    @Test
    public void generateCSRTypeDER() throws Exception {
        CSRType csrType = CSRType.DER;
        String subjectName = "test";
        whenNew(JCESigner.class)
                .withArguments(keyPair.getPrivate(), "SHA256withRSA")
                .thenReturn(mJCESigner);
        whenNew(JcaPKCS10CertificationRequestBuilder.class)
                .withAnyArguments()
                .thenReturn(mJcaPKCS10CertificationRequestBuilder);
        whenNew(X500Name.class).withArguments(subjectName).thenReturn(mX500Name);
        when(mJcaPKCS10CertificationRequestBuilder.build(mJCESigner))
                .thenReturn(mPKCS10CertificationRequest);
        assertArrayEquals(
                mPKCS10CertificationRequest.getEncoded(),
                bcProviderWrapper.generateCSR(csrType, keyPair, subjectName));
    }

    @Test
    public void generateCSRTypePEM() throws Exception {
        CSRType csrType = CSRType.PEM;
        String subjectName = "test";
        String jcaPEMWriterResult = "JcaPEMWriter";
        byte[] csrByteArrResult = jcaPEMWriterResult.getBytes(StandardCharsets.UTF_8);
        whenNew(JCESigner.class)
                .withArguments(keyPair.getPrivate(), "SHA256withRSA")
                .thenReturn(mJCESigner);
        whenNew(JcaPKCS10CertificationRequestBuilder.class)
                .withAnyArguments()
                .thenReturn(mJcaPKCS10CertificationRequestBuilder);
        whenNew(X500Name.class).withArguments(subjectName).thenReturn(mX500Name);
        when(mJcaPKCS10CertificationRequestBuilder.build(mJCESigner))
                .thenReturn(mPKCS10CertificationRequest);
        whenNew(StringWriter.class).withNoArguments().thenReturn(mStringWriter);
        whenNew(JcaPEMWriter.class).withArguments(mStringWriter).thenReturn(mJcaPEMWriter);
        when(mStringWriter.toString()).thenReturn(jcaPEMWriterResult);
        assertArrayEquals(
                csrByteArrResult, bcProviderWrapper.generateCSR(csrType, keyPair, subjectName));
    }

    @Test
    public void generateCSRTypeDerBase64() throws Exception {
        CSRType csrType = CSRType.DER_BASE64;
        String subjectName = "test";
        String result = "result";
        whenNew(JCESigner.class)
                .withArguments(keyPair.getPrivate(), "SHA256withRSA")
                .thenReturn(mJCESigner);
        whenNew(JcaPKCS10CertificationRequestBuilder.class)
                .withAnyArguments()
                .thenReturn(mJcaPKCS10CertificationRequestBuilder);
        whenNew(X500Name.class).withArguments(subjectName).thenReturn(mX500Name);
        when(mJcaPKCS10CertificationRequestBuilder.build(mJCESigner))
                .thenReturn(mPKCS10CertificationRequest);
        when(Base64.getEncoder()).thenReturn(mBase64Encoder);
        when(mBase64Encoder.encodeToString(mPKCS10CertificationRequest.getEncoded()))
                .thenReturn(result);
        assertArrayEquals(
                result.getBytes(), bcProviderWrapper.generateCSR(csrType, keyPair, subjectName));
    }

    @Test
    public void generateCSRNoSuchAlgorithmException() throws Exception {
        CSRType csrType = CSRType.DER;
        String subjectName = "test";
        whenNew(JCESigner.class)
                .withArguments(keyPair.getPrivate(), "SHA256withRSA")
                .thenThrow(NoSuchAlgorithmException.class);
        assertArrayEquals(
                new byte[0], bcProviderWrapper.generateCSR(csrType, keyPair, subjectName));
    }
}
