/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import android.os.SystemProperties;
import android.security.keystore.KeyGenParameterSpec;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.Base64;
import java.util.Objects;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;

/**
 * Tests for MelcoSecurityPL class
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
        Cipher.class,
        MelcoPL.class,
        MelcoSecurityPL.class,
        MessageDigest.class,
        KeyGenerator.class,
        KeyGenParameterSpec.class,
        KeyStore.class,
        ECUCertAliasServiceManager.class,
        SystemProperties.class,
        CertificateFactory.class,
        ExtSrvManager.class
})
public class MelcoSecurityPLTest {
    @Mock private ExtSrvManager mockExtSrvManager;
    @Mock private Base64.Encoder mockBase64Encoder;
    @Mock private Base64.Decoder mockBase64Decoder;
    @Mock private Certificate mockCertificate;
    @Mock private FileInputStream mockFileInputStream;
    @Mock private FileOutputStream mockFileOutputStream;
    @Mock private File mockFile;

    private KeyStore mockKeyStore = PowerMockito.mock(KeyStore.class);
    private KeyStore.PrivateKeyEntry mockPrivateKeyEntry = PowerMockito.mock(KeyStore.PrivateKeyEntry.class);
    private Signature mockSignature = PowerMockito.mock(Signature.class);
    private MessageDigest mockMessageDigest = PowerMockito.mock(MessageDigest.class);
    private KeyGenerator mockKeyGenerator = PowerMockito.mock(KeyGenerator.class);
    private KeyGenParameterSpec.Builder mockBuilder = PowerMockito.mock(KeyGenParameterSpec.Builder.class);
    private Cipher mockCipher = PowerMockito.mock(Cipher.class);
    private CertificateFactory mockCertificateFactory = PowerMockito.mock(CertificateFactory.class);


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ECUCertAliasServiceManager.class);
        PowerMockito.mockStatic(KeyStore.class);
        PowerMockito.mockStatic(Base64.class);
        PowerMockito.mockStatic(Signature.class);
        PowerMockito.mockStatic(MessageDigest.class);
        PowerMockito.mockStatic(KeyGenerator.class);
        PowerMockito.mockStatic(Cipher.class);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(SystemProperties.class);
        PowerMockito.mockStatic(CertificateFactory.class);
        PowerMockito.mockStatic(ExtSrvManager.class);

        PowerMockito.when(KeyStore.getInstance(anyString())).thenReturn(mockKeyStore);
        PowerMockito.when(KeyGenerator.getInstance(anyString(), anyString())).thenReturn(mockKeyGenerator);
        PowerMockito.whenNew(KeyGenParameterSpec.Builder.class).withAnyArguments().thenReturn(mockBuilder);
        PowerMockito.when(Base64.getEncoder()).thenReturn(mockBase64Encoder);
        PowerMockito.when(Signature.getInstance(anyString())).thenReturn(mockSignature);
        PowerMockito.when(MessageDigest.getInstance(anyString())).thenReturn(mockMessageDigest);
        PowerMockito.when(Cipher.getInstance(anyString())).thenReturn(mockCipher);
        PowerMockito.when(CertificateFactory.getInstance(anyString())).thenReturn(mockCertificateFactory);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mockExtSrvManager);
    }

    @Test
    public void getKeyAliasThrowRemoteException() throws Exception {
        ECUCertAliasServiceManager mockEcuCertAliasServiceManager = mock(ECUCertAliasServiceManager.class);
        PowerMockito.when(ECUCertAliasServiceManager.getInstance()).thenReturn(mockEcuCertAliasServiceManager);
        when(mockEcuCertAliasServiceManager.getKeyAlias(Const.WIFI_PACKAGE)).thenThrow(new RemoteException());
        String alias = MelcoSecurityPL.getKeyAlias();
        assertNull(alias);
    }

    @Test
    public void getKeyAlias() throws Exception {
        ECUCertAliasServiceManager mockEcuCertAliasServiceManager = mock(ECUCertAliasServiceManager.class);
        PowerMockito.when(ECUCertAliasServiceManager.getInstance()).thenReturn(mockEcuCertAliasServiceManager);
        when(mockEcuCertAliasServiceManager.getKeyAlias(Const.WIFI_PACKAGE)).thenReturn("mockAlias");
        String alias = MelcoSecurityPL.getKeyAlias();
        assertNotNull(alias);
    }

    @Test
    public void getX509CertificateChainSize() throws Exception {
        final int expectedSize = 1;
        doNothing().when(mockKeyStore).load(any());
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(true);
        when(mockKeyStore.getCertificateChain(anyString())).thenReturn(new Certificate[]{mockCertificate});
        int size = MelcoSecurityPL.getX509CertificateChainSize();
        verify(mockKeyStore).load(null);
        assertEquals(expectedSize, size);
    }

    @Test
    public void getX509CertificateChainSize_isKeyEntry_false() throws Exception {
        final int expectedSize = 0;
        doNothing().when(mockKeyStore).load(any());
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(false);
        int size = MelcoSecurityPL.getX509CertificateChainSize();
        verify(mockKeyStore).load(null);
        assertEquals(expectedSize, size);
    }

    @Test
    public void getX509CertificateChainSizeWithException() throws Exception {
        final int expectedSize = 0;
        PowerMockito.when(KeyStore.getInstance(anyString())).thenThrow(new KeyStoreException());
        int size = MelcoSecurityPL.getX509CertificateChainSize();
        assertEquals(expectedSize, size);
    }

    @Test
    public void getX509Certificate_isKeyEntry_false() throws Exception {
        final String expectedCertificate = null;
        final int inputIndex = 0;
        doNothing().when(mockKeyStore).load(any());
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(false);
        String certificate = MelcoSecurityPL.getX509Certificate(inputIndex);
        verify(mockKeyStore).load(null);
        assertEquals(expectedCertificate, certificate);
    }

    @Test
    public void getX509Certificate() throws Exception {
        final String expectedCertificate = "expectedString";
        final int inputIndex = 0;
        doNothing().when(mockKeyStore).load(any());
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(true);
        when(mockKeyStore.getCertificateChain(anyString())).thenReturn(new Certificate[]{mockCertificate});
        when(mockBase64Encoder.encodeToString(any())).thenReturn(expectedCertificate);
        String certificate = MelcoSecurityPL.getX509Certificate(inputIndex);
        verify(mockKeyStore).load(null);
        assertEquals(expectedCertificate, certificate);
    }

    @Test
    public void getX509CertificateWithException() throws Exception {
        final int inputIndex = 0;
        PowerMockito.when(KeyStore.getInstance(anyString())).thenThrow(new KeyStoreException());
        String certificate = MelcoSecurityPL.getX509Certificate(inputIndex);
        assertNull(certificate);
    }

    @Test
    public void signatureSHA256withRSA_isKeyEntry_false() throws Exception {
        byte[] inputBuffer = new byte[1024];
        final String expectedSignature = null;
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(true);

        String signature = MelcoSecurityPL.signatureSHA256withRSA(inputBuffer);
        assertEquals(expectedSignature, signature);
    }

    @Test
    public void signatureSHA256withRSA() throws Exception {
        byte[] inputBuffer = new byte[1024];
        final String expectedSignature = "expectedSignature";
        doNothing().when(mockKeyStore).load(any());
        when(mockKeyStore.isKeyEntry(anyString())).thenReturn(true);
        when(mockKeyStore.getEntry(anyString(), any())).thenReturn(mockPrivateKeyEntry);
        when(mockSignature.sign()).thenReturn(inputBuffer);
        when(mockBase64Encoder.encodeToString(any())).thenReturn(expectedSignature);
        when(mockKeyStore.getCertificateChain(anyString())).thenReturn(new Certificate[] { mock(Certificate.class)});
        PowerMockito.when(MelcoPL.isForcedUpdate()).thenReturn(true);
        PowerMockito.when(Base64.getDecoder()).thenReturn(mockBase64Decoder);
        when(mockBase64Decoder.decode(anyString())).thenReturn(inputBuffer);

        String signature = MelcoSecurityPL.signatureSHA256withRSA(inputBuffer);
        assertEquals(expectedSignature, signature);
    }

    @Test
    public void signatureSHA256withRSAWithException() throws Exception {
        byte[] inputBuffer = new byte[1024];
        PowerMockito.when(KeyStore.getInstance(anyString())).thenThrow(new KeyStoreException());
        assertNull(MelcoSecurityPL.signatureSHA256withRSA(inputBuffer));
    }

    @Test
    public void digestSHA256() {
        byte[] inputBuffer = new byte[1024];
        final String expectedString = "expectedString";
        when(mockBase64Encoder.encodeToString(any())).thenReturn(expectedString);
        assertNotNull(MelcoSecurityPL.digestSHA256(inputBuffer));
    }

    @Test
    public void digestSHA256WithException() throws NoSuchAlgorithmException {
        byte[] inputBuffer = new byte[1024];
        PowerMockito.when(MessageDigest.getInstance(anyString())).thenThrow(new NoSuchAlgorithmException());
        assertNull(MelcoSecurityPL.digestSHA256(inputBuffer));
    }

    @Test
    public void getFCACodeSigningRootCertPath() {
        final String expectedPth = "/vendor/security/fca_root_ca.pem";
        PowerMockito.when(SystemProperties.get(anyString())).thenReturn(Objects.toString(true));
        assertEquals(expectedPth, MelcoSecurityPL.getFCACodeSigningRootCertPath());
    }

    @Test
    public void getFCACodeSigningRootCertPath_productEnabled_false() {
        final String expectedPth = "L0.DEV_FCA_ROOT_CA.pem";
        PowerMockito.when(SystemProperties.get(anyString())).thenReturn(Objects.toString(false));
        assertEquals(expectedPth, MelcoSecurityPL.getFCACodeSigningRootCertPath());
    }

    @Test
    public void getFCAECUIdentityKeystorePath() throws Exception {
        final String expectedPth = "melco2.jks";
        PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(mockFileInputStream);
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePath());
    }

    @Test
    public void getFCAECUIdentityKeystorePath_keystore_file_exist() throws Exception {
        final String expectedPth = "melco2.jks";
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(mockFile);
        when(mockFile.exists()).thenReturn(true);

        // make rest of staff work
        PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(mockFileInputStream);
        PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(mockFileOutputStream);
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePath());
        verify(mockFile).delete();
    }

    @Test
    public void getFCAECUIdentityKeystorePath_keystore_file_throws_IOException() throws Exception {
        final String expectedPth = "melco2.jks";
        // emulate throwing exception on file creation
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(mockFile);
        when(mockFile.exists()).thenReturn(false);
        when(mockFile.createNewFile()).thenThrow(new IOException());

        // make rest of staff work
        PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(mockFileInputStream);
        PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(mockFileOutputStream);
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePath());
    }

    @Test
    public void getFCAECUIdentityKeystorePath_cert_file_is_null() throws Exception {
        final String expectedPth = "melco2.jks";
        final String certFileName ="/vendor/security/fca_id_root_ca.pem";

        // emulate cert file is null
        PowerMockito.whenNew(File.class).withAnyArguments().thenReturn(mockFile);
        PowerMockito.whenNew(File.class).withArguments(certFileName).thenReturn(null);

        // make rest of staff work
        PowerMockito.whenNew(FileInputStream.class).withAnyArguments().thenReturn(mockFileInputStream);
        PowerMockito.whenNew(FileOutputStream.class).withAnyArguments().thenReturn(mockFileOutputStream);
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePath());
    }

    @Test
    public void getFCAECUIdentityKeystorePathFromAppResources() throws Exception {
        final String expectedPth = "melcoca.bks";
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePathFromAppResources());
    }

    @Test
    public void getFCAECUIdentityKeystorePath_productEnabled_false_with_Exception() {
        final String expectedPth = "melco2.jks";
        PowerMockito.when(SystemProperties.get(anyString())).thenReturn(Objects.toString(false));
        assertEquals(expectedPth, MelcoSecurityPL.getFCAECUIdentityKeystorePath());
    }

    @Test
    public void getFCACodeSigningRootCertPathFromAppResources() {
        final String expectedPth = "L0.DEV_FCA_ROOT_CA.pem";
        assertEquals(expectedPth, MelcoSecurityPL.getFCACodeSigningRootCertPathFromAppResources());
    }
}
