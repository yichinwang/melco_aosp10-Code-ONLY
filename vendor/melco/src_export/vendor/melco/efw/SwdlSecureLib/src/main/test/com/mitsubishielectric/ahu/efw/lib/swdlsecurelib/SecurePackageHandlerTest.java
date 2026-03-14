/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyObject;
import static org.mockito.ArgumentMatchers.eq;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.util.ArrayMap;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    SecurePackageHandler.class,
    KeyMasterRsaWrapper.class,
    SecurePackageDecryptor.class,
    FileInputStream.class,
    FileOutputStream.class,
    CertProviderWrapper.class,
    SecurePackageVerifier.class
})
public class SecurePackageHandlerTest {
    @Mock private KeyMasterRsaWrapper keyMasterRsaWrapperMock;
    @Mock private SecurePackageDecryptor securePackageDecryptorMock;
    @Mock private FileInputStream fileInputStreamMock;
    @Mock private SecurePackageVerifier securePackageVerifierMock;

    @Before
    public void init() throws Exception {
        mockStatic(CertProviderWrapper.class);
        whenNew(KeyMasterRsaWrapper.class).withNoArguments().thenReturn(keyMasterRsaWrapperMock);
        whenNew(SecurePackageDecryptor.class)
                .withAnyArguments()
                .thenReturn(securePackageDecryptorMock);
        whenNew(SecurePackageVerifier.class)
                .withAnyArguments()
                .thenReturn(securePackageVerifierMock);
    }

    @Test
    public void decryptedPackageFilePathNormalFlow() throws Exception {
        String secImageFilePath = "test1";
        String decryptedPackageFilePath = "test2";
        whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStreamMock);
        when(securePackageDecryptorMock.decryptFwek(
                        any(InputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        when(securePackageDecryptorMock.decryptPackage(
                        any(FileInputStream.class),
                        any(FileOutputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        secImageFilePath, decryptedPackageFilePath, 0, 0, 0, 0));
    }

    @Test
    public void decryptedPackageFilePathErrorFlowDecryptFwek() throws Exception {
        String secImageFilePath = "test1";
        String decryptedPackageFilePath = "test2";
        whenNew(FileInputStream.class).withArguments(secImageFilePath).thenThrow(new IOException());
        when(securePackageDecryptorMock.decryptFwek(
                        any(InputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        when(securePackageDecryptorMock.decryptPackage(
                        any(FileInputStream.class),
                        any(FileOutputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        secImageFilePath, decryptedPackageFilePath, 0, 0, 0, 0));
    }

    @Test
    public void decryptedPackageFilePathErrorFlow() throws Exception {
        String secImageFilePath = "test1";
        String decryptedPackageFilePath = "test2";
        whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStreamMock);
        whenNew(FileOutputStream.class)
                .withArguments(decryptedPackageFilePath)
                .thenThrow(new IOException());
        when(securePackageDecryptorMock.decryptFwek(
                        any(InputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        when(securePackageDecryptorMock.decryptPackage(
                        any(FileInputStream.class),
                        any(FileOutputStream.class),
                        any(long.class),
                        any(long.class),
                        any(byte[].class),
                        any(byte[].class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        secImageFilePath, decryptedPackageFilePath, 0, 0, 0, 0));
    }

    @Test
    public void verifyDataNormalFlow() throws Exception {
        String signatureFilePath = "test1";
        String certificateFilePath = "test2";
        MelcoCertType certificateType = MelcoCertType.MCPU;
        String dataToVerifyFilePath = "test3";
        whenNew(FileInputStream.class).withAnyArguments().thenReturn(fileInputStreamMock);
        when(securePackageVerifierMock.verifyCert(any(InputStream.class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        when(securePackageVerifierMock.verifyData(
                        any(InputStream.class), any(InputStream.class), any(InputStream.class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.verifyData(
                        signatureFilePath,
                        certificateFilePath,
                        certificateType,
                        dataToVerifyFilePath));
    }

    @Test
    public void verifyDataErrorlFlowVerifyCert() throws Exception {
        String signatureFilePath = "test1";
        String certificateFilePath = "test2";
        MelcoCertType certificateType = MelcoCertType.MCPU;
        String dataToVerifyFilePath = "test3";
        whenNew(FileInputStream.class)
                .withArguments(certificateFilePath)
                .thenThrow(new IOException());
        whenNew(FileInputStream.class)
                .withArguments(signatureFilePath)
                .thenReturn(fileInputStreamMock);
        whenNew(FileInputStream.class)
                .withArguments(dataToVerifyFilePath)
                .thenReturn(fileInputStreamMock);
        when(securePackageVerifierMock.verifyCert(any(InputStream.class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        ArrayMap mArrayMap = mock(ArrayMap.class);
        whenNew(ArrayMap.class).withAnyArguments().thenReturn(mArrayMap);
        when(mArrayMap.get(ParamType.ALGORITHM)).thenReturn("MD5".getBytes());
        when(fileInputStreamMock.read(anyObject(), eq(0), eq(4096))).thenReturn(1).thenReturn(-1);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        signatureFilePath,
                        certificateFilePath,
                        certificateType,
                        dataToVerifyFilePath));
    }

    @Test
    public void verifyDataErrorlFlow() throws Exception {
        String signatureFilePath = "test1";
        String certificateFilePath = "test2";
        MelcoCertType certificateType = MelcoCertType.MCPU;
        String dataToVerifyFilePath = "test3";
        whenNew(FileInputStream.class)
                .withArguments(certificateFilePath)
                .thenReturn(fileInputStreamMock);
        whenNew(FileInputStream.class)
                .withArguments(signatureFilePath)
                .thenReturn(fileInputStreamMock);
        whenNew(FileInputStream.class)
                .withArguments(dataToVerifyFilePath)
                .thenReturn(fileInputStreamMock);
        when(securePackageVerifierMock.verifyCert(fileInputStreamMock))
                .thenReturn(SwdlErrorCode.SUCCESS);
        whenNew(FileInputStream.class)
                .withArguments(dataToVerifyFilePath)
                .thenThrow(new IOException());
        when(securePackageVerifierMock.verifyData(
                        any(InputStream.class), any(InputStream.class), any(InputStream.class)))
                .thenReturn(SwdlErrorCode.SUCCESS);
        ArrayMap mArrayMap = mock(ArrayMap.class);
        whenNew(ArrayMap.class).withAnyArguments().thenReturn(mArrayMap);
        when(mArrayMap.get(ParamType.ALGORITHM)).thenReturn("MD5".getBytes());
        when(fileInputStreamMock.read(anyObject(), eq(0), eq(4096))).thenReturn(1).thenReturn(-1);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        signatureFilePath,
                        certificateFilePath,
                        certificateType,
                        dataToVerifyFilePath));
    }
}
