/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.io.IOException;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableEntryException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AndroidKeyStoreWrapper.class, KeyGenParameterSpec.Builder.class})
public class AndroidKeyStoreWrapperUnitTest {
    private AndroidKeyStoreWrapper androidKeyStoreWrapper;
    @Mock private KeyStore mKeyStore;
    @Mock private KeyPairGenerator mKeyPairGenerator;
    @Mock private KeyPair mKeyPair;
    @Mock private KeyGenParameterSpec.Builder mKeyGenParameterSpec;
    @Mock private KeyStore.PrivateKeyEntry mEntry;
    @Mock private Certificate mCertificate;
    @Mock private PublicKey mPublicKey;
    @Mock private Key mKey;
    @Mock private Signature mSignature;

    @Before
    public void init()
            throws CertificateException, NoSuchAlgorithmException, KeyStoreException, IOException {
        mockStatic(KeyStore.class);
        mockStatic(Signature.class);
        mock(KeyGenParameterSpec.Builder.class);
        when(KeyStore.getInstance("AndroidKeyStore")).thenReturn(mKeyStore);
        androidKeyStoreWrapper = new AndroidKeyStoreWrapper();
    }

    @Test
    public void generateRSAKeyPair() throws Exception {
        mockStatic(KeyPairGenerator.class);
        when(KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, "AndroidKeyStore"))
                .thenReturn(mKeyPairGenerator);
        doNothing().when(mKeyPairGenerator).initialize(any(KeyGenParameterSpec.class));
        whenNew(KeyGenParameterSpec.Builder.class)
                .withAnyArguments()
                .thenReturn(mKeyGenParameterSpec);
        when(mKeyGenParameterSpec.setKeySize(2048)).thenReturn(mKeyGenParameterSpec);
        when(mKeyGenParameterSpec.setDigests(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mKeyGenParameterSpec);
        when(mKeyGenParameterSpec.setSignaturePaddings(anyString()))
                .thenReturn(mKeyGenParameterSpec);
        when(mKeyGenParameterSpec.setEncryptionPaddings(anyString()))
                .thenReturn(mKeyGenParameterSpec);
        when(mKeyPairGenerator.generateKeyPair()).thenReturn(mKeyPair);
        String alias = "test";
        assertEquals(Boolean.TRUE, androidKeyStoreWrapper.generateRSAKeyPair(alias));
    }

