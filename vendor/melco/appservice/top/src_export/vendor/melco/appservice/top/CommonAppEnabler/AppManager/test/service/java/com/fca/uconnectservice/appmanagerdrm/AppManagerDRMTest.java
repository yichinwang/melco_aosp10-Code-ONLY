/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerdrm;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.FcaSecureTime;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.jar.JarFile;

@PrepareForTest({
        AppManagerCertVerifier.class,
        AppManagerDRM.class,
        AppManagerSAM.class,
        AppManagerService.class,
        DRMProperties.class,
        FcaSecureTime.class,
        MLog.class,
        RestoreApplicationSaver.class,
        Utils.class})
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class AppManagerDRMTest {
    private final String DRM_FILE_NAME = "drm.properties";
    private final String DRM_BACKUP_FILE_NAME = "drm.backup";
    private final String DRM_REGISTRATION_STAGE_NOT_REGISTERED = "NOT_REGISTERED";
    private final String DRM_REGISTRATION_STAGE_BASIC_STAGE_1 = "BASIC_STAGE_1";
    private final String DRM_REGISTRATION_STAGE_FULL_STAGE_2 = "FULL_STAGE_2";
    private final String DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3 = "COMPLETED_STAGE_3";
    private final int LAUNCH_APPLICATION = 1;
    private final int NOT_LAUNCH_APPLICATION = 2;
    private final int DRM_NO_RECORDS = 3;
    private Context mContextMock = null;
    private AppManagerDRM mAppManagerDRM = null;
    private AppManagerSAM mAppManagerSamMock = null;
    private File mFileMock = null;
    private String mStringMock = null;
    private DRMProperties mDrmPropertiesMock = null;
    private SharedPreferences mSharedPreferencesMock = null;
    private PackageManager mPmMock = null;
    private AppManagerCertVerifier mCertVerifierMock = null;
    private JarFile mJarFileMock = null;
    private DRMProperties.GrantInfo mInfoMock = null;

    @Before
    public void createInstance() {
        mockStatic(MLog.class);
        mContextMock = mock(Context.class);
        mAppManagerDRM = new AppManagerDRM(mContextMock);
        mAppManagerSamMock = mock(AppManagerSAM.class);
        mFileMock = mock(File.class);
        mStringMock = mock(String.class);
        mDrmPropertiesMock = mock(DRMProperties.class);
        mSharedPreferencesMock = mock(SharedPreferences.class);
        mPmMock = mock(PackageManager.class);
        mCertVerifierMock = PowerMockito.mock(AppManagerCertVerifier.class);
        mJarFileMock = mock(JarFile.class);
        mInfoMock = mock(DRMProperties.GrantInfo.class);
        mockStatic(Utils.class);
        mockStatic(DRMProperties.class);
        mockStatic(AppManagerService.class);
        mockStatic(AppManagerSAM.class);
        when(mContextMock.getFileStreamPath(anyString())).thenReturn(mFileMock);
        when(Utils.getFileContentRaw(mFileMock)).thenReturn(mStringMock);
        when(Utils.getStringHash(mStringMock)).thenReturn(mStringMock);
        when(mContextMock.getSharedPreferences(anyString(), anyInt()))
                .thenReturn(mSharedPreferencesMock);
        when(mSharedPreferencesMock.getString(anyString(), anyString()))
                .thenReturn(mStringMock);
        when(mStringMock.equals(mStringMock)).thenReturn(true);
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(mContextMock.getPackageManager()).thenReturn(mPmMock);
        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSamMock);
    }

    @Test
    public void REF_8359_UT_001_checkDRM_nulledPackageName() throws NameNotFoundException {
        assertEquals(AppManager.ERROR_APK_NOT_FOUND, mAppManagerDRM.checkDRM(null));
    }

    @Test
    public void REF_8359_UT_002_checkDRM_emptyPackageName() throws NameNotFoundException {
        assertEquals(AppManager.ERROR_APK_NOT_FOUND, mAppManagerDRM.checkDRM(""));
    }

    @Test
    public void REF_8359_UT_003_getDRMProperties_notNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        mAppManagerDRM.getDRMProperties();
    }

    @Test
    public void REF_8359_UT_004_getDRMProperties_false() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        when(DRMProperties.create(mStringMock)).thenReturn(mDrmPropertiesMock);
        mAppManagerDRM.getDRMProperties();
    }

    @Test
    public void REF_8359_UT_005_getDRMProperties_trueThenFalse() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        File file2Mock = mock(File.class);
        reset(mContextMock);
        when(mContextMock.getSharedPreferences(anyString(), anyInt()))
                .thenReturn(mSharedPreferencesMock);
        when(mContextMock.getFileStreamPath(DRM_FILE_NAME)).thenReturn(file2Mock);
        when(mContextMock.getFileStreamPath(DRM_BACKUP_FILE_NAME)).thenReturn(mFileMock);
        when(Utils.getFileContentRaw(file2Mock)).thenReturn(" ");
        when(Utils.getStringHash(" ")).thenReturn(mStringMock);
        when(DRMProperties.create(mStringMock)).thenReturn(mDrmPropertiesMock);
        mAppManagerDRM.getDRMProperties();
    }

    @Test
    public void REF_8359_UT_006_getDRMPropertiesFromFile_notNull() throws Exception {
        when(DRMProperties.create(anyString())).thenReturn(mDrmPropertiesMock);
        Whitebox.invokeMethod(mAppManagerDRM, "getDRMPropertiesFromFile", " ");
    }

    @Test
    public void REF_8359_UT_007_getDRMPropertiesFromFile_notEquals() throws Exception {
        when(mSharedPreferencesMock.getString(anyString(), anyString())).thenReturn(" ");
        Whitebox.invokeMethod(mAppManagerDRM, "getDRMPropertiesFromFile", " ");
    }

    @Test
    public void REF_8359_UT_008_cleanDrmProps() throws Exception {
        Whitebox.invokeMethod(mAppManagerDRM, "cleanDrmProps");
    }

    @Test
    public void REF_8359_UT_009_isAppAutoStart_propsNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        assertEquals("method should return DRM_NO_RECORDS if props is null",
                mAppManagerDRM.isAppAutoStart(" "), DRM_NO_RECORDS);
    }

    @Test
    public void REF_8359_UT_010_isAppAutoStart_infoNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        assertEquals("method should return DRM_NO_RECORDS if info is null",
                mAppManagerDRM.isAppAutoStart(" "), DRM_NO_RECORDS);
    }

    @Test
    public void REF_8359_UT_011_isAppAutoStart_maskFalse() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        when(mDrmPropertiesMock.appsDRMGrantInfo(" ")).thenReturn(mInfoMock);
        assertEquals("method should return NOT_LAUNCH_APPLICATION if mask is not 0",
                mAppManagerDRM.isAppAutoStart(" "), NOT_LAUNCH_APPLICATION);
    }

    @Test
    public void REF_8359_UT_012_isAppAutoStart_maskTrue() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        when(mDrmPropertiesMock.appsDRMGrantInfo(" ")).thenReturn(mInfoMock);
        Whitebox.setInternalState(mInfoMock, "appLauncherMask", (long)0x4);
        assertEquals("method should return LAUNCH_APPLICATION if mask is 0",
                mAppManagerDRM.isAppAutoStart(" "), LAUNCH_APPLICATION);
    }

    @Test
    public void REF_8359_UT_013_getAppStartSequence_propsNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        mAppManagerDRM.getAppStartSequence();
    }

    @Test
    public void REF_8359_UT_014_getAppStartSequence_propsNotNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        mAppManagerDRM.getAppStartSequence();
    }

    @Test
    public void REF_8359_UT_015_isDRMPropertiesExist_true() {
        when(mFileMock.exists()).thenReturn(false);
        mAppManagerDRM.isDRMPropertiesExist();
    }

    @Test
    public void REF_8359_UT_016_isDRMPropertiesExist_false() {
        when(mFileMock.exists()).thenReturn(true);
        mAppManagerDRM.isDRMPropertiesExist();
    }

    @Test
    public void REF_8359_UT_017_deleteDRMProperties_exists() {
        when(mFileMock.exists()).thenReturn(true);
        mAppManagerDRM.deleteDRMProperties();
    }

    @Test
    public void REF_8359_UT_018_deleteDRMProperties_nExists() {
        when(mFileMock.exists()).thenReturn(false);
        mAppManagerDRM.deleteDRMProperties();
    }

    @Test
    public void REF_8359_UT_019_recoveryDefaultDRMProperties_false() {
        mAppManagerDRM.recoveryDefaultDRMProperties();
    }

    @Test
    public void REF_8359_UT_020_recoveryDefaultDRMProperties_true() throws Exception {
        whenNew(File.class).withAnyArguments().thenReturn(mFileMock);
        when(mFileMock.exists()).thenReturn(true);
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        whenNew(JarFile.class).withAnyArguments().thenReturn(mJarFileMock);
        InputStream inMock = mock(InputStream.class);
        when(mJarFileMock.getInputStream(any())).thenReturn(inMock);
        when(inMock.read(any())).thenReturn(-1);
        when(DRMProperties.create(mStringMock)).thenReturn(mDrmPropertiesMock);
        mAppManagerDRM.recoveryDefaultDRMProperties();
    }

    @Test
    public void REF_8359_UT_021_processNewDRMProperties_fileNotExist() {
        mAppManagerDRM.processNewDRMProperties(mFileMock);
    }

    @Test
    public void REF_8359_UT_022_processNewDRMProperties_samStatus() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        whenNew(AppManagerCertVerifier.class).withNoArguments()
                .thenReturn(mCertVerifierMock);
        when(mCertVerifierMock.isCertificateValid(any())).thenReturn(false);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
    }

    @Test
    public void REF_8359_UT_023_processNewDRMProperties_IOStreams() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        whenNew(AppManagerCertVerifier.class).withNoArguments()
                .thenReturn(mCertVerifierMock);
        when(mCertVerifierMock.isCertificateValid(any())).thenReturn(true);
        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        whenNew(JarFile.class).withAnyArguments().thenReturn(mJarFileMock);
        InputStream inMock = mock(InputStream.class);
        FileOutputStream outMock = mock(FileOutputStream.class);
        when(mJarFileMock.getInputStream(any())).thenReturn(inMock);
        when(mContextMock.openFileOutput(anyString(), anyInt())).thenReturn(outMock);
        when(inMock.read(any())).thenReturn(-1);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        when(inMock.read(any())).thenReturn(1);
        doAnswer(i -> {
            doThrow(FileNotFoundException.class)
                    .when(outMock).write(any(), anyInt(), anyInt());
            return null;
        }).when(outMock).write(any(), anyInt(), anyInt());
        mAppManagerDRM.processNewDRMProperties(mFileMock);
    }

    @Test
    public void REF_8359_UT_024_processNewDRMProperties_JarFile() throws Exception {
        when(mFileMock.exists()).thenReturn(true);
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        whenNew(JarFile.class).withAnyArguments().thenReturn(mJarFileMock);
        InputStream inMock = mock(InputStream.class);
        when(mJarFileMock.getInputStream(any())).thenReturn(inMock);
        when(inMock.read(any())).thenReturn(-1);
        when(DRMProperties.create(mStringMock)).thenReturn(null);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        when(DRMProperties.create(mStringMock)).thenReturn(mDrmPropertiesMock);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        when(mFileMock.renameTo(any())).thenReturn(true);
        whenNew(RestoreApplicationSaver.class).withAnyArguments()
                .thenReturn(mock(RestoreApplicationSaver.class));
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        FileInputStream finMock = mock(FileInputStream.class);
        when(mContextMock.openFileInput(anyString())).thenReturn(finMock);
        when(finMock.read(any())).thenReturn(-1);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
    }

    @Test
    public void REF_8359_UT_025_processNewDRMProperties_JarFileFinally() {
        when(mFileMock.exists()).thenReturn(true);
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        reset(mContextMock);
        when(mContextMock.getFileStreamPath(anyString()))
                .thenReturn(new File(" "));
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        when(mContextMock.getFileStreamPath(anyString()))
                .thenReturn(mFileMock);
        when(mFileMock.delete()).thenReturn(true);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
        when(mFileMock.delete()).thenReturn(false);
        mAppManagerDRM.processNewDRMProperties(mFileMock);
    }

    @Test
    public void REF_8359_UT_026_copyFile() throws Exception {
        Whitebox.invokeMethod(mAppManagerDRM, "copyFile", " ", " ");
        FileInputStream inMock = mock(FileInputStream.class);
        FileOutputStream outMock = mock(FileOutputStream.class);
        when(mContextMock.openFileInput(anyString())).thenReturn(inMock);
        when(mContextMock.openFileOutput(anyString(), anyInt()))
                .thenReturn(outMock);
        when(inMock.read(any())).thenReturn(-1);
        Whitebox.invokeMethod(mAppManagerDRM, "copyFile", " ", " ");
        when(inMock.read(any())).thenReturn(1);
        doAnswer(i -> {
            doThrow(FileNotFoundException.class)
                    .when(outMock).write(any(), anyInt(), anyInt());
            return null;
        }).when(outMock).write(any(), anyInt(), anyInt());
        Whitebox.invokeMethod(mAppManagerDRM, "copyFile", " ", " ");
    }

    @Test
    public void REF_8359_UT_027_checkDRM_firstReturn() throws NameNotFoundException {
        when(mPmMock.getPackageInfo(anyString(), anyInt()))
                .thenThrow(PackageManager.NameNotFoundException.class);
        mAppManagerDRM.checkDRM(null);
        mAppManagerDRM.checkDRM(" ");
    }

    @Test
    public void REF_8359_UT_028_checkDRM_switch() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo(anyString(), anyInt()))
                .thenThrow(PackageManager.NameNotFoundException.class);
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        mAppManagerDRM.checkDRM(" ");
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        mAppManagerDRM.checkDRM(" ");
        when(mDrmPropertiesMock.appsDRMGrantInfo(" ")).thenReturn(mInfoMock);
        when(mDrmPropertiesMock.registrationStage())
                .thenReturn(DRM_REGISTRATION_STAGE_NOT_REGISTERED);
        mAppManagerDRM.checkDRM(" ");
        when(mDrmPropertiesMock.registrationStage())
                .thenReturn(DRM_REGISTRATION_STAGE_BASIC_STAGE_1);
        mAppManagerDRM.checkDRM(" ");
        when(mDrmPropertiesMock.registrationStage())
                .thenReturn(DRM_REGISTRATION_STAGE_FULL_STAGE_2);
        mAppManagerDRM.checkDRM(" ");
        when(mDrmPropertiesMock.registrationStage())
                .thenReturn(DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3);
        mAppManagerDRM.checkDRM(" ");
        when(mDrmPropertiesMock.registrationStage()).thenReturn(" ");
        mAppManagerDRM.checkDRM(" ");
        ArrayList<String> listMock = mock(ArrayList.class);
        when(mDrmPropertiesMock.registrationExemptAppIdentifier())
                .thenReturn(listMock);
        when(listMock.contains(anyString())).thenReturn(true);
        mAppManagerDRM.checkDRM(" ");
        mockStatic(FcaSecureTime.class);
        when(FcaSecureTime.getTimeMilli()).thenReturn((long)0);
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanBegin", (long)1);
        mAppManagerDRM.checkDRM(" ");
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanBegin", (long)0);
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanEnd", (long)-1);
        mAppManagerDRM.checkDRM(" ");
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanBegin", (long)-1);
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanEnd", (long)0);
        Whitebox.setInternalState(mInfoMock, "expiryTS", (long)-1);
        mAppManagerDRM.checkDRM(" ");
        Whitebox.setInternalState(mInfoMock, "expiryTimeSpanEnd", (long)1);
        Whitebox.setInternalState(mInfoMock, "expiryTS", (long)0);
        mAppManagerDRM.checkDRM(" ");
        Whitebox.setInternalState(mInfoMock, "expiryTS", (long)1);
        mAppManagerDRM.checkDRM(" ");
    }

    @Test
    public void REF_8359_UT_029_getDrmHash() {
        mAppManagerDRM.getDrmHash();
    }

    @Test
    public void REF_8359_UT_030_getRstExemptAppList_propsNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        mAppManagerDRM.getRstExemptAppList();
    }

    @Test
    public void REF_8359_UT_031_getRstExemptAppList_propsNotNull() {
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        mAppManagerDRM.getRstExemptAppList();
    }

    @Test
    public void REF_8359_UT_032_isPackageListedInDRM_true() throws NameNotFoundException {
        when(mPmMock.getPackageInfo(anyString(), anyInt()))
                .thenThrow(PackageManager.NameNotFoundException.class);
        mAppManagerDRM.isPackageListedInDRM(null);
        mAppManagerDRM.isPackageListedInDRM(" ");
    }

    @Test
    public void REF_8359_UT_033_isPackageListedInDRM_false() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo(anyString(), anyInt()))
                .thenThrow(PackageManager.NameNotFoundException.class);
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", (DRMProperties)null);
        mAppManagerDRM.isPackageListedInDRM(" ");
        Whitebox.setInternalState(AppManagerDRM.class, "sDrmProperties", mDrmPropertiesMock);
        mAppManagerDRM.isPackageListedInDRM(" ");
        when(mDrmPropertiesMock.appsDRMGrantInfo(" ")).thenReturn(mInfoMock);
        mAppManagerDRM.isPackageListedInDRM(" ");
    }

    @Test
    public void REF_8359_UT_034_getDRMPropertiesRaw() {
        when(mContextMock.getFileStreamPath(" ")).thenReturn(mFileMock);
        mAppManagerDRM.getDRMPropertiesRaw(" ");
    }
}
