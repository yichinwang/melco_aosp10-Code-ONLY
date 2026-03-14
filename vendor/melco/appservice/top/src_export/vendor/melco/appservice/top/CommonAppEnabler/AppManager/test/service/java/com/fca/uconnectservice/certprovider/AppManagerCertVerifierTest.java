/*
* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/
package com.fca.uconnectservice.certprovider;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.RemoteException;
import android.util.Base64;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

@PowerMockIgnore({"javax.*"})
@PrepareForTest({AppManagerCertVerifier.class, AppManagerService.class,
    Base64.class, CertificateFactory.class, PackageManagerApi.class,
    String.class, MLog.class, CertProviderServiceManager.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class AppManagerCertVerifierTest {
    private final String DRM_JAR_FILE_NAME = "drm.jar";
    private AppManagerCertVerifier mAppManagerCertVerifier = null;
    private Context mContextMock = null;
    private File mFileMock = null;
    private String mStringMock = null;
    private PackageManagerApi mPmApiMock = null;
    private PackageManager mPmMock = null;
    private PackageInfo mInfoMock = null;
    private Signature mSignatureMock = null;
    private CertificateFactory mCertFactoryMock = null;
    private X509Certificate mXCertMock = null;
    private CertProviderServiceManager mCertProviderMock = null;
    private ArrayList mListMock = null;
    private JarFile mJarFileMock = null;
    private Enumeration<JarEntry> mEntryMock = null;
    private JarEntry mJarEntryMock = null;
    private InputStream mInMock = null;

    @Before
    public void createInstance() {
        mFileMock = mock(File.class);
        mContextMock = mock(Context.class);
        mStringMock = mock(String.class);
        mPmApiMock = mock(PackageManagerApi.class);
        mPmMock = mock(PackageManager.class);
        mInfoMock = mock(PackageInfo.class);
        mSignatureMock = mock(Signature.class);
        mCertFactoryMock = mock(CertificateFactory.class);
        mXCertMock = mock(X509Certificate.class);
        mCertProviderMock = mock(CertProviderServiceManager.class);
        mListMock = mock(ArrayList.class);
        mJarFileMock = mock(JarFile.class);
        mEntryMock = mock(Enumeration.class);
        mJarEntryMock = mock(JarEntry.class);
        mInMock = mock(InputStream.class);
        when(mContextMock.getPackageManager()).thenReturn(mPmMock);
        mockStatic(CertificateFactory.class);
        mockStatic(AppManagerService.class);
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        mockStatic(MLog.class);
        mAppManagerCertVerifier = new AppManagerCertVerifier();
        mockStatic(Base64.class);
    }

    @Test
    public void REF_30788_UT_001_getCertificatesFromApk_fileNull() throws Exception {
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromApk", (File)null);
    }

    @Test
    public void REF_30788_UT_002_getCertificatesFromApk_fileNotExists() throws Exception {
        when(mFileMock.exists()).thenReturn(false);
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromApk", mFileMock);
    }

    @Test
    public void REF_30788_UT_003_getCertificatesFromApk_infoNull() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(" ");
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromApk", mFileMock);
    }

    @Test
    public void REF_30788_UT_004_getCertificatesFromApk_infoNotNull() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getAbsolutePath()).thenReturn(" ");
        when(mPmMock.getPackageArchiveInfo(anyString(), anyInt())).thenReturn(mInfoMock);
        mInfoMock.signatures = new Signature[]{mSignatureMock};
        when(mSignatureMock.toByteArray()).thenReturn(new byte[1]);
        when(CertificateFactory.getInstance("X509")).thenReturn(mCertFactoryMock);
        when(mCertFactoryMock.generateCertificate(any()))
                .thenThrow(CertificateException.class);
        assertNotNull("method should not return null when PackageInfo is not null",
                Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromApk", mFileMock));
    }

    @Test
    public void REF_30788_UT_005_isApkCertified_apkPathNull() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPmApiMock);
        mAppManagerCertVerifier.isApkCertified(" ");
    }

    @Test
    public void REF_30788_UT_006_isApkCertified_apkPathEmpty() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPmApiMock);
        when(mPmApiMock.launchingApkPath(" ")).thenReturn(mStringMock);
        when(mStringMock.isEmpty()).thenReturn(true);
        mAppManagerCertVerifier.isApkCertified(" ");
    }

    @Test
    public void REF_30788_UT_007_isApkCertified_apkPathNotExist() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPmApiMock);
        when(mPmApiMock.launchingApkPath(" ")).thenReturn(mStringMock);
        when(mStringMock.isEmpty()).thenReturn(false);
        whenNew(File.class).withArguments(mStringMock).thenReturn(mFileMock);
        when(mFileMock.exists()).thenReturn(false);
        mAppManagerCertVerifier.isApkCertified(" ");
    }

    @Test
    public void REF_30788_UT_008_isApkCertified_resultFalse() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPmApiMock);
        when(mPmApiMock.launchingApkPath(" ")).thenReturn(mStringMock);
        when(mStringMock.isEmpty()).thenReturn(false);
        whenNew(File.class).withArguments(mStringMock).thenReturn(mFileMock);
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(" ");
        when(mFileMock.getAbsolutePath()).thenReturn(" ");
        mAppManagerCertVerifier.isApkCertified(" ");
    }

    @Test
    public void REF_30788_UT_009_isApkCertified_resultTrue() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments()
                .thenReturn(mPmApiMock);
        when(mPmApiMock.launchingApkPath(" ")).thenReturn(mStringMock);
        when(mStringMock.isEmpty()).thenReturn(false);
        whenNew(File.class).withArguments(mStringMock).thenReturn(mFileMock);
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(" ");
        when(mFileMock.getAbsolutePath()).thenReturn(" ");
        when(mPmMock.getPackageArchiveInfo(anyString(), anyInt()))
                .thenReturn(mInfoMock);
        mInfoMock.signatures = new Signature[]{mSignatureMock};
        when(mSignatureMock.toByteArray()).thenReturn(new byte[1]);
        when(CertificateFactory.getInstance("X509")).thenReturn(mCertFactoryMock);
        when(mCertFactoryMock.generateCertificate(any())).thenReturn(mXCertMock);
        mockStatic(String.class);
        when(String.format(anyString(), any())).thenReturn(mStringMock);
        whenNew(String.class).withAnyArguments().thenReturn(" ");
        whenNew(CertProviderServiceManager.class).withNoArguments()
                .thenReturn(mCertProviderMock);
        when(mCertProviderMock.verifyCertificate(any()))
                .thenReturn(CertificateVerificationStatus.OK);
        mAppManagerCertVerifier.isApkCertified(" ");
    }

    @Test
    public void REF_30788_UT_010_isCertificateValid_certNull() throws Exception {
        when(mFileMock.exists()).thenReturn(false);
        when(mFileMock.getName()).thenReturn(DRM_JAR_FILE_NAME);
        whenNew(ArrayList.class).withNoArguments().thenReturn(null);
        mAppManagerCertVerifier.isCertificateValid(mFileMock);
    }

    @Test
    public void REF_30788_UT_011_isCertificateValid_iteratorFalls() throws Exception {
        when(mFileMock.exists()).thenReturn(false);
        when(mFileMock.getName()).thenReturn(DRM_JAR_FILE_NAME);
        whenNew(ArrayList.class).withNoArguments().thenReturn(mListMock);
        when(mListMock.isEmpty()).thenReturn(false);
        Iterator iterMock = mock(Iterator.class);
        doCallRealMethod().when(mListMock).forEach(any(Consumer.class));
        when(mListMock.iterator()).thenReturn(iterMock);
        when(iterMock.hasNext()).thenReturn(false);
        mAppManagerCertVerifier.isCertificateValid(mFileMock);
    }

    @Test
    public void REF_30788_UT_012_isCertificateValid_jarFileExc() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(DRM_JAR_FILE_NAME);
        whenNew(JarFile.class).withArguments(mFileMock)
                .thenThrow(IOException.class);
        mAppManagerCertVerifier.isCertificateValid(mFileMock);
    }

    @Test
    public void REF_30788_UT_013_isCertificateValid_exc() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(DRM_JAR_FILE_NAME);
        whenNew(JarFile.class).withArguments(mFileMock)
                .thenThrow(IOException.class);
        whenNew(CertProviderServiceManager.class).withNoArguments()
                .thenThrow(RemoteException.class);
        mAppManagerCertVerifier.isCertificateValid(mFileMock);
    }

    @Test
    public void REF_30788_UT_014_getCertificatesFromJar_noMoreEntries() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        whenNew(JarFile.class).withArguments(mFileMock).thenReturn(mJarFileMock);
        when(mJarFileMock.entries()).thenReturn(mEntryMock);
        when(mEntryMock.hasMoreElements()).thenReturn(false);
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromJar", mFileMock);
    }

    @Test
    public void REF_30788_UT_015_getCertificatesFromJar_certsNull() throws Exception {
        when(mFileMock.getName()).thenReturn(" ");
        when(mFileMock.exists()).thenReturn(true);
        whenNew(JarFile.class).withArguments(mFileMock).thenReturn(mJarFileMock);
        when(mJarFileMock.entries()).thenReturn(mEntryMock);
        when(mEntryMock.hasMoreElements()).thenReturn(true, true, false);
        when(mEntryMock.nextElement()).thenReturn(mJarEntryMock);
        when(mJarEntryMock.isDirectory()).thenReturn(true, false);
        when(mJarEntryMock.getName()).thenReturn(mStringMock);
        when(mStringMock.startsWith(anyString())).thenReturn(false);
        when(mJarFileMock.getInputStream(mJarEntryMock)).thenReturn(mInMock);
        when(mInMock.read(any())).thenReturn(1, -1);
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromJar", mFileMock);
    }

    @Test
    public void REF_30788_UT_016_getCertificatesFromJar_certsNotNull() throws Exception {
        when(mFileMock.getName()).thenReturn(" ");
        when(mFileMock.exists()).thenReturn(true);
        whenNew(JarFile.class).withArguments(mFileMock).thenReturn(mJarFileMock);
        when(mJarFileMock.entries()).thenReturn(mEntryMock);
        when(mEntryMock.hasMoreElements()).thenReturn(true, true, false);
        when(mEntryMock.nextElement()).thenReturn(mJarEntryMock);
        when(mJarEntryMock.isDirectory()).thenReturn(false);
        when(mJarEntryMock.getName()).thenReturn(mStringMock);
        when(mStringMock.startsWith(anyString())).thenReturn(true, false);
        when(mJarFileMock.getInputStream(mJarEntryMock)).thenReturn(mInMock);
        when(mInMock.read(any())).thenReturn(-1);
        Certificate[] certmSignatureMock = new Certificate[]{mXCertMock};
        when(mJarEntryMock.getCertificates()).thenReturn(certmSignatureMock);
        mockStatic(String.class);
        when(String.format(anyString(), any())).thenReturn(mStringMock);
        whenNew(String.class).withAnyArguments().thenReturn(" ");
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromJar", mFileMock);
    }

    @Test
    public void REF_30788_UT_017_getCertificatesFromJar_fileNull() throws Exception {
        Whitebox.invokeMethod(mAppManagerCertVerifier, "getCertificatesFromJar", (File)null);
    }

    @Test
    public void REF_30788_UT_018_isApkCertified_resultStatusNotOk() throws Exception {
        whenNew(PackageManagerApi.class).withNoArguments()
                .thenReturn(mPmApiMock);
        when(mPmApiMock.launchingApkPath(" ")).thenReturn(mStringMock);
        when(mStringMock.isEmpty()).thenReturn(false);
        whenNew(File.class).withArguments(mStringMock).thenReturn(mFileMock);
        when(mFileMock.exists()).thenReturn(true);
        when(mFileMock.getName()).thenReturn(" ");
        when(mFileMock.getAbsolutePath()).thenReturn(" ");
        when(mPmMock.getPackageArchiveInfo(anyString(), anyInt()))
                .thenReturn(mInfoMock);
        mInfoMock.signatures = new Signature[]{mSignatureMock};
        when(mSignatureMock.toByteArray()).thenReturn(new byte[1]);
        when(CertificateFactory.getInstance("X509")).thenReturn(mCertFactoryMock);
        when(mCertFactoryMock.generateCertificate(any())).thenReturn(mXCertMock);
        mockStatic(String.class);
        when(String.format(anyString(), any())).thenReturn(mStringMock);
        whenNew(String.class).withAnyArguments().thenReturn(" ");
        whenNew(CertProviderServiceManager.class).withNoArguments()
                .thenReturn(mCertProviderMock);
        when(mCertProviderMock.verifyCertificate(any()))
                .thenReturn(CertificateVerificationStatus.INTERNAL_ERROR);
        mAppManagerCertVerifier.isApkCertified(" ");
    }
}
