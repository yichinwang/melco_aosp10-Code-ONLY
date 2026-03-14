/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.ecucertservice.Common.ECU_ALIAS;
import static com.mitsubishielectric.ahu.efw.ecucertservice.Common.INSTALLATION_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import java.io.File;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class InstallationStatusManagerUnitTest {

    @Mock IFileWrapper fileWrapper;

    @Mock IAndroidKeyStore keyStore;

    @Mock IMelcoCertProvider certProvider;

    @Mock ISerialNumber serialNumber;

    @Test
    public void getInstallationStatus() {
        when(fileWrapper.read(new File(INSTALLATION_STATUS)))
                .thenReturn(CERT_0_NEVER_DOWNLOADED.ordinal());

        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CERT_0_NEVER_DOWNLOADED.ordinal());
    }

    @Test
    public void getInstallationStatusReadError() {
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(-1);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(false);
        assertEquals(status.ordinal(), CertChainInstallStatus.IO_ERROR.ordinal());
    }

    @Test
    public void getInstallationStatusKey3IOError() {
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(-1);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(false);
        assertEquals(status.ordinal(), CertChainInstallStatus.IO_ERROR.ordinal());
    }

    @Test
    public void getInstallationStatusCert4IOError() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(1);
        when(certProvider.verifyCertChain(anyString(), any()))
                .thenReturn(DetailErrorCode.CRL_SIGNATURE_VALIDATION_ERROR);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.CERT_4_INVALID.ordinal());
    }

    @Test
    public void getInstallationStatusCorruptedKey() {
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(false);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.KEY_3_INVALID.ordinal());
    }

    @Test
    public void getInstallationStatusCertInvalid() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(1);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.CERT_4_INVALID.ordinal());
    }

    @Test
    public void getInstallationStatusCertIsValid() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        List<byte[]> certChain = new ArrayList<>();
        certChain.add("certChain".getBytes());
        when(keyStore.getCertificateChain(ECU_ALIAS)).thenReturn(certChain);
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(1);
        when(certProvider.verifyCertChain(anyString(), any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(
                status.ordinal(), CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED.ordinal());
    }

    @Test
    public void updateInstallationStatus() {
        when(fileWrapper.write(new File(INSTALLATION_STATUS), CERT_0_NEVER_DOWNLOADED.ordinal()))
                .thenReturn(true);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        boolean res = installationStatus.updateInstallationStatus(CERT_0_NEVER_DOWNLOADED);
        assertEquals(res, true);
    }

    @Test
    public void updateInstallationStatusWriteError() {
        when(fileWrapper.write(new File(INSTALLATION_STATUS), CERT_0_NEVER_DOWNLOADED.ordinal()))
                .thenReturn(false);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        boolean res = installationStatus.updateInstallationStatus(CERT_0_NEVER_DOWNLOADED);
        assertEquals(res, false);
    }

    @Test
    public void getInstallationStatusKeyInvalid() {
        List<byte[]> certChain = new ArrayList<>();
        certChain.add("certChain".getBytes());
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(null);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(keyStore.getCertificateChain(ECU_ALIAS)).thenReturn(certChain);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(1);
        when(certProvider.verifyCertChain(anyString(), any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.KEY_3_INVALID.ordinal());
    }

    @Test
    public void getInstallationStatusCertInstallationError() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(keyStore.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(2);
        when(certProvider.verifyCertChain(anyString(), any()))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED.ordinal());
    }

    @Test
    public void getInstallationStatusCertInstallationErrorNotValidCert() {
        List<byte[]> certChain = new ArrayList<>();
        certChain.add("certChain".getBytes());
        when(keyStore.isKeyEntry(ECU_ALIAS)).thenReturn(true);
        when(keyStore.getCertificateChain(ECU_ALIAS)).thenReturn(certChain);
        when(fileWrapper.read(new File(INSTALLATION_STATUS))).thenReturn(1);
        when(certProvider.verifyCertChain(anyString(), any()))
                .thenReturn(DetailErrorCode.NOT_VALID_CERTIFICATE);
        InstallationStatusManager installationStatus =
                new InstallationStatusManager(fileWrapper, keyStore, certProvider, serialNumber);
        CertChainInstallStatus status = installationStatus.getInstallationStatus(true);
        assertEquals(status.ordinal(), CertChainInstallStatus.CERT_4_INVALID.ordinal());
    }
}