    @Test
    public void generateRSAKeyPairNoSuchAlgorithmException()
            throws NoSuchProviderException, NoSuchAlgorithmException {
        mockStatic(KeyPairGenerator.class);
        when(KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, "AndroidKeyStore"))
                .thenThrow(NoSuchAlgorithmException.class);
        String alias = "test";
        assertEquals(Boolean.FALSE, androidKeyStoreWrapper.generateRSAKeyPair(alias));
    }

    @Test
    public void getRSAKeyPairGetEntryException()
            throws UnrecoverableEntryException, NoSuchAlgorithmException, KeyStoreException {
        String alias = "test";
        when(mKeyStore.getEntry(alias, null)).thenThrow(UnrecoverableEntryException.class);
        assertEquals(null, androidKeyStoreWrapper.getRSAKeyPair(alias));
    }

    @Test
    public void getRSAKeyPair()
            throws UnrecoverableEntryException, NoSuchAlgorithmException, KeyStoreException {
        String alias = "test";
        when(mKeyStore.getEntry(alias, null)).thenReturn(mEntry);
        when(mKeyStore.getCertificate(alias)).thenReturn(mCertificate);
        when(mCertificate.getPublicKey()).thenReturn(mPublicKey);
        assertNotEquals(null, androidKeyStoreWrapper.getRSAKeyPair(alias));
    }

    @Test
    public void getRSAKeyPairCertException()
            throws UnrecoverableEntryException, NoSuchAlgorithmException, KeyStoreException {
        String alias = "test";
        when(mKeyStore.getEntry(alias, null)).thenReturn(mEntry);
        when(mKeyStore.getCertificate(alias)).thenThrow(KeyStoreException.class);
        assertEquals(null, androidKeyStoreWrapper.getRSAKeyPair(alias));
    }

    @Test
    public void getRSAKeyPairNotInstanceOfPrivateKeyEntry() {
        String alias = "test";
        assertEquals(null, androidKeyStoreWrapper.getRSAKeyPair(alias));
    }

    @Test
    public void isKeyEntry() throws KeyStoreException {
        String alias = "test";
        when(mKeyStore.isKeyEntry(alias)).thenReturn(Boolean.TRUE);
        assertEquals(Boolean.TRUE, androidKeyStoreWrapper.isKeyEntry(alias));
    }

    @Test
    public void isKeyEntryException() throws KeyStoreException {
        String alias = "test";
        when(mKeyStore.isKeyEntry(alias)).thenThrow(KeyStoreException.class);
        assertEquals(Boolean.FALSE, androidKeyStoreWrapper.isKeyEntry(alias));
    }

    @Test
    public void storeCertChain()
            throws UnrecoverableKeyException, NoSuchAlgorithmException, KeyStoreException {
        String alias = "test";
        Certificate[] chain = new Certificate[2];
        when(mKeyStore.getKey(alias, null)).thenReturn(mKey);
        doNothing().when(mKeyStore).setKeyEntry(alias, mKey, null, chain);
        assertEquals(Boolean.TRUE, androidKeyStoreWrapper.storeCertChain(alias, chain));
    }

    @Test
    public void storeCertChainStoreCertChainException()
            throws UnrecoverableKeyException, NoSuchAlgorithmException, KeyStoreException {
        String alias = "test";
        Certificate[] chain = new Certificate[2];
        when(mKeyStore.getKey(alias, null)).thenThrow(KeyStoreException.class);
        assertEquals(Boolean.FALSE, androidKeyStoreWrapper.storeCertChain(alias, chain));
    }

    @Test
    public void validateCertificateAgainstPrivateKey()
            throws NoSuchAlgorithmException, KeyStoreException, UnrecoverableEntryException,
                    SignatureException {
        String alias = "test";
        Certificate cert = mock(Certificate.class);
        when(mKeyStore.getEntry(alias, null)).thenReturn(mEntry);
        when(mKeyStore.getCertificate(alias)).thenReturn(mCertificate);
        when(mCertificate.getPublicKey()).thenReturn(mPublicKey);
        when(Signature.getInstance("SHA256withRSA")).thenReturn(mSignature);
        when(mSignature.verify(mSignature.sign())).thenReturn(Boolean.TRUE);
        assertEquals(
                Boolean.TRUE,
                androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(alias, cert));
    }

    @Test
    public void validateCertificateAgainstPrivateKeyNoSuchAlgorithmException()
            throws NoSuchAlgorithmException {
        String alias = "test";
        Certificate cert = mock(Certificate.class);
        when(Signature.getInstance("SHA256withRSA")).thenThrow(NoSuchAlgorithmException.class);
        assertEquals(
                Boolean.FALSE,
                androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(alias, cert));
    }

    @Test
    public void getCertificateChain() throws KeyStoreException {
        Certificate cert = mock(Certificate.class);
        Certificate[] arrayCert = new Certificate[] {cert, cert};
        String alias = "test";
        when(mKeyStore.getCertificateChain(alias)).thenReturn(arrayCert);
        assertNotEquals(0, androidKeyStoreWrapper.getCertificateChain(alias).size());
    }

    @Test
    public void getCertificateChainKeyStoreException() throws KeyStoreException {
        String alias = "test";
        when(mKeyStore.getCertificateChain(alias)).thenThrow(KeyStoreException.class);
        assertEquals(0, androidKeyStoreWrapper.getCertificateChain(alias).size());
    }

    @Test
    public void exportCertificate() throws KeyStoreException {
        Certificate certificate = mock(Certificate.class);
        String alias = "test";
        when(mKeyStore.getCertificate(alias)).thenReturn(certificate);
        assertEquals(certificate, androidKeyStoreWrapper.exportCertificate(alias));
    }

    @Test
    public void exportCertificateKeyStoreException() throws KeyStoreException {
        String alias = "test";
        when(mKeyStore.getCertificate(alias)).thenThrow(KeyStoreException.class);
        assertEquals(null, androidKeyStoreWrapper.exportCertificate(alias));
    }
}
